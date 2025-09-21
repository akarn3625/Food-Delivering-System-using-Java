package Vendor;

import FinalAssignment.HomeCustomer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public class ViewOrderList extends JFrame {
    private String vendorID;
    private DefaultTableModel tableModel;
    private JTable table;
    private final String ordersFilePath = "Vendor/orders.txt"; // CSV: vendorID,orderID,customerID,orderType,itemList,amount,status,timestamp
    private final String notificationsFilePath = "Customer/notifications.txt"; // CSV: customerID,message,timestamp

    public ViewOrderList(String vendorID) {
        this.vendorID = vendorID;
        setTitle("View Order List");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top panel with back button and title
        JPanel topPanel = new JPanel(new BorderLayout());
        JButton backButton = new JButton("\u2190"); // Back arrow icon
        backButton.setFont(new Font("Arial", Font.BOLD, 18));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            new VendorDashboard(vendorID).setVisible(true);
            dispose();
        });
        topPanel.add(backButton, BorderLayout.WEST);

        JLabel titleLabel = new JLabel("View Order List", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        topPanel.add(titleLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Table for displaying orders including the timestamp
        tableModel = new DefaultTableModel(new Object[]{"Order ID", "Customer ID", "Order Type", "Item List", "Amount", "Status", "Timestamp"}, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom panel with Accept, Decline, and Refresh buttons
        JPanel bottomPanel = new JPanel(new FlowLayout());
        JButton acceptButton = new JButton("Accept Order");
        JButton declineButton = new JButton("Decline Order");
        JButton refreshButton = new JButton("Refresh");
        bottomPanel.add(acceptButton);
        bottomPanel.add(declineButton);
        bottomPanel.add(refreshButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // Load orders (only orders with vendorID matching and status "Pending")
        loadTableData();

        // Button actions
        acceptButton.addActionListener(e -> acceptOrder());
        declineButton.addActionListener(e -> declineOrder());
        refreshButton.addActionListener(e -> loadTableData());

        setVisible(true);
    }

    // Loads orders for this vendor (only pending orders) including the timestamp.
    private void loadTableData() {
        tableModel.setRowCount(0);
        File file = new File(ordersFilePath);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Expected CSV: vendorID,orderID,customerID,orderType,itemList,amount,status,timestamp
                String[] parts = line.split(",");
                if (parts.length >= 8) {
                    String fileVendorID = parts[0].trim();
                    String orderID = parts[1].trim();
                    String customerID = parts[2].trim();
                    String orderType = parts[3].trim();
                    String itemList = parts[4].trim();
                    String amount = parts[5].trim();
                    String status = parts[6].trim();
                    String timestamp = parts[7].trim();
                    if (fileVendorID.equals(vendorID) && status.equalsIgnoreCase("Pending")) {
                        tableModel.addRow(new Object[]{orderID, customerID, orderType, itemList, amount, status, timestamp});
                    }
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading orders file: " + ex.getMessage());
        }
    }

    // Updates the order status if accepted or removes the order if declined.
    // For accepted orders, the order record remains (with updated status).
    // For declined orders, the record is removed.
    private void updateOrderStatus(String orderID, String newStatus) {
        File file = new File(ordersFilePath);
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Expected CSV: vendorID,orderID,customerID,orderType,itemList,amount,status,timestamp
                String[] parts = line.split(",");
                if (parts.length >= 8) {
                    String fileVendorID = parts[0].trim();
                    String currentOrderID = parts[1].trim();
                    if (fileVendorID.equals(vendorID) && currentOrderID.equals(orderID)) {
                        if(newStatus.equals("Accepted")) {
                            // Update status to Accepted and preserve timestamp.
                            String originalTimestamp = parts[7].trim();
                            line = fileVendorID + "," + parts[1].trim() + "," + parts[2].trim() + "," +
                                    parts[3].trim() + "," + parts[4].trim() + "," + parts[5].trim() + "," + newStatus + "," + originalTimestamp;
                            lines.add(line);
                        }
                        // For Declined orders, do not add the record (i.e. remove it).
                    } else {
                        lines.add(line);
                    }
                } else {
                    lines.add(line);
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading orders file: " + ex.getMessage());
            return;
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error writing orders file: " + ex.getMessage());
        }
    }

    // Sends a notification to the customer by appending to the notifications.txt file.
    private void sendNotification(String customerID, String message) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSS");
        String timestamp = LocalDateTime.now().format(formatter);
        String record = customerID + "," + message + "," + timestamp;
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(notificationsFilePath, true))) {
            bw.write(record);
            bw.newLine();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error writing notification: " + ex.getMessage());
        }
    }


    private void acceptOrder() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order to accept.");
            return;
        }
        String orderID = tableModel.getValueAt(selectedRow, 0).toString();
        String customerID = tableModel.getValueAt(selectedRow, 1).toString();
        String amountStr = tableModel.getValueAt(selectedRow, 4).toString();
        double orderAmount;
        try {
            orderAmount = Double.parseDouble(amountStr);
        } catch(NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid order amount.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to accept order " + orderID + "?", "Confirm Acceptance", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            updateOrderStatus(orderID, "Accepted");
            // Add order amount to vendor's credit.
            double currentVendorCredit = getVendorCredit(vendorID);
            updateVendorCredit(vendorID, currentVendorCredit + orderAmount);
            sendNotification(customerID, "Your order " + orderID + " has been accepted.");
            loadTableData();
        }
    }

    private void declineOrder() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order to decline.");
            return;
        }
        String orderID = tableModel.getValueAt(selectedRow, 0).toString();
        String customerID = tableModel.getValueAt(selectedRow, 1).toString();
        String amountStr = tableModel.getValueAt(selectedRow, 4).toString();
        double orderAmount;
        try {
            orderAmount = Double.parseDouble(amountStr);
        } catch(NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid order amount.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to decline order " + orderID + "?", "Confirm Decline", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            // Remove the order record (declined orders are deleted)
            updateOrderStatus(orderID, "Declined");
            // Refund: add order amount back to customer's credit.
            double currentCustomerCredit = getCustomerCredit(customerID);
            updateCustomerCredit(customerID, currentCustomerCredit + orderAmount);
            sendNotification(customerID, "Your order " + orderID + " has been declined. Your amount will be refunded.");
            loadTableData();
        }
    }

    // Reads the customer's credit from Customer/customer_details.txt.
    private double getVendorCredit(String vendID) {
        File file = new File("Vendor/vendor_details.txt");
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "Vendor details file not found.");
            return 0;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 1) {
                    String id = parts[0].trim();
                    if (id.equals(vendID)) {
                        if (parts.length < 6) {
                            // If credit attribute is missing, assume 0.
                            return 0;
                        } else {
                            return Double.parseDouble(parts[5].trim());
                        }
                    }
                }
            }
        } catch (IOException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error reading vendor credit: " + ex.getMessage());
        }
        return 0;
    }

    // Updates the vendor's credit in Vendor/vendor_details.txt.
    // If there are fewer than 6 attributes, the new credit is appended as the sixth attribute.
    private boolean updateVendorCredit(String vendID, double newCredit) {
        File file = new File("Vendor/vendor_details.txt");
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "Vendor details file not found.");
            return false;
        }
        java.util.List<String> lines = new ArrayList<>();
        boolean updated = false;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 1) {
                    String id = parts[0].trim();
                    if (id.equals(vendID)) {
                        String newLine;
                        if (parts.length < 6) {
                            // Append the new credit as the sixth attribute.
                            newLine = line + "," + newCredit;
                        } else {
                            parts[5] = String.valueOf(newCredit);
                            newLine = String.join(",", parts);
                        }
                        lines.add(newLine);
                        updated = true;
                    } else {
                        lines.add(line);
                    }
                } else {
                    lines.add(line);
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading vendor details: " + ex.getMessage());
            return false;
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error updating vendor details: " + ex.getMessage());
            return false;
        }
        return updated;
    }

    private double getCustomerCredit(String custID) {
        File file = new File("Customer/customer_details.txt");
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "Customer details file not found.");
            return 0;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    String id = parts[0].trim();
                    if (id.equals(custID)) {
                        return Double.parseDouble(parts[5].trim());
                    }
                }
            }
        } catch (IOException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error reading customer credit: " + ex.getMessage());
        }
        return 0;
    }
    // Updates the customer's credit in Customer/customer_details.txt.
// Assumes the first attribute is customerID and the sixth attribute is the credit amount.
    private boolean updateCustomerCredit(String custID, double newCredit) {
        File file = new File("Customer/customer_details.txt");
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "Customer details file not found.");
            return false;
        }
        java.util.List<String> lines = new java.util.ArrayList<>();
        boolean updated = false;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    String id = parts[0].trim();
                    if (id.equals(custID)) {
                        parts[5] = String.valueOf(newCredit);
                        updated = true;
                    }
                    String newLine = String.join(",", parts);
                    lines.add(newLine);
                } else {
                    lines.add(line);
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading customer details: " + ex.getMessage());
            return false;
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error updating customer details: " + ex.getMessage());
            return false;
        }
        return updated;
    }

}
