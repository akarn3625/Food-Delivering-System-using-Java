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


public class UpdateTaskStatus extends JFrame {
    private String deliveryRunnerID; // Logged-in runner's username
    private final String ORDERS_FILE = "Vendor/orders.txt"; // Format: vendorID,orderID,customerID,orderType,itemList,amount,status,timestamp
    private final String CUSTOMER_NOTIF_FILE = "Customer/notifications.txt";
    private final String VENDOR_DETAILS_FILE = "Vendor/vendor_details.txt";
    private final String DELIVERYRUNNER_DETAILS_FILE = "DeliveryRunner/deliveryrunner_details.txt";
    private final String HISTORY_FILE = "DeliveryRunner/history.txt"; // Format: deliveryRunnerUsername,100,timestamp

    private JTable tasksTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusCombo;
    private JButton updateButton;
    private JButton refreshButton;

    public UpdateTaskStatus(String deliveryRunnerID) {
        this.deliveryRunnerID = deliveryRunnerID;
        setTitle("Update Task Status");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));

        // Top Panel with back arrow and title.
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
        JLabel titleLabel = new JLabel("Update Task Status", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        topPanel.add(titleLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel: Table listing tasks.
        String[] columnNames = {"Order ID", "Customer ID", "Vendor ID", "Order Type", "Item List", "Amount", "Status", "Timestamp"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tasksTable = new JTable(tableModel);
        tasksTable.setRowHeight(30);
        JScrollPane scrollPane = new JScrollPane(tasksTable);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Panel: Controls for updating task status.
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.add(new JLabel("New Status:"));
        String[] statusOptions = {"Delivered", "Cancelled"};
        statusCombo = new JComboBox<>(statusOptions);
        bottomPanel.add(statusCombo);
        updateButton = new JButton("Update Status");
        updateButton.addActionListener(e -> updateSelectedTask());
        bottomPanel.add(updateButton);
        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadTasks());
        bottomPanel.add(refreshButton);
        add(bottomPanel, BorderLayout.SOUTH);

        loadTasks();
        setVisible(true);
    }

    // Loads tasks from ORDERS_FILE that are delivery orders with status "Out for Delivery".
    private void loadTasks() {
        tableModel.setRowCount(0);
        File file = new File(ORDERS_FILE);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "Orders file not found.");
            return;
        }
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Expected CSV: vendorID,orderID,customerID,orderType,itemList,amount,status,timestamp
                String[] parts = line.split(",");
                if (parts.length >= 8) {
                    String orderType = parts[3].trim();
                    String status = parts[6].trim();
                    // Only show tasks for delivery with status "Out for Delivery"
                    if (orderType.toLowerCase().contains("delivery") && status.equalsIgnoreCase("Out for Delivery")) {
                        String orderID = parts[1].trim();
                        String customerID = parts[2].trim();
                        String vendorID = parts[0].trim();
                        long ts;
                        try {
                            ts = Long.parseLong(parts[7].trim());
                        } catch (NumberFormatException ex) {
                            ts = 0;
                        }
                        String formattedTs = (ts > 0) ? LocalDateTime.ofInstant(Instant.ofEpochMilli(ts), ZoneId.systemDefault()).format(dtf) : "";
                        tableModel.addRow(new Object[]{
                                orderID,
                                customerID,
                                vendorID,
                                orderType,
                                parts[4].trim(),
                                parts[5].trim(),
                                status,
                                formattedTs
                        });
                    }
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading orders file: " + ex.getMessage());
        }
    }

    // Called when the runner updates the status of a selected task.
    private void updateSelectedTask() {
        int selectedRow = tasksTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a task to update.");
            return;
        }
        String orderID = tableModel.getValueAt(selectedRow, 0).toString();
        String customerID = tableModel.getValueAt(selectedRow, 1).toString();
        String vendorID = tableModel.getValueAt(selectedRow, 2).toString();
        String orderType = tableModel.getValueAt(selectedRow, 3).toString();
        String itemList = tableModel.getValueAt(selectedRow, 4).toString();
        String newStatus = statusCombo.getSelectedItem().toString();

        if (!updateOrderStatus(orderID, newStatus)) {
            JOptionPane.showMessageDialog(this, "Failed to update order status.");
            return;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SS");
        String timestamp = LocalDateTime.now().format(formatter);

        if (newStatus.equalsIgnoreCase("Delivered")) {
            // When delivered, send notification to customer using itemList.
            sendCustomerNotification(customerID, itemList, timestamp);
            // Deduct 100 credits from vendor.
            updateVendorCredits(vendorID, -100);
            // Add 100 credits to delivery runner.
            updateDeliveryRunnerCredits(deliveryRunnerID, 100);
            // Write delivery history using deliveryRunnerID (first field).
            writeDeliveryHistory(deliveryRunnerID, 100, timestamp);
        } else if (newStatus.equalsIgnoreCase("Cancelled")) {
            sendCustomerNotification(customerID, "Your order (" + itemList + ") was cancelled.", timestamp);
        }
        JOptionPane.showMessageDialog(this, "Task status updated successfully.");
        loadTasks();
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
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 8 && parts[1].trim().equals(orderID)) {
                    parts[6] = newStatus;
                    line = String.join(",", parts);
                    updated = true;
                }
                updatedLines.add(line);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading orders file: " + ex.getMessage());
            return false;
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            for (String l : updatedLines) {
                writer.println(l);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error writing orders file: " + ex.getMessage());
            return false;
        }
        return updated;
    }

    // Sends a notification to the customer in CUSTOMER_NOTIF_FILE.
    // Format: customerUsername, itemlist, timestamp
    private void sendCustomerNotification(String customerID, String itemList, String timestamp) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(CUSTOMER_NOTIF_FILE, true))) {
            bw.write(customerID + "," + itemList + "," + timestamp);
            bw.newLine();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error sending customer notification: " + ex.getMessage());
        }
    }

    // Updates vendor credits in VENDOR_DETAILS_FILE by adding delta.
    private void updateVendorCredits(String vendorID, int delta) {
        File file = new File(VENDOR_DETAILS_FILE);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "Vendor details file not found.");
            return;
        }
        List<String> updatedLines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 6 && parts[0].trim().equals(vendorID)) {
                    double currentCredits = Double.parseDouble(parts[5].trim());
                    double newCredits = currentCredits + delta;
                    parts[5] = String.valueOf(newCredits);
                    line = String.join(",", parts);
                }
                updatedLines.add(line);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading vendor details: " + ex.getMessage());
            return;
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String l : updatedLines) {
                bw.write(l);
                bw.newLine();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error updating vendor details: " + ex.getMessage());
        }
    }

    // Updates delivery runner credits in DELIVERYRUNNER_DETAILS_FILE by adding delta.
    // If record has fewer than 6 fields, assume credits = 0 and append as sixth attribute.
    private void updateDeliveryRunnerCredits(String runnerID, int delta) {
        File file = new File(DELIVERYRUNNER_DETAILS_FILE);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "Delivery Runner details file not found.");
            return;
        }
        List<String> updatedLines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts[0].trim().equals(runnerID)) {
                    double currentCredits = 0;
                    if (parts.length >= 6) {
                        try {
                            currentCredits = Double.parseDouble(parts[5].trim());
                        } catch (NumberFormatException e) {
                            currentCredits = 0;
                        }
                        parts[5] = String.valueOf(currentCredits + delta);
                    } else {
                        String[] newParts = new String[6];
                        System.arraycopy(parts, 0, newParts, 0, parts.length);
                        newParts[5] = String.valueOf(0 + delta);
                        parts = newParts;
                    }
                    line = String.join(",", parts);
                }
                updatedLines.add(line);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading delivery runner details: " + ex.getMessage());
            return;
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String l : updatedLines) {
                bw.write(l);
                bw.newLine();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error updating delivery runner details: " + ex.getMessage());
        }
    }

    // Writes a delivery history record in HISTORY_FILE.
    // Format: deliveryRunnerUsername,100,timestamp
    private void writeDeliveryHistory(String runnerID, int amount, String timestamp) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(HISTORY_FILE, true))) {
            bw.write(runnerID + "," + amount + "," + timestamp);
            bw.newLine();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error writing delivery history: " + ex.getMessage());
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
