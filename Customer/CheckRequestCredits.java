package Customer;

import FinalAssignment.HomeCustomer;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CheckRequestCredits extends JFrame {
    private final String CUSTOMER_DETAILS_FILE = "Customer/customer_details.txt";
    private final String TOPUP_REQUESTS_FILE = "Admin/topup_requests.txt";
    private final String ADMIN_NOTIF_FILE = "Admin/notifications.txt"; // New notifications file for admin

    private JLabel creditLabel;
    private JTextField requestField;
    private String username; // This must be passed from CustomerDashboard

    public CheckRequestCredits(String username) {
        this.username = username;
        setTitle("Check/Request Credits");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top panel with back arrow and title label
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        JButton backButton = new JButton("\u2190"); // left arrow
        backButton.setFont(new Font("Arial", Font.BOLD, 18));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            new CustomerDashboard(username).setVisible(true);
            dispose();
        });
        topPanel.add(backButton, BorderLayout.WEST);

        JLabel titleLabel = new JLabel("Check/Request Credits", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        topPanel.add(titleLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Middle panel: Display current credits
        JPanel middlePanel = new JPanel(new FlowLayout());
        middlePanel.setOpaque(false);
        creditLabel = new JLabel("Your Current Credits: " + getCustomerCredit());
        creditLabel.setFont(new Font("Arial", Font.BOLD, 16));
        middlePanel.add(creditLabel);
        add(middlePanel, BorderLayout.CENTER);

        // Bottom panel: Request input and buttons
        JPanel bottomPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        JPanel inputPanel = new JPanel(new FlowLayout());
        JLabel instructionLabel = new JLabel("Enter amount to request:");
        instructionLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        inputPanel.add(instructionLabel);

        requestField = new JTextField();
        requestField.setPreferredSize(new Dimension(100, 25));
        inputPanel.add(requestField);
        bottomPanel.add(inputPanel);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton requestButton = new JButton("Request Credit");
        requestButton.setPreferredSize(new Dimension(140, 30));
        buttonPanel.add(requestButton);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setPreferredSize(new Dimension(100, 30));
        buttonPanel.add(refreshButton);
        bottomPanel.add(buttonPanel);

        add(bottomPanel, BorderLayout.SOUTH);

        // Action listeners
        requestButton.addActionListener(e -> processRequest());
        refreshButton.addActionListener(e -> refreshCredit());

        setVisible(true);
    }

    // Retrieves the current credit for the logged in customer.
    private double getCustomerCredit() {
        File file = new File(CUSTOMER_DETAILS_FILE);
        if (!file.exists()) {
            return 0;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 1 && parts[0].trim().equals(username)) {
                    if (parts.length >= 6) {
                        return Double.parseDouble(parts[5].trim());
                    } else {
                        return 0;
                    }
                }
            }
        } catch (IOException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error reading customer credit: " + ex.getMessage());
        }
        return 0;
    }

    // Processes the credit request.
    private void processRequest() {
        String requestStr = requestField.getText().trim();
        if (requestStr.isEmpty() || !requestStr.matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid positive number.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int requestedAmount = Integer.parseInt(requestStr);
        try (PrintWriter writer = new PrintWriter(new FileWriter(TOPUP_REQUESTS_FILE, true))) {
            // Format: Username,Requested_Amount,Approve,Decline.
            writer.println(username + "," + requestedAmount + ",Pending,Pending");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error processing request: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // Send notification to admin.
        sendAdminNotification(username, requestedAmount);
        JOptionPane.showMessageDialog(this, "Your request has been sent.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    // Sends a notification to the admin in "Admin/notifications.txt"
    // Format: username, requested X credits, timestamp
    private void sendAdminNotification(String username, int amount) {
        String adminNotifFile = ADMIN_NOTIF_FILE;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String timestamp = LocalDateTime.now().format(formatter);
        try (PrintWriter writer = new PrintWriter(new FileWriter(adminNotifFile, true))) {
            writer.println(username + ", requested " + amount + " credits, " + timestamp);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error sending admin notification: " + ex.getMessage());
        }
    }

    // Refreshes the displayed credit amount.
    private void refreshCredit() {
        creditLabel.setText("Your Current Credits: " + getCustomerCredit());
    }
}
