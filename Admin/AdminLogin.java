package Admin;

import FinalAssignment.HomeCustomer;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class AdminLogin extends JFrame {
    private int attempts = 3;

    public AdminLogin() {
        setTitle("Admin Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // Back Button
        JButton backButton = new JButton("←");
        backButton.setBounds(10, 10, 50, 30);
        backButton.addActionListener(e -> {
            new HomeCustomer().setVisible(true);
            dispose();
        });
        add(backButton);

        JLabel titleLabel = new JLabel("Login", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setBounds(150, 20, 100, 30);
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

        // Action for Login Button
        loginButton.addActionListener(e -> {
            String username = userText.getText();
            String password = new String(passText.getPassword());

            if (username.equals("admin") && password.equals("admin")) {
                JOptionPane.showMessageDialog(this, "Login Successful!");
                new AdminDashboard().setVisible(true);
                dispose();
            } else {
                attempts--;
                if (attempts > 0) {
                    JOptionPane.showMessageDialog(this, "Incorrect credentials! " + attempts + " attempts left.");
                } else {
                    JOptionPane.showMessageDialog(this, "Too many failed attempts! Returning to Home.");
                    SwingUtilities.invokeLater(() -> {
                        new HomeCustomer().setVisible(true);
                        dispose();
                    });
                }
            }
        });
    }
}
