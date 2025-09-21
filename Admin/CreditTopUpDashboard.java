package Admin;

// one of the feature of AdminDashboard for credits

import FinalAssignment.HomeCustomer;
import javax.swing.*;
import java.awt.*;

public class CreditTopUpDashboard extends JFrame {
    private AdminDashboard adminDashboard; // Reference to return back to AdminDashboard

    public CreditTopUpDashboard(AdminDashboard adminDashboard) {
        this.adminDashboard = adminDashboard;
        setTitle("Credit Top-Up");
        setSize(400, 300); // A bit smaller to accommodate only two features
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Top Region: Title
        JLabel titleLabel = new JLabel("Credit Top-Up", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Times New Roman", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);

        // Center Region: Options Panel
        JPanel optionsPanel = new JPanel(new GridLayout(2, 1, 10, 10));

        // Button for "View TopUp Requests"
        JButton viewRequestsButton = new JButton("View TopUp Requests");
        viewRequestsButton.setPreferredSize(new Dimension(150, 40));
        viewRequestsButton.addActionListener(e -> {
            new ViewTopUpRequests();  // Open the ViewTopUpRequests frame
        });
        optionsPanel.add(viewRequestsButton);

        // Button for "TopUp Credit Manually"
        JButton topUpManuallyButton = new JButton("TopUp Credit Manually");
        topUpManuallyButton.setPreferredSize(new Dimension(150, 40));
        topUpManuallyButton.addActionListener(e -> {
            new TopUpCreditManually();  // Open the TopUpCreditManually frame
        });
        optionsPanel.add(topUpManuallyButton);

        add(optionsPanel, BorderLayout.CENTER);

        // Bottom Region: Back Button
        JPanel bottomPanel = new JPanel(new FlowLayout());
        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> {
            dispose();
            adminDashboard.showDashboard();
        });
        bottomPanel.add(backButton);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }
}
