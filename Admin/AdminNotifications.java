package Admin;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.Scanner;

public class AdminNotifications extends JFrame {
    private final String NOTIF_FILE = "Admin/notifications.txt";
    private DefaultListModel<String> listModel;
    private JList<String> notifList;

    public AdminNotifications() {
        setTitle("Admin Notifications");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));

        // Top Panel: Back arrow and title.
        JPanel topPanel = new JPanel(new BorderLayout());
        JButton backButton = new JButton("\u2190"); // Back arrow.
        backButton.setFont(new Font("Arial", Font.BOLD, 18));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            new AdminDashboard().setVisible(true);
            dispose();
        });
        topPanel.add(backButton, BorderLayout.WEST);
        JLabel titleLabel = new JLabel("Notifications", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        topPanel.add(titleLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel: List to display notifications.
        listModel = new DefaultListModel<>();
        notifList = new JList<>(listModel);
        notifList.setFont(new Font("Arial", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(notifList);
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

    // Loads notifications from NOTIF_FILE.
    private void loadNotifications() {
        listModel.clear();
        File file = new File(NOTIF_FILE);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "No notifications available.");
            return;
        }
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                listModel.addElement(line);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading notifications: " + ex.getMessage());
        }
    }

    // Clears all notifications from the file.
    private void clearNotifications() {
        File file = new File(NOTIF_FILE);
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.print("");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error clearing notifications: " + ex.getMessage());
            return;
        }
        loadNotifications();
        JOptionPane.showMessageDialog(this, "Notifications cleared.");
    }
}
