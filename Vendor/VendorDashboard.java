package Vendor;

import FinalAssignment.HomeCustomer;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class VendorDashboard extends JFrame {
    private String vendorID; // Passed in as username

    public VendorDashboard(String username) {
        this.vendorID = username;
        setTitle("Vendor Dashboard");
        setSize(600, 600); // Adjusted height for vertical button layout
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top panel with back button, welcome label, and notification bell.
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
        JLabel welcomeLabel = new JLabel("Welcome, " + vendorID + "!", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        topPanel.add(welcomeLabel, BorderLayout.CENTER);

        // Right: Notification bell.
        JPanel notifPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        notifPanel.setOpaque(false);
        notifPanel.add(new VendorNotificationButton(vendorID));
        topPanel.add(notifPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Panel for feature buttons with vertical layout (without a plain Notifications button).
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));

        // Array of vendor feature button names (excluding "Notifications").
        String[] buttonNames = {
                "Manage Menu Items",
                "View Order List",
                "Update Order Status",
                "Check Order History / Revenue",
                "Read Customer Reviews"
        };

        // Create and add each button with vertical spacing.
        for (String name : buttonNames) {
            JButton button = createButton(name);
            button.setAlignmentX(Component.CENTER_ALIGNMENT); // Center horizontally.
            button.setMaximumSize(new Dimension(400, 40)); // Fixed maximum size.
            buttonPanel.add(button);
            buttonPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Vertical spacing.
        }

        add(buttonPanel, BorderLayout.CENTER);
        setVisible(true);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        if (text.equals("Manage Menu Items")) {
            button.addActionListener(e -> {
                new ManageMenuItems(vendorID).setVisible(true);
                dispose();
            });
        } else if (text.equals("View Order List")) {
            button.addActionListener(e -> {
                new ViewOrderList(vendorID).setVisible(true);
                dispose();
            });
        } else if (text.equals("Update Order Status")) {
            button.addActionListener(e -> {
                new UpdateOrderStatus(vendorID).setVisible(true);
                dispose();
            });
        } else if (text.equals("Check Order History / Revenue")) {
            button.addActionListener(e -> {
                new CheckOrderHistory(vendorID).setVisible(true);
                dispose();
            });
        } else if (text.equals("Read Customer Reviews")) {
            button.addActionListener(e -> {
                new ReadCustomerReviews(vendorID).setVisible(true);
                dispose();
            });
        } else {
            button.addActionListener(e ->
                    JOptionPane.showMessageDialog(this, text + " feature coming soon!")
            );
        }
        return button;
    }

    // Custom notification button for vendors.
    class VendorNotificationButton extends JButton {
        private String vendorID;
        private int unreadCount;

        public VendorNotificationButton(String vendorID) {
            this.vendorID = vendorID;
            setPreferredSize(new Dimension(40, 40));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            // Load bell icon from "FinalAssignment/bell.jpg"
            ImageIcon icon = new ImageIcon(getClass().getResource("/FinalAssignment/bell.jpg"));
            Image scaledIcon = icon.getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH);
            setIcon(new ImageIcon(scaledIcon));
            setToolTipText("Notifications");
            updateUnreadCount();
            addActionListener(e -> {
                new VendorNotifications(vendorID).setVisible(true);
                dispose();
            });
        }

        // Reads notifications for this vendor from "Vendor/notifications.txt"
        private void updateUnreadCount() {
            int count = 0;
            File file = new File("Vendor/notifications.txt");
            if (file.exists()) {
                try (Scanner scanner = new Scanner(file)) {
                    while (scanner.hasNextLine()) {
                        String line = scanner.nextLine();
                        String[] parts = line.split(",", 2);
                        if (parts.length >= 1 && parts[0].trim().equals(vendorID)) {
                            count++;
                        }
                    }
                } catch (FileNotFoundException ex) {
                    count = 0;
                }
            }
            unreadCount = count;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            // Draw badge if there are unread notifications.
            if (unreadCount > 0) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(Color.RED);
                int badgeDiameter = 16;
                int x = getWidth() - badgeDiameter;
                int y = 0;
                g2.fillOval(x, y, badgeDiameter, badgeDiameter);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial", Font.BOLD, 12));
                String countStr = String.valueOf(unreadCount);
                FontMetrics fm = g2.getFontMetrics();
                int textWidth = fm.stringWidth(countStr);
                int textAscent = fm.getAscent();
                g2.drawString(countStr, x + (badgeDiameter - textWidth) / 2, y + (badgeDiameter + textAscent) / 2 - 2);
            }
        }
    }
}
