package Customer;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerNotifications extends JFrame {
    private String customerID;
    private final String NOTIFICATIONS_FILE = "Customer/notifications.txt";
    private DefaultListModel<String> listModel;
    private JList<String> notificationList;

    public CustomerNotifications(String customerID) {
        this.customerID = customerID;
        setTitle("Notifications");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top Panel: Back arrow and title.
        JPanel topPanel = new JPanel(new BorderLayout());
        JButton backButton = new JButton("\u2190");  // Unicode for left arrow.
        backButton.setFont(new Font("Arial", Font.BOLD, 18));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            new CustomerDashboard(customerID).setVisible(true);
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

    // Loads notifications for this customer from the file.
    private void loadNotifications() {
        listModel.clear();
        File file = new File(NOTIFICATIONS_FILE);
        if (!file.exists()) {
            // No notifications file means no notifications.
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            // Use split limit 3 to ensure the message remains intact if it contains commas.
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", 3);
                if (parts.length >= 3) {
                    String cust = parts[0].trim();
                    if (cust.equals(customerID)) {
                        String message = parts[1].trim();
                        String timestamp = parts[2].trim();
                        listModel.addElement(timestamp + " - " + message);
                    }
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading notifications: " + ex.getMessage());
        }
    }

    // Clears all notifications for the current customer.
    private void clearNotifications() {
        List<String> remaining = new ArrayList<>();
        File file = new File(NOTIFICATIONS_FILE);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            // Use split limit 3.
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", 3);
                if (parts.length >= 3) {
                    String cust = parts[0].trim();
                    if (!cust.equals(customerID)) {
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
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            for (String s : remaining) {
                pw.println(s);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error clearing notifications: " + ex.getMessage());
        }
        loadNotifications();
        JOptionPane.showMessageDialog(this, "Notifications cleared.");
    }
}
