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

public class CheckOrderHistory extends JFrame {
    private String customerID;
    private final String ORDERS_FILE = "Vendor/orders.txt";  // Format: vendorID,orderID,customerID,orderType,itemList,amount,status,timestamp
    private final String VENDOR_NOTIF_FILE = "Vendor/notifications.txt";
    private JTable ordersTable;
    private DefaultTableModel tableModel;
    private JLabel summaryLabel;
    private JComboBox<String> filterCombo;

    private final String[] filterOptions = {"Today", "This Week", "This Month", "This Quarter", "All Time"};

    public CheckOrderHistory(String customerID) {
        this.customerID = customerID;
        setTitle("Check Order History");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top Panel: Back arrow and title.
        JPanel topPanel = new JPanel(new BorderLayout());
        JButton backButton = new JButton("\u2190"); // left arrow icon.
        backButton.setFont(new Font("Arial", Font.BOLD, 18));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            new CustomerDashboard(customerID).setVisible(true);
            dispose();
        });
        topPanel.add(backButton, BorderLayout.WEST);
        JLabel titleLabel = new JLabel("Order History", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        topPanel.add(titleLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel: Table to display past orders.
        String[] columnNames = {"Order ID", "Vendor ID", "Order Type", "Item List", "Amount", "Status", "Timestamp", "Reorder"};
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
        // Set custom renderer and editor for the Reorder button column.
        ordersTable.getColumn("Reorder").setCellRenderer(new ButtonRenderer());
        ordersTable.getColumn("Reorder").setCellEditor(new ButtonEditor(new JCheckBox()));
        JScrollPane tableScrollPane = new JScrollPane(ordersTable);
        add(tableScrollPane, BorderLayout.CENTER);

        // Bottom Panel: Filter drop-down, Refresh button and summary label.
        JPanel bottomPanel = new JPanel(new BorderLayout());
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Filter by:"));
        filterCombo = new JComboBox<>(filterOptions);
        filterPanel.add(filterCombo);
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadOrders());
        filterPanel.add(refreshButton);
        bottomPanel.add(filterPanel, BorderLayout.WEST);
        summaryLabel = new JLabel("Total Orders: 0, Total Spent: 0");
        summaryLabel.setFont(new Font("Arial", Font.BOLD, 16));
        bottomPanel.add(summaryLabel, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        // Load orders initially.
        loadOrders();
        setVisible(true);
    }

    // Loads orders for this customer. Only orders that are complete (i.e. not in progress) are shown.
    private void loadOrders() {
        tableModel.setRowCount(0);
        int totalOrders = 0;
        double totalSpent = 0;

        // Determine time filter range.
        String selectedFilter = filterCombo.getSelectedItem().toString();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start;
        switch (selectedFilter) {
            case "Today":
                start = now.toLocalDate().atStartOfDay();
                break;
            case "This Week":
                start = now.with(DayOfWeek.MONDAY).toLocalDate().atStartOfDay();
                break;
            case "This Month":
                start = now.withDayOfMonth(1).toLocalDate().atStartOfDay();
                break;
            case "This Quarter":
                int month = now.getMonthValue();
                int startMonth = month - (month - 1) % 3;
                start = LocalDate.of(now.getYear(), startMonth, 1).atStartOfDay();
                break;
            default:
                start = LocalDateTime.of(1970, 1, 1, 0, 0);
                break;
        }
        LocalDateTime end = now;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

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
                if (parts.length >= 8) {
                    String custID = parts[2].trim();
                    if (!custID.equals(customerID)) continue;

                    String status = parts[6].trim();
                    // Exclude orders still in progress.
                    if (status.equalsIgnoreCase("Pending") ||
                            status.equalsIgnoreCase("Accepted") ||
                            status.equalsIgnoreCase("Preparing") ||
                            status.equalsIgnoreCase("Ready for Pickup") ||
                            status.equalsIgnoreCase("Out for Delivery")) {
                        continue;
                    }

                    long ts;
                    try {
                        ts = Long.parseLong(parts[7].trim());
                    } catch(NumberFormatException ex) {
                        continue;
                    }
                    LocalDateTime orderTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(ts), ZoneId.systemDefault());
                    if (orderTime.isBefore(start) || orderTime.isAfter(end)) continue;

                    // Create a Reorder button for this row.
                    JButton reorderButton = new JButton("Reorder");
                    reorderButton.addActionListener(e -> showReorderDialog(parts));

                    tableModel.addRow(new Object[]{
                            parts[1].trim(),   // Order ID
                            parts[0].trim(),   // Vendor ID
                            parts[3].trim(),   // Order Type
                            parts[4].trim(),   // Item List
                            parts[5].trim(),   // Amount
                            status,
                            orderTime.format(formatter),
                            reorderButton
                    });
                    totalOrders++;
                    try {
                        totalSpent += Double.parseDouble(parts[5].trim());
                    } catch (NumberFormatException nfe) {
                        // Ignore parsing errors.
                    }
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading orders file: " + ex.getMessage());
        }
        summaryLabel.setText("Total Orders: " + totalOrders + ", Total Spent: " + totalSpent);
    }

    // Shows a dialog to allow the customer to adjust quantity and order type for reordering.
    // The parts array is the original order record.
    private void showReorderDialog(String[] parts) {
        // Extract original details.
        String vendorID = parts[0].trim();
        String originalOrderID = parts[1].trim();
        String orderTypeOrig = parts[3].trim();
        String itemList = parts[4].trim();  // assumed format: "ItemName xQuantity"
        String amountStr = parts[5].trim();
        double originalAmount;
        try {
            originalAmount = Double.parseDouble(amountStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid amount format in order.");
            return;
        }

        // Parse original quantity from itemList. Assume format "ItemName xQuantity"
        String itemName;
        int originalQuantity = 1;
        if(itemList.contains(" x")) {
            int idx = itemList.lastIndexOf(" x");
            itemName = itemList.substring(0, idx).trim();
            try {
                originalQuantity = Integer.parseInt(itemList.substring(idx + 2).trim());
            } catch(NumberFormatException ex) {
                originalQuantity = 1;
            }
        } else {
            itemName = itemList;
        }

        // Calculate unit price.
        double unitPrice = originalAmount / originalQuantity;

        // Create dialog.
        JDialog dialog = new JDialog(this, "Reorder", true);
        dialog.setSize(350, 250);
        dialog.setLayout(new GridLayout(5, 2, 10, 10));
        dialog.setLocationRelativeTo(this);

        dialog.add(new JLabel("Item:"));
        dialog.add(new JLabel(itemName));

        dialog.add(new JLabel("Unit Price:"));
        dialog.add(new JLabel(String.valueOf(unitPrice)));

        dialog.add(new JLabel("New Quantity:"));
        JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(originalQuantity, 1, 100, 1));
        dialog.add(quantitySpinner);

        dialog.add(new JLabel("Order Type:"));
        String[] orderTypes = {"Dine-in", "Takeaway", "Delivery +100 credits"};
        JComboBox<String> orderTypeCombo = new JComboBox<>(orderTypes);
        orderTypeCombo.setSelectedItem(orderTypeOrig);
        dialog.add(orderTypeCombo);

        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Cancel");
        dialog.add(okButton);
        dialog.add(cancelButton);

        okButton.addActionListener(e -> {
            int newQuantity = (Integer) quantitySpinner.getValue();
            String newOrderType = orderTypeCombo.getSelectedItem().toString();
            // Calculate new amount.
            double newAmount = unitPrice * newQuantity;
            if(newOrderType.startsWith("Delivery")) {
                newAmount += 100;
            }
            // New itemList, update quantity.
            String newItemList = itemName + " x" + newQuantity;
            String newOrderID = String.valueOf(System.currentTimeMillis());
            String newStatus = "Pending";
            // Use formatted timestamp.
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SS");
            String newTimestamp = LocalDateTime.now().format(formatter);

            String newOrderRecord = vendorID + "," + newOrderID + "," + customerID + "," + newOrderType + "," + newItemList + "," + newAmount + "," + newStatus + "," + newTimestamp;

            // Append the new order record.
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(ORDERS_FILE, true))) {
                bw.write(newOrderRecord);
                bw.newLine();
            } catch(IOException ex) {
                JOptionPane.showMessageDialog(this, "Error placing reorder: " + ex.getMessage());
                dialog.dispose();
                return;
            }
            // Send notification to vendor with formatted timestamp.
            String notifRecord = vendorID + "," + newOrderID + "," + customerID + "," + newOrderType + "," + newItemList + "," + newTimestamp;
            try (BufferedWriter bw = new BufferedWriter(new FileWriter("Vendor/notifications.txt", true))) {
                bw.write(notifRecord);
                bw.newLine();
            } catch(IOException ex) {
                JOptionPane.showMessageDialog(this, "Error sending notification to vendor: " + ex.getMessage());
            }
            JOptionPane.showMessageDialog(this, "Reorder placed successfully!");
            dialog.dispose();
            loadOrders();
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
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
