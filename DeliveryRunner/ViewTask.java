package DeliveryRunner;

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

public class ViewTask extends JFrame {
    private String deliveryRunnerID; // Logged-in delivery runner's ID (username)
    private final String ORDERS_FILE = "Vendor/orders.txt"; // CSV: vendorID,orderID,customerID,orderType,itemList,amount,status,timestamp
    private final String CUSTOMER_NOTIF_FILE = "Customer/notifications.txt";
    private JTable tasksTable;
    private DefaultTableModel tableModel;
    private JButton refreshButton;

    // List to hold orderIDs that the current runner has declined (local to this view).
    private List<String> declinedOrders = new ArrayList<>();

    public ViewTask(String deliveryRunnerID) {
        this.deliveryRunnerID = deliveryRunnerID;
        setTitle("View Tasks");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));

        // Top Panel: Back arrow and title.
        JPanel topPanel = new JPanel(new BorderLayout());
        JButton backButton = new JButton("\u2190"); // Left arrow.
        backButton.setFont(new Font("Arial", Font.BOLD, 18));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            new DeliveryRunnerDashboard(deliveryRunnerID).setVisible(true);
            dispose();
        });
        topPanel.add(backButton, BorderLayout.WEST);
        JLabel titleLabel = new JLabel("View Tasks", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        topPanel.add(titleLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel: Table to display tasks.
        String[] columnNames = {"Order ID", "Customer ID", "Vendor ID", "Order Type", "Item List", "Amount", "Status", "Timestamp", "Accept Task", "Decline Task"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 8 || column == 9) return JButton.class;
                return String.class;
            }
            @Override
            public boolean isCellEditable(int row, int column) {
                return (column == 8 || column == 9);
            }
        };
        tasksTable = new JTable(tableModel);
        tasksTable.setRowHeight(30);
        tasksTable.getColumn("Accept Task").setCellRenderer(new ButtonRenderer());
        tasksTable.getColumn("Accept Task").setCellEditor(new ButtonEditor(new JCheckBox()));
        tasksTable.getColumn("Decline Task").setCellRenderer(new ButtonRenderer());
        tasksTable.getColumn("Decline Task").setCellEditor(new ButtonEditor(new JCheckBox()));
        JScrollPane tableScrollPane = new JScrollPane(tasksTable);
        add(tableScrollPane, BorderLayout.CENTER);

        // Bottom Panel: Refresh button.
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadTasks());
        bottomPanel.add(refreshButton);
        add(bottomPanel, BorderLayout.SOUTH);

        loadTasks();
        setVisible(true);
    }

    // Loads tasks for this delivery runner: orders with orderType "Delivery" and status "Ready for Delivery",
    // excluding tasks in declinedOrders.
    private void loadTasks() {
        tableModel.setRowCount(0);
        File file = new File(ORDERS_FILE);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "Orders file not found.");
            return;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while((line = br.readLine()) != null) {
                // CSV format: vendorID,orderID,customerID,orderType,itemList,amount,status,timestamp
                String[] parts = line.split(",");
                if (parts.length >= 8) {
                    String orderType = parts[3].trim();
                    String status = parts[6].trim();
                    // Only consider delivery orders that are ready for delivery.
                    if (orderType.equalsIgnoreCase("Delivery") && status.equalsIgnoreCase("Ready for Delivery")) {
                        String orderID = parts[1].trim();
                        // Skip tasks that this runner already declined.
                        if(declinedOrders.contains(orderID)) {
                            continue;
                        }
                        // Add row.
                        long ts;
                        try {
                            ts = Long.parseLong(parts[7].trim());
                        } catch(NumberFormatException ex) {
                            ts = 0;
                        }
                        String formattedTs = (ts > 0) ? LocalDateTime.ofInstant(Instant.ofEpochMilli(ts), ZoneId.systemDefault()).format(formatter) : "";
                        // Create Accept Task button.
                        JButton acceptButton = new JButton("Accept Task");
                        acceptButton.addActionListener(e -> acceptTask(parts));
                        // Create Decline Task button.
                        JButton declineButton = new JButton("Decline Task");
                        declineButton.addActionListener(e -> declineTask(orderID));

                        tableModel.addRow(new Object[]{
                                orderID,
                                parts[2].trim(),    // Customer ID
                                parts[0].trim(),    // Vendor ID
                                orderType,
                                parts[4].trim(),    // Item List
                                parts[5].trim(),    // Amount
                                status,
                                formattedTs,
                                acceptButton,
                                declineButton
                        });
                    }
                }
            }
        } catch(IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading orders file: " + ex.getMessage());
        }
    }

    // When a delivery runner accepts a task.
    private void acceptTask(String[] parts) {
        String orderID = parts[1].trim();
        String customerID = parts[2].trim();
        // Update order status to "Out for Delivery"
        if (updateOrderStatus(orderID, "Out for Delivery")) {
            // Prepare formatted timestamp.
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SS");
            String timestamp = LocalDateTime.now().format(formatter);
            // Send notification to customer in format: customerUsername, itemlist, timestamp.
            sendCustomerNotification(customerID, parts[4].trim(), timestamp);
            JOptionPane.showMessageDialog(this, "Task accepted. Notification sent to customer.");
            loadTasks();
        }
    }

    // When a delivery runner declines a task, remove it from the current view.
    private void declineTask(String orderID) {
        int confirm = JOptionPane.showConfirmDialog(this, "Do you want to decline task " + orderID + "?", "Confirm Decline", JOptionPane.YES_NO_OPTION);
        if(confirm == JOptionPane.YES_OPTION) {
            declinedOrders.add(orderID);
            loadTasks();
        }
    }

    // Updates the order status for the given orderID in ORDERS_FILE.
    private boolean updateOrderStatus(String orderID, String newStatus) {
        List<String> updatedLines = new ArrayList<>();
        File file = new File(ORDERS_FILE);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "Orders file not found.");
            return false;
        }
        boolean updated = false;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if(parts.length >= 8 && parts[1].trim().equals(orderID)) {
                    parts[6] = newStatus;
                    line = String.join(",", parts);
                    updated = true;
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

    // Sends a notification to the customer in "Customer/notifications.txt" in the format:
    // customerUsername, itemlist, timestamp ("yyyy-MM-dd'T'HH:mm:ss.SS")
    private void sendCustomerNotification(String customerID, String itemList, String timestamp) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("Customer/notifications.txt", true))) {
            bw.write(customerID + "," + "Your " + itemList + " is Out for Delivery" + "," + timestamp);
            bw.newLine();
        } catch(IOException ex) {
            JOptionPane.showMessageDialog(this, "Error sending notification: " + ex.getMessage());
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
