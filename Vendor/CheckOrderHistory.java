package Vendor;

import FinalAssignment.HomeCustomer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class CheckOrderHistory extends JFrame {
    private String vendorID;
    private JTable ordersTable;
    private DefaultTableModel tableModel;
    private final String ORDERS_FILE = "Vendor/orders.txt";  // CSV: vendorID,orderID,customerID,orderType,itemList,amount,status,timestamp

    // Filter dropdown and summary label.
    private JComboBox<String> filterCombo;
    private JButton refreshButton;
    private JLabel summaryLabel;

    private final String[] filterOptions = {"Today", "This Week", "This Month", "This Quarter", "All Time"};

    public CheckOrderHistory(String vendorID) {
        this.vendorID = vendorID;
        setTitle("Check Order History");
        setSize(800, 600);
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
            new VendorDashboard(vendorID).setVisible(true);
            dispose();
        });
        topPanel.add(backButton, BorderLayout.WEST);
        JLabel titleLabel = new JLabel("Order History", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        topPanel.add(titleLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel: Table for displaying orders.
        tableModel = new DefaultTableModel(
                new Object[]{"Order ID", "Customer ID", "Order Type", "Item List", "Amount", "Status", "Timestamp"}, 0);
        ordersTable = new JTable(tableModel);
        ordersTable.setRowHeight(30);
        JScrollPane tableScrollPane = new JScrollPane(ordersTable);
        add(tableScrollPane, BorderLayout.CENTER);

        // Bottom Panel: Contains filter controls and summary label.
        JPanel bottomPanel = new JPanel(new BorderLayout());

        // Left part: Filter controls.
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Select Time Period:"));
        filterCombo = new JComboBox<>(filterOptions);
        filterPanel.add(filterCombo);
        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadOrders());
        filterPanel.add(refreshButton);
        bottomPanel.add(filterPanel, BorderLayout.WEST);

        // Right part: Summary label.
        summaryLabel = new JLabel("Total Orders: 0, Total Revenue: 0");
        summaryLabel.setFont(new Font("Arial", Font.BOLD, 16));
        bottomPanel.add(summaryLabel, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        // Initially load orders.
        loadOrders();
        setVisible(true);
    }

    // Loads orders for this vendor that are considered historical.
    // Historical orders: orders whose status is not one of:
    // Pending, Accepted, Preparing, Ready for Pickup, Out for Delivery.
    // (i.e. only include orders with status Delivered, Cancelled, Declined, etc.)
    private void loadOrders() {
        tableModel.setRowCount(0);
        double totalRevenue = 0;
        int totalOrders = 0;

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
                int startMonth = month - (month - 1) % 3;  // e.g., if month=5 then startMonth=4.
                start = LocalDate.of(now.getYear(), startMonth, 1).atStartOfDay();
                break;
            case "All Time":
            default:
                start = LocalDateTime.of(1970, 1, 1, 0, 0);
                break;
        }
        LocalDateTime end = now;  // Consider orders up to now.

        File file = new File(ORDERS_FILE);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "Orders file not found.");
            return;
        }

        // We'll assume that the timestamp stored is a long (milliseconds).
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                // CSV format: vendorID,orderID,customerID,orderType,itemList,amount,status,timestamp
                String[] parts = line.split(",");
                if (parts.length >= 8) {
                    String fileVendorID = parts[0].trim();
                    if (!fileVendorID.equals(vendorID)) continue;
                    String status = parts[6].trim();
                    // Only include orders that are not in progress.
                    if (status.equalsIgnoreCase("Pending") ||
                            status.equalsIgnoreCase("Accepted") ||
                            status.equalsIgnoreCase("Preparing") ||
                            status.equalsIgnoreCase("Ready for Pickup") ||
                            status.equalsIgnoreCase("Out for Delivery")) {
                        continue;
                    }
                    // Parse timestamp (assume it's a long value).
                    long ts;
                    try {
                        ts = Long.parseLong(parts[7].trim());
                    } catch (NumberFormatException ex) {
                        continue; // Skip if timestamp is not valid.
                    }
                    LocalDateTime orderTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(ts), ZoneId.systemDefault());
                    if (orderTime.isBefore(start) || orderTime.isAfter(end)) {
                        continue;
                    }
                    // Add row to table.
                    tableModel.addRow(new Object[]{
                            parts[1].trim(),   // Order ID
                            parts[2].trim(),   // Customer ID
                            parts[3].trim(),   // Order Type
                            parts[4].trim(),   // Item List
                            parts[5].trim(),   // Amount
                            status,
                            orderTime.format(formatter)  // Formatted timestamp
                    });
                    totalOrders++;
                    try {
                        totalRevenue += Double.parseDouble(parts[5].trim());
                    } catch (NumberFormatException nfe) {
                        // Skip if parsing fails.
                    }
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading orders file: " + ex.getMessage());
        }
        summaryLabel.setText("Total Orders: " + totalOrders + ", Total Revenue: " + totalRevenue);
    }
}
