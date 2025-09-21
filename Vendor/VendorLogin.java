package Vendor;

import FinalAssignment.BaseLogin;
import FinalAssignment.HomeCustomer;
import javax.swing.*;
import java.awt.*;
import java.io.*;

public class VendorLogin extends BaseLogin {
    public VendorLogin() {
        setTitle("Vendor Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // UI Components
        JButton backButton = new JButton("←");
        backButton.setBounds(10, 10, 50, 30);
        backButton.addActionListener(e -> {
            new HomeCustomer().setVisible(true);
            dispose();
        });
        add(backButton);

        JLabel titleLabel = new JLabel("Vendor Login", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setBounds(100, 20, 200, 30);
        add(titleLabel);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(50, 80, 80, 25);
        add(userLabel);

        JTextField userText = new JTextField();
        userText.setBounds(150, 80, 180, 25);
        add(userText);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(50, 120, 80, 25);
        add(passLabel);

        JPasswordField passText = new JPasswordField();
        passText.setBounds(150, 120, 180, 25);
        add(passText);

        JButton loginButton = new JButton("LOGIN");
        loginButton.setBounds(150, 170, 100, 30);
        loginButton.setBackground(new Color(102, 153, 255));
        loginButton.setForeground(Color.WHITE);
        add(loginButton);

        // Login Action
        loginButton.addActionListener(e -> {
            String username = userText.getText();
            String password = new String(passText.getPassword());

            if (authenticate(username, password)) {
                JOptionPane.showMessageDialog(this, "Login Successful!");
                new VendorDashboard(username).setVisible(true);
                dispose();
            } else {
                handleFailedAttempt(); // Now inherited from BaseLogin
            }
        });
    }

    private boolean authenticate(String username, String password) {
        try (BufferedReader reader = new BufferedReader(new FileReader("Vendor/vendor_details.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 2 && parts[0].trim().equals(username) && parts[1].trim().equals(password)) {
                    return true;
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading vendor file.");
        }
        return false;
    }
}
