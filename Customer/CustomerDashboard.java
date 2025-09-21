package Customer;

import FinalAssignment.HomeCustomer;
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.Scanner;

public class CustomerDashboard extends JFrame {
    public CustomerDashboard(String username) {
        setTitle("Customer Dashboard");
        setSize(600, 600); // Adjusted height for vertical button layout
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Create a top panel with back button, welcome label, and notification bell.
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

        // Welcome label in center.
        JLabel welcomeLabel = new JLabel("Welcome, " + username + "!", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        topPanel.add(welcomeLabel, BorderLayout.CENTER);

        // Notification bell on the right.
        NotificationButton notifButton = new NotificationButton(username);
        JPanel notifPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        notifPanel.setOpaque(false);
        notifPanel.add(notifButton);
        topPanel.add(notifPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Panel for feature buttons with vertical layout.
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));

        // Array of customer feature button names.
        String[] buttonNames = {
                "View Menu",
                "Check Order Status",
                "Cancel Active Order",
                "Check Order History / Reorder",
                "Check/Request Credits",
                "Read Reviews",
                "Provide Review",
                "Notifications"
        };

        // Create and add each button with vertical spacing.
        for (String name : buttonNames) {
            // For the "Notifications" option, we already added the bell icon above,
            // so we skip adding a plain button.
            if(name.equals("Notifications"))
                continue;
            JButton button = createButton(name, username);
            button.setAlignmentX(Component.CENTER_ALIGNMENT); // Center horizontally.
            button.setMaximumSize(new Dimension(400, 40)); // Fixed maximum size.
            buttonPanel.add(button);
            buttonPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Vertical spacing.
        }

        add(buttonPanel, BorderLayout.CENTER);
        setVisible(true);
    }

    private JButton createButton(String text, String username) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        if(text.equals("View Menu")) {
            button.addActionListener(e -> {
                new ViewMenu(username).setVisible(true);
                dispose();
            });
        } else if (text.equals("Check/Request Credits")) {
            button.addActionListener(e -> {
                new CheckRequestCredits(username).setVisible(true);
                dispose();
            });
        } else if (text.equals("Check Order Status")) {
            button.addActionListener(e -> {
                new CheckOrderStatus(username).setVisible(true);
                dispose();
            });
        } else if (text.equals("Check Order History / Reorder")) {
            button.addActionListener(e -> {
                new CheckOrderHistory(username).setVisible(true);
                dispose();
            });
        } else if (text.equals("Cancel Active Order")) {
            button.addActionListener(e -> {
                new CancelActiveOrder(username).setVisible(true);
                dispose();
            });
        } else if (text.equals("Provide Review")) {
            button.addActionListener(e -> {
                new ProvideReview(username).setVisible(true);
                dispose();
            });
        } else if (text.equals("Read Reviews")) {
            button.addActionListener(e -> {
                new ReadReviews(username).setVisible(true);
                dispose();
            });
        } else {
            button.addActionListener(e ->
                    JOptionPane.showMessageDialog(this, text + " feature coming soon!")
            );
        }
        return button;
    }

    // Custom notification button that shows a bell icon with a badge for unread notifications.
    class NotificationButton extends JButton {
        private String username;
        private int unreadCount;

        public NotificationButton(String username) {
            this.username = username;
            setPreferredSize(new Dimension(40, 40));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            // Try to load an icon from a library or resource; fallback to Unicode bell.
            // If you have a bell image, use:
            // ImageIcon bellIcon = new ImageIcon(getClass().getResource("/Customer/bell.png"));
            // For demonstration, we'll use the Unicode bell.
            setText("\uD83D\uDD14"); // Unicode bell icon.
            setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
            updateUnreadCount();
            addActionListener(e -> {
                new CustomerNotifications(username).setVisible(true);
                dispose();
            });
        }

        // Reads the unread notifications for this customer from "Customer/notifications.txt".
        private void updateUnreadCount() {
            int count = 0;
            File file = new File("Customer/notifications.txt");
            if(file.exists()){
                try (Scanner scanner = new Scanner(file)) {
                    while(scanner.hasNextLine()){
                        String line = scanner.nextLine();
                        String[] parts = line.split(",", 3);
                        if(parts.length >= 3 && parts[0].trim().equals(username)){
                            count++;
                        }
                    }
                } catch(IOException ex) {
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
