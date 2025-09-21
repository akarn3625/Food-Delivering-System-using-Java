package Vendor;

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

public class UpdateOrderStatus extends JFrame {
    private String vendorID;
    private JTable ordersTable;
    private DefaultTableModel tableModel;
    private final String ORDERS_FILE = "Vendor/orders.txt";  // Format: vendorID,orderID,customerID,orderType,itemList,amount,status,timestamp
    private final String NOTIFICATIONS_FILE = "Customer/notifications.txt"; // For customer notifications
    // Status options available for updating.
    private String[] statuses = {"Accepted", "Preparing", "Ready for Pickup", "Ready for Delivery", "Out for Delivery", "Delivered"};
    private JComboBox<String> statusCombo;
    private JButton updateButton;

    public UpdateOrderStatus(String vendorID) {
        this.vendorID = vendorID;
        setTitle("Update Order Status");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top Panel with back arrow button and title.
        JPanel topPanel = new JPanel(new BorderLayout());
        JButton backButton = new JButton("\u2190"); // Unicode left arrow.
        backButton.setFont(new Font("Arial", Font.BOLD, 18));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            new VendorDashboard(vendorID).setVisible(true);
            dispose();
        });
        topPanel.add(backButton, BorderLayout.WEST);
        JLabel titleLabel = new JLabel("Update Order Status", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        topPanel.add(titleLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Center panel: Table to display orders.
        String[] columnNames = {"Order ID", "Customer ID", "Order Type", "Item List", "Amount", "Status", "Timestamp"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        ordersTable = new JTable(tableModel);
        ordersTable.setRowHeight(30);
        JScrollPane tableScrollPane = new JScrollPane(ordersTable);
        add(tableScrollPane, BorderLayout.CENTER);

        // Bottom panel: Controls to update status.
        JPanel bottomPanel = new JPanel(new FlowLayout());
        bottomPanel.add(new JLabel("Select new status:"));
        statusCombo = new JComboBox<>(statuses);
        bottomPanel.add(statusCombo);
        updateButton = new JButton("Update Status");
        updateButton.addActionListener(e -> updateSelectedOrderStatus());
        bottomPanel.add(updateButton);
        add(bottomPanel, BorderLayout.SOUTH);

        loadOrders();
        setVisible(true);
    }

    // Loads orders for this vendor.
    // Only orders with statuses: Accepted, Preparing, Ready for Pickup, are shown.
    private void loadOrders() {
        tableModel.setRowCount(0);
        File file = new File(ORDERS_FILE);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "Orders file not found.");
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Expected CSV: vendorID,orderID,customerID,orderType,itemList,amount,status,timestamp
                String[] parts = line.split(",");
                if(parts.length >= 8) {
                    String fileVendorID = parts[0].trim();
                    if(fileVendorID.equals(vendorID)) {
                        String status = parts[6].trim();
                        if(status.equalsIgnoreCase("Accepted") ||
                                status.equalsIgnoreCase("Preparing") ||
                                status.equalsIgnoreCase("Ready for Pickup")) {
                            tableModel.addRow(new Object[]{
                                    parts[1].trim(),   // orderID
                                    parts[2].trim(),   // customerID
                                    parts[3].trim(),   // orderType
                                    parts[4].trim(),   // itemList
                                    parts[5].trim(),   // amount
                                    status,
                                    parts[7].trim()    // timestamp
                            });
                        }
                    }
                }
            }
        } catch(IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading orders file: " + ex.getMessage());
        }
    }

    // Updates the selected order's status.
    private void updateSelectedOrderStatus() {
        int selectedRow = ordersTable.getSelectedRow();
        if(selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order to update.");
            return;
        }
        String orderID = tableModel.getValueAt(selectedRow, 0).toString();
        String newStatus = statusCombo.getSelectedItem().toString();
        String customerIDForRecord = "";
        String itemListForRecord = "";

        // Read and update the orders file.
        List<String> updatedLines = new ArrayList<>();
        File file = new File(ORDERS_FILE);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "Orders file not found.");
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if(parts.length >= 8) {
                    String currentVendorID = parts[0].trim();
                    String currentOrderID = parts[1].trim();
                    if(currentVendorID.equals(vendorID) && currentOrderID.equals(orderID)) {
                        parts[6] = newStatus;
                        customerIDForRecord = parts[2].trim();
                        itemListForRecord = parts[4].trim();
                        line = String.join(",", parts);
                    }
                }
                updatedLines.add(line);
            }
        } catch(IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading orders file: " + ex.getMessage());
            return;
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            for(String l : updatedLines) {
                writer.println(l);
            }
        } catch(IOException ex) {
            JOptionPane.showMessageDialog(this, "Error writing orders file: " + ex.getMessage());
            return;
        }

        // Format timestamp using "yyyy-MM-dd'T'HH:mm:ss.SS"
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SS");
        String timestamp = LocalDateTime.now().format(formatter);

        // When updating status:
        if(newStatus.equalsIgnoreCase("Ready for Delivery")) {
            // Send notification to delivery runner.
            sendDeliveryRunnerNotification(vendorID, orderID, customerIDForRecord, itemListForRecord, newStatus, timestamp);
        }
        // Send notification to customer.
        sendNotification(customerIDForRecord, "Your order " + orderID + " status has been updated to " + newStatus + ".", timestamp);
        JOptionPane.showMessageDialog(this, "Order status updated successfully.");
        loadOrders();
    }

    // Sends a notification to the customer in NOTIFICATIONS_FILE.
    // Format: customerUsername, message, timestamp
    private void sendNotification(String customerID, String message, String timestamp) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(NOTIFICATIONS_FILE, true))) {
            bw.write(customerID + "," + message + "," + timestamp);
            bw.newLine();
        } catch(IOException ex) {
            JOptionPane.showMessageDialog(this, "Error sending customer notification: " + ex.getMessage());
        }
    }

    // Sends a notification to the delivery runner in "DeliveryRunner/notifications.txt".
    // Format: VendorUsername, OrderID, CustomerUsername, ItemList, OrderStatus, Timestamp
    private void sendDeliveryRunnerNotification(String vendorID, String orderID, String customerID, String itemList, String orderStatus, String timestamp) {
        File file = new File("DeliveryRunner/notifications.txt");
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
            bw.write(vendorID + "," + orderID + "," + customerID + "," + itemList + "," + orderStatus + "," + timestamp);
            bw.newLine();
        } catch(IOException ex) {
            JOptionPane.showMessageDialog(this, "Error sending delivery runner notification: " + ex.getMessage());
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
