package Vendor;

import FinalAssignment.HomeCustomer;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class VendorNotifications extends JFrame {
    private String vendorID;
    private final String NOTIFICATIONS_FILE = "Vendor/notifications.txt";
    private DefaultListModel<String> listModel;
    private JList<String> notificationList;

    public VendorNotifications(String vendorID) {
        this.vendorID = vendorID;
        setTitle("Vendor Notifications");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top Panel: Back arrow and title.
        JPanel topPanel = new JPanel(new BorderLayout());
        JButton backButton = new JButton("\u2190"); // Left arrow icon.
        backButton.setFont(new Font("Arial", Font.BOLD, 18));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            new VendorDashboard(vendorID).setVisible(true);
            dispose();
        });
        topPanel.add(backButton, BorderLayout.WEST);
        JLabel titleLabel = new JLabel("Your Notifications", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        topPanel.add(titleLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel: List to display notifications.
        listModel = new DefaultListModel<>();
        notificationList = new JList<>(listModel);
        notificationList.setFont(new Font("Arial", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(notificationList);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Panel: Clear and Refresh buttons.
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton clearButton = new JButton("Clear Notifications");
        clearButton.addActionListener(e -> clearNotifications());
        bottomPanel.add(clearButton);
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadNotifications());
        bottomPanel.add(refreshButton);
        add(bottomPanel, BorderLayout.SOUTH);

        loadNotifications();
        setVisible(true);
    }

    // Loads notifications from the file for this vendor.
    private void loadNotifications() {
        listModel.clear();
        File file = new File(NOTIFICATIONS_FILE);
        if (!file.exists()) {
            return;
        }
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                // Expecting format: VendorID,OrderID,customerID,Order Type,Item list,timestamp
                // Use split limit of 6 so that any commas in item list are not split.
                String[] parts = line.split(",", 6);
                if (parts.length >= 6) {
                    String fileVendorID = parts[0].trim();
                    if (fileVendorID.equals(vendorID)) {
                        String orderID = parts[1].trim();
                        String customerID = parts[2].trim();
                        String orderType = parts[3].trim();
                        String itemList = parts[4].trim();
                        String timestamp = parts[5].trim();
                        String display = "OrderID: " + orderID + " | Customer: " + customerID +
                                " | " + orderType + " | " + itemList + " | " + timestamp;
                        listModel.addElement(display);
                    }
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading notifications: " + ex.getMessage());
        }
    }

    // Clears notifications for this vendor.
    private void clearNotifications() {
        List<String> remaining = new ArrayList<>();
        File file = new File(NOTIFICATIONS_FILE);
        if (!file.exists()) {
            return;
        }
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                String[] parts = line.split(",", 2);
                if (parts.length >= 1) {
                    String fileVendorID = parts[0].trim();
                    if (!fileVendorID.equals(vendorID)) {
                        remaining.add(line);
                    }
                } else {
                    remaining.add(line);
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading notifications for clearing: " + ex.getMessage());
            return;
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            for (String s : remaining) {
                writer.println(s);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error clearing notifications: " + ex.getMessage());
        }
        loadNotifications();
        JOptionPane.showMessageDialog(this, "Notifications cleared.");
    }
}
