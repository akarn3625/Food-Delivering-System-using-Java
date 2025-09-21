package Customer;

import FinalAssignment.HomeCustomer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;

public class CheckOrderStatus extends JFrame {
    private String customerID;
    private final String ORDERS_FILE = "Vendor/orders.txt";
    private JTable ordersTable;
    private DefaultTableModel tableModel;

    public CheckOrderStatus(String customerID) {
        this.customerID = customerID;
        setTitle("Check Order Status");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top panel with back arrow button and title.
        JPanel topPanel = new JPanel(new BorderLayout());
        JButton backButton = new JButton("\u2190");
        backButton.setFont(new Font("Arial", Font.BOLD, 18));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            new CustomerDashboard(customerID).setVisible(true);
            dispose();
        });
        topPanel.add(backButton, BorderLayout.WEST);

        JLabel titleLabel = new JLabel("Check Order Status", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        topPanel.add(titleLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Center panel: Table to display orders.
        tableModel = new DefaultTableModel(
                new Object[]{"Order ID", "Vendor ID", "Order Type", "Item List", "Amount", "Status", "Timestamp"}, 0);
        ordersTable = new JTable(tableModel);
        ordersTable.setRowHeight(30);
        JScrollPane scrollPane = new JScrollPane(ordersTable);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom panel: Refresh button.
        JPanel bottomPanel = new JPanel(new FlowLayout());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadOrders());
        bottomPanel.add(refreshButton);
        add(bottomPanel, BorderLayout.SOUTH);

        loadOrders();
        setVisible(true);
    }

    // Loads orders from ORDERS_FILE and filters by customerID.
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
                // CSV: vendorID,orderID,customerID,orderType,itemList,amount,status,timestamp
                String[] parts = line.split(",");
                if (parts.length >= 8) {
                    String custID = parts[2].trim();
                    if (custID.equals(customerID)) {
                        tableModel.addRow(new Object[]{
                                parts[1].trim(),   // orderID
                                parts[0].trim(),   // vendorID
                                parts[3].trim(),   // orderType
                                parts[4].trim(),   // itemList
                                parts[5].trim(),   // amount
                                parts[6].trim(),   // status
                                parts[7].trim()    // timestamp
                        });
                    }
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading orders file: " + ex.getMessage());
        }
    }
}
