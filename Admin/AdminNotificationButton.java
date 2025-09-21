package Admin;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class AdminNotificationButton extends JButton {
    private int unreadCount;

    public AdminNotificationButton() {
        setPreferredSize(new Dimension(40, 40));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        // Load bell icon image from "FinalAssignment/bell.jpg"
        ImageIcon icon = new ImageIcon(getClass().getResource("/FinalAssignment/bell.jpg"));
        Image scaledIcon = icon.getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH);
        setIcon(new ImageIcon(scaledIcon));
        setToolTipText("Notifications");
        updateUnreadCount();
        addActionListener(e -> {
            new AdminNotifications().setVisible(true);
        });
    }

    private void updateUnreadCount() {
        int count = 0;
        File file = new File("Admin/notifications.txt");
        if (file.exists()) {
            try (Scanner scanner = new Scanner(file)) {
                while (scanner.hasNextLine()) {
                    scanner.nextLine();
                    count++;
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
