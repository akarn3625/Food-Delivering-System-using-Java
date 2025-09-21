package DeliveryRunner;

import FinalAssignment.HomeCustomer;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

public class CheckBalance extends JFrame {
    private String deliveryRunnerID;
    private final String DETAILS_FILE = "DeliveryRunner/deliveryrunner_details.txt";
    private JLabel balanceLabel;

    public CheckBalance(String deliveryRunnerID) {
        this.deliveryRunnerID = deliveryRunnerID;
        setTitle("Check Balance");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));

        // Top Panel: Back button and title.
        JPanel topPanel = new JPanel(new BorderLayout());
        JButton backButton = new JButton("\u2190"); // Back arrow
        backButton.setFont(new Font("Arial", Font.BOLD, 18));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            new DeliveryRunnerDashboard(deliveryRunnerID).setVisible(true);
            dispose();
        });
        topPanel.add(backButton, BorderLayout.WEST);
        JLabel titleLabel = new JLabel("Check Balance", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        topPanel.add(titleLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel: Balance display.
        balanceLabel = new JLabel("", SwingConstants.CENTER);
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 24));
        add(balanceLabel, BorderLayout.CENTER);

        // Bottom Panel: Refresh button.
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadBalance());
        bottomPanel.add(refreshButton);
        add(bottomPanel, BorderLayout.SOUTH);

        loadBalance();
        setVisible(true);
    }

    private void loadBalance() {
        double balance = 0;
        File file = new File(DETAILS_FILE);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "Delivery runner details file not found.");
            balanceLabel.setText("Balance: 0 credits");
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean found = false;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                // Assuming first field is username.
                if (parts.length >= 1 && parts[0].trim().equals(deliveryRunnerID)) {
                    // If record has a 6th field, that's the balance; otherwise, assume 0.
                    if (parts.length >= 6) {
                        try {
                            balance = Double.parseDouble(parts[5].trim());
                        } catch (NumberFormatException ex) {
                            balance = 0;
                        }
                    }
                    found = true;
                    break;
                }
            }
            if (!found) {
                balance = 0;
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading details file: " + ex.getMessage());
        }
        balanceLabel.setText("Your Balance: " + balance + " credits");
    }
}
