package Admin;

import FinalAssignment.HomeCustomer;
import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JFrame {

    public AdminDashboard() {
        setTitle("Admin Dashboard");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Top Panel: Back arrow, welcome label, and notification bell icon.
        JPanel topPanel = new JPanel(new BorderLayout());

        // Back arrow on the left.
        JButton backButton = new JButton("\u2190"); // Unicode left arrow
        backButton.setFont(new Font("Arial", Font.BOLD, 18));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            new HomeCustomer().setVisible(true);
            dispose();
        });
        topPanel.add(backButton, BorderLayout.WEST);

        // Center: Welcome label.
        JLabel welcomeLabel = new JLabel("Welcome, Admin!", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Times New Roman", Font.BOLD, 24));
        topPanel.add(welcomeLabel, BorderLayout.CENTER);

        // Right: Notification bell icon.
        JPanel notifPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        notifPanel.setOpaque(false);
        notifPanel.add(new AdminNotificationButton());
        topPanel.add(notifPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Center Region: Features Panel with two buttons.
        JPanel featuresPanel = new JPanel(new GridLayout(2, 1, 10, 10));

        // Manage Users Button.
        JButton manageUsersButton = new JButton("Manage Users");
        manageUsersButton.setPreferredSize(new Dimension(200, 50));
        manageUsersButton.addActionListener(e -> {
            new ManageUser(this);
            setVisible(false);
        });
        featuresPanel.add(manageUsersButton);

        // Credit-TopUp Button.
        JButton creditTopUpButton = new JButton("Credit-TopUp");
        creditTopUpButton.setPreferredSize(new Dimension(200, 50));
        creditTopUpButton.addActionListener(e -> {
            new CreditTopUpDashboard(this);
            setVisible(false);
        });
        featuresPanel.add(creditTopUpButton);

        // Center the features panel in a container panel.
        JPanel centerPanel = new JPanel(new FlowLayout());
        centerPanel.add(featuresPanel);
        add(centerPanel, BorderLayout.CENTER);

        // Bottom Region: Placeholder for future features.
        JPanel southPanel = new JPanel();
        add(southPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    // Method to show the AdminDashboard again if needed.
    public void showDashboard() {
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminDashboard());
    }
}
