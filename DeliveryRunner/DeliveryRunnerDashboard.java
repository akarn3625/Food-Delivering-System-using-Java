package DeliveryRunner;

import FinalAssignment.HomeCustomer;
import javax.swing.*;
import java.awt.*;

public class DeliveryRunnerDashboard extends JFrame {
    private String deliveryRunnerID; // Passed in as username

    public DeliveryRunnerDashboard(String username) {
        this.deliveryRunnerID = username;
        setTitle("Delivery Runner Dashboard");
        setSize(600, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top Panel: Back arrow, welcome label, and notification bell icon.
        JPanel topPanel = new JPanel(new BorderLayout());

        // Back arrow on the left.
        JButton backButton = new JButton("\u2190"); // Back arrow icon.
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
        JLabel welcomeLabel = new JLabel("Welcome, " + deliveryRunnerID + "!", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        topPanel.add(welcomeLabel, BorderLayout.CENTER);

        // Right: Notification bell icon.
        JPanel notifPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        notifPanel.setOpaque(false);
        notifPanel.add(new DeliveryRunnerNotificationButton(deliveryRunnerID));
        topPanel.add(notifPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Center Panel: Feature Buttons.
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        String[] buttonNames = {
                "View Task",
                "Update Task Status",
                "Check Task History",
                "Check Balance"
        };

        for (String name : buttonNames) {
            JButton button = createButton(name);
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.setMaximumSize(new Dimension(400, 40));
            buttonPanel.add(button);
            buttonPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }
        add(buttonPanel, BorderLayout.CENTER);
        setVisible(true);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        if(text.equals("View Task")) {
            button.addActionListener(e -> {
                new ViewTask(deliveryRunnerID).setVisible(true);
                dispose();
            });
        }
        else if(text.equals("Update Task Status")) {
            button.addActionListener(e -> {
                new UpdateTaskStatus(deliveryRunnerID).setVisible(true);
                dispose();
            });
        }
        else if(text.equals("Check Task History")) {
            button.addActionListener(e -> {
                new CheckTaskHistory(deliveryRunnerID).setVisible(true);
                dispose();
            });
        }
        else if(text.equals("Check Balance")) {
            button.addActionListener(e -> {
                new CheckBalance(deliveryRunnerID).setVisible(true);
                dispose();
            });
        }
        else {
            button.addActionListener(e ->
                    JOptionPane.showMessageDialog(this, text + " feature coming soon!")
            );
        }
        return button;
    }
}
