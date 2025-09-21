package Admin;

// another feature present in the admindashboard for user type manipulation.

import javax.swing.*;
import java.awt.*;

public class ManageUser extends JFrame {
    private AdminDashboard adminDashboard; // Reference to return back to AdminDashboard

    public ManageUser(AdminDashboard adminDashboard) {
        this.adminDashboard = adminDashboard;
        setTitle("Manage Users");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ===== Top Region: Title =====
        JLabel titleLabel = new JLabel("Manage Users", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Times New Roman", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);

        // ===== Center Region: Options Panel =====
        JPanel optionsPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        optionsPanel.add(createOptionPanel("Manage Customers"));
        optionsPanel.add(createOptionPanel("Manage Vendors"));
        optionsPanel.add(createOptionPanel("Manage Delivery Runners"));
        add(optionsPanel, BorderLayout.CENTER);

        // ===== Bottom Region: Back Button =====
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

    private JPanel createOptionPanel(String optionTitle) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JLabel label = new JLabel(optionTitle);
        label.setFont(new Font("Arial", Font.PLAIN, 16));

        String[] actions = {"Add", "Edit", "Delete"};
        JComboBox<String> dropdown = new JComboBox<>(actions);

        JButton selectButton = new JButton("Select");
        selectButton.addActionListener(e -> {
            String action = (String) dropdown.getSelectedItem();
            if ("Add".equalsIgnoreCase(action)) {
                // Open the AddUserDialog when "Add" is selected
                new AddUserDialog(optionTitle, ManageUser.this);
            } else if ("Edit".equalsIgnoreCase(action)) {
                // Open the EditUserDialog when "Edit" is selected
                new EditUserDialog(optionTitle, ManageUser.this);
            } else if ("Delete".equalsIgnoreCase(action)) {
                // Open the DeleteUserDialog when "Delete" is selected
                new DeleteUserDialog(optionTitle, ManageUser.this);
            } else {
                JOptionPane.showMessageDialog(panel, "Selected action: " + action + " for " + optionTitle);
            }
        });

        panel.add(label);
        panel.add(dropdown);
        panel.add(selectButton);

        return panel;
    }
}
