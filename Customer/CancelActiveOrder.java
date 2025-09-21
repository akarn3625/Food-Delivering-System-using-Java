package Customer;

import FinalAssignment.HomeCustomer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableCellEditor;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class CancelActiveOrder extends JFrame {
    private String customerID;
    private final String ORDERS_FILE = "Vendor/orders.txt"; // Format: vendorID,orderID,customerID,orderType,itemList,amount,status,timestamp
    private final String CUSTOMER_DETAILS_FILE = "Customer/customer_details.txt";
    private final String VENDOR_NOTIF_FILE = "Vendor/notifications.txt";

    private JTable ordersTable;
    private DefaultTableModel tableModel;
    private JButton refreshButton;

    public CancelActiveOrder(String customerID) {
        this.customerID = customerID;
        setTitle("Cancel Active Order");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));

        // Top Panel: Back arrow button and title.
        JPanel topPanel = new JPanel(new BorderLayout());
        JButton backButton = new JButton("\u2190"); // Left arrow.
        backButton.setFont(new Font("Arial", Font.BOLD, 18));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            new CustomerDashboard(customerID).setVisible(true);
            dispose();
        });
        topPanel.add(backButton, BorderLayout.WEST);
        JLabel titleLabel = new JLabel("Cancel Active Order", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        topPanel.add(titleLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel: Table for active orders.
        String[] columnNames = {"Order ID", "Vendor ID", "Order Type", "Item List", "Amount", "Status", "Timestamp", "Cancel"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 7) return JButton.class;
                return String.class;
            }
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7;
            }
        };
        ordersTable = new JTable(tableModel);
        ordersTable.setRowHeight(30);
        // Set custom renderer and editor for Cancel button column.
        ordersTable.getColumn("Cancel").setCellRenderer(new ButtonRenderer());
        ordersTable.getColumn("Cancel").setCellEditor(new ButtonEditor(new JCheckBox()));
        JScrollPane tableScrollPane = new JScrollPane(ordersTable);
        add(tableScrollPane, BorderLayout.CENTER);

        // Bottom Panel: Refresh button.
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadOrders());
        bottomPanel.add(refreshButton);
        add(bottomPanel, BorderLayout.SOUTH);

        loadOrders();
        setVisible(true);
    }

    // Loads active orders for this customer (status Pending, Accepted, or Preparing).
    private void loadOrders() {
        tableModel.setRowCount(0);
        File file = new File(ORDERS_FILE);
        if(!file.exists()){
            JOptionPane.showMessageDialog(this, "Orders file not found.");
            return;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while((line = br.readLine()) != null) {
                // Expected CSV: vendorID,orderID,customerID,orderType,itemList,amount,status,timestamp
                String[] parts = line.split(",");
                if(parts.length >= 8) {
                    String custID = parts[2].trim();
                    if(!custID.equals(customerID))
                        continue;
                    String status = parts[6].trim();
                    if(status.equalsIgnoreCase("Pending") ||
                            status.equalsIgnoreCase("Accepted") ||
                            status.equalsIgnoreCase("Preparing")) {
                        long ts;
                        try {
                            ts = Long.parseLong(parts[7].trim());
                        } catch(NumberFormatException e) {
                            ts = 0;
                        }
                        String formattedTs = (ts > 0) ? LocalDateTime.ofInstant(Instant.ofEpochMilli(ts), ZoneId.systemDefault()).format(formatter) : "";
                        JButton cancelButton = new JButton("Cancel");
                        cancelButton.addActionListener(e -> processCancellation(parts));
                        tableModel.addRow(new Object[]{
                                parts[1].trim(),  // Order ID
                                parts[0].trim(),  // Vendor ID
                                parts[3].trim(),  // Order Type
                                parts[4].trim(),  // Item List
                                parts[5].trim(),  // Amount
                                status,
                                formattedTs,
                                cancelButton
                        });
                    }
                }
            }
        } catch(IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading orders file: " + ex.getMessage());
        }
    }

    // Processes cancellation for the given order record (parts array).
    private void processCancellation(String[] parts) {
        String orderID = parts[1].trim();
        String vendorID = parts[0].trim();
        String orderType = parts[3].trim();
        String itemList = parts[4].trim();
        String amountStr = parts[5].trim();
        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch(NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid order amount.");
            return;
        }
        String currentStatus = parts[6].trim();

        // Confirm cancellation.
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to cancel order " + orderID + "?", "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        if(confirm != JOptionPane.YES_OPTION)
            return;

        // Update the order status to "Cancelled" in ORDERS_FILE.
        if(updateOrderStatus(orderID, "Cancelled")) {
            // Process refund.
            double refundAmount = amount;
            if(currentStatus.equalsIgnoreCase("Preparing")) {
                refundAmount = amount * 0.8;  // Refund only 80%
                JOptionPane.showMessageDialog(this, "Since the order was in Preparing status, only 80% (" + refundAmount + " credits) has been refunded.");
            } else {
                JOptionPane.showMessageDialog(this, "Order cancelled. Full refund of " + refundAmount + " credits processed.");
            }
            // Update the customer's credit.
            updateCustomerCredit(customerID, refundAmount);
            // Send notification to vendor with the new format: vendorUsername, OrderID, customerUsername, OrderType, Order Cancelled, timestamp
            sendVendorNotification(vendorID, orderID, customerID, orderType + ", Order Cancelled", LocalDateTime.now());
            loadOrders();
        }
    }

    // Updates the order status for the given orderID in ORDERS_FILE.
    private boolean updateOrderStatus(String orderID, String newStatus) {
        List<String> updatedLines = new ArrayList<>();
        File file = new File(ORDERS_FILE);
        if(!file.exists()){
            JOptionPane.showMessageDialog(this, "Orders file not found.");
            return false;
        }
        boolean updated = false;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if(parts.length >= 8) {
                    if(parts[1].trim().equals(orderID)) {
                        parts[6] = newStatus;
                        line = String.join(",", parts);
                        updated = true;
                    }
                }
                updatedLines.add(line);
            }
        } catch(IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading orders file: " + ex.getMessage());
            return false;
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            for(String l : updatedLines) {
                writer.println(l);
            }
        } catch(IOException ex) {
            JOptionPane.showMessageDialog(this, "Error writing orders file: " + ex.getMessage());
            return false;
        }
        return updated;
    }

    // Updates the customer's credit in CUSTOMER_DETAILS_FILE by adding the refundAmount.
    private void updateCustomerCredit(String custID, double refundAmount) {
        File file = new File("Customer/customer_details.txt");
        if(!file.exists()){
            JOptionPane.showMessageDialog(this, "Customer details file not found.");
            return;
        }
        List<String> updatedCustomers = new ArrayList<>();
        boolean userFound = false;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if(data.length >= 1 && data[0].trim().equals(custID)) {
                    double currentCredit = (data.length >= 6) ? Double.parseDouble(data[5].trim()) : 0;
                    double newCredit = currentCredit + refundAmount;
                    if(data.length < 6) {
                        updatedCustomers.add(String.join(",", data[0], data[1], data[2], data[3], data[4], String.valueOf(newCredit)));
                    } else {
                        data[5] = String.valueOf(newCredit);
                        updatedCustomers.add(String.join(",", data));
                    }
                    userFound = true;
                } else {
                    updatedCustomers.add(line);
                }
            }
        } catch(IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading customer details: " + ex.getMessage());
            return;
        }
        if(!userFound) {
            JOptionPane.showMessageDialog(this, "Customer not found.");
            return;
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            for(String rec : updatedCustomers) {
                writer.println(rec);
            }
        } catch(IOException ex) {
            JOptionPane.showMessageDialog(this, "Error updating customer details: " + ex.getMessage());
        }
    }

    // Sends a notification to the vendor in VENDOR_NOTIF_FILE.
    // Format: vendorUsername,OrderID,customerUsername,OrderType,Order Cancelled,timestamp
    private void sendVendorNotification(String vendorID, String orderID, String customerID, String message, LocalDateTime time) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SS");
        String formattedTime = time.format(formatter);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(VENDOR_NOTIF_FILE, true))) {
            bw.write(vendorID + "," + orderID + "," + customerID + "," + message + "," + formattedTime);
            bw.newLine();
        } catch(IOException ex) {
            JOptionPane.showMessageDialog(this, "Error sending vendor notification: " + ex.getMessage());
        }
    }

    // Custom renderer for JButton cells.
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            if (value instanceof JButton) {
                return (JButton) value;
            } else {
                setText((value == null) ? "" : value.toString());
                return this;
            }
        }
    }

    // Custom editor to handle button clicks.
    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private boolean isPushed;
        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    fireEditingStopped();
                }
            });
        }
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            if (value instanceof JButton) {
                button = (JButton) value;
            } else {
                button.setText((value == null) ? "" : value.toString());
            }
            isPushed = true;
            return button;
        }
        @Override
        public Object getCellEditorValue() {
            isPushed = false;
            return button.getText();
        }
    }
}
