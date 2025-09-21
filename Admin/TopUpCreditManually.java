package Admin;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TopUpCreditManually extends JFrame {
    private final String CUSTOMERS_FILE = "Customer/customer_details.txt";
    private final String NOTIFICATIONS_FILE = "Customer/notifications.txt";

    private JTextField usernameField, idField;

    public TopUpCreditManually() {
        setTitle("TopUp Credit Manually");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 2, 10, 10));

        add(new JLabel("Username:"));
        usernameField = new JTextField();
        add(usernameField);

        add(new JLabel("ID:"));
        idField = new JTextField();
        add(idField);

        JButton topUpButton = new JButton("TopUp Credits");
        topUpButton.addActionListener(e -> processTopUp());
        add(topUpButton);

        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> dispose());
        add(backButton);

        setVisible(true);
    }

    private void processTopUp() {
        String username = usernameField.getText().trim();
        String id = idField.getText().trim();

        if (username.isEmpty() || id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in both fields!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<String> updatedCustomers = new ArrayList<>();
        boolean userFound = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(CUSTOMERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 5 && data[0].equals(username) && data[4].equals(id)) {
                    userFound = true;
                    String amountStr = JOptionPane.showInputDialog(this, "Enter top-up amount:");
                    if (amountStr != null && amountStr.matches("\\d+")) {
                        int topUpAmount = Integer.parseInt(amountStr);
                        double currentBalance = (data.length == 6) ? Double.parseDouble(data[5].trim()) : 0;
                        int newBalance = (int)(currentBalance + topUpAmount);
                        updatedCustomers.add(String.join(",", data[0].trim(), data[1].trim(), data[2].trim(), data[3].trim(), data[4].trim(), String.valueOf(newBalance)));
                        sendNotification(username, topUpAmount);
                        JOptionPane.showMessageDialog(this, "Top-up successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "Invalid amount entered!", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } else {
                    updatedCustomers.add(line);
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading customer data!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!userFound) {
            JOptionPane.showMessageDialog(this, "Customer not found!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(CUSTOMERS_FILE))) {
            for (String customer : updatedCustomers) {
                writer.println(customer);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error updating customer balance!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sendNotification(String username, int amount) {
        // Format timestamp in ISO style with nanosecond precision
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSS");
        String timestamp = LocalDateTime.now().format(formatter);
        try (PrintWriter writer = new PrintWriter(new FileWriter(NOTIFICATIONS_FILE, true))) {
            writer.println(username + ",Your balance has been topped up by " + amount + " credits," + timestamp);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error sending notification!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
