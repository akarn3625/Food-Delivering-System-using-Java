package Customer;

import FinalAssignment.BaseLogin;
import FinalAssignment.HomeCustomer;
import javax.swing.*;
import java.awt.*;
import java.io.*;

public class CustomerLogin extends BaseLogin {
    public CustomerLogin() {
        setTitle("Customer Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JButton backButton = new JButton("←");
        backButton.setBounds(10, 10, 50, 30);
        backButton.addActionListener(e -> {
            new HomeCustomer().setVisible(true);
            dispose();
        });
        add(backButton);

        JLabel titleLabel = new JLabel("Customer Login", SwingConstants.CENTER);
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

        loginButton.addActionListener(e -> {
            String username = userText.getText();
            String password = new String(passText.getPassword());

            if (authenticate(username, password)) {
                JOptionPane.showMessageDialog(this, "Login Successful!");
                // Pass the username as required by the CustomerDashboard constructor
                new CustomerDashboard(username).setVisible(true);
                dispose();
            } else {
                handleFailedAttempt(); // Inherited from BaseLogin
            }
        });
    }

    private boolean authenticate(String username, String password) {
        try (BufferedReader reader = new BufferedReader(new FileReader("Customer/customer_details.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 2 && parts[0].trim().equals(username) && parts[1].trim().equals(password)) {
                    return true;
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading customer file.");
        }
        return false;
    }
}
