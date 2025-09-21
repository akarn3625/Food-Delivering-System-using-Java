package Admin;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DeleteUserDialog extends JDialog {
    private String optionTitle;
    private JFrame parent;
    private String directory;
    private String fileName;

    public DeleteUserDialog(String optionTitle, JFrame parent) {
        super(parent, "Delete User", true);
        this.optionTitle = optionTitle;
        this.parent = parent;
        setSize(350, 250);
        setLocationRelativeTo(parent);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Determine file directory and name based on optionTitle
        if (optionTitle.equalsIgnoreCase("Manage Customers")) {
            directory = "Customer";
            fileName = "customer_details.txt";
        } else if (optionTitle.equalsIgnoreCase("Manage Vendors")) {
            directory = "Vendor";
            fileName = "vendor_details.txt";
        } else if (optionTitle.equalsIgnoreCase("Manage Delivery Runners")) {
            directory = "DeliveryRunner";
            fileName = "deliveryrunner_details.txt";
        } else {
            directory = "OtherUsers";
            fileName = "user_details.txt";
        }

        // ID Label and Field
        gbc.gridx = 0; gbc.gridy = 0;
        add(new JLabel("ID:"), gbc);
        JTextField idField = new JTextField(15);
        gbc.gridx = 1;
        add(idField, gbc);

        // Password Label and Field
        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("Password:"), gbc);
        JPasswordField passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        add(passwordField, gbc);

        // Delete Button
        JButton deleteButton = new JButton("Delete");
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        add(deleteButton, gbc);

        // Back Button
        JPanel bottomPanel = new JPanel(new FlowLayout());
        JButton backButton = new JButton("Back");
        bottomPanel.add(backButton);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        add(bottomPanel, gbc);

        deleteButton.addActionListener(e -> {
            String id = idField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            if (id.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(DeleteUserDialog.this, "Both ID and password are required.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            File file = new File(directory + File.separator + fileName);
            if (!file.exists()) {
                JOptionPane.showMessageDialog(DeleteUserDialog.this, "User file does not exist.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            List<String> records = new ArrayList<>();
            boolean found = false;
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    // Use parts.length >= 5 so that the fifth attribute is the ID, regardless of extra attributes
                    if (parts.length >= 5 && parts[4].trim().equals(id) && parts[1].trim().equals(password)) {
                        found = true;
                    } else {
                        records.add(line);
                    }
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
            if (!found) {
                JOptionPane.showMessageDialog(DeleteUserDialog.this, "No user with such ID and password exists.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // Confirmation pop-up
            int choice = JOptionPane.showOptionDialog(DeleteUserDialog.this,
                    "This action cannot be undone.\nAre you sure you want to delete this user?",
                    "Confirm Deletion",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE,
                    null,
                    new String[]{"Confirm", "Cancel"},
                    "Cancel");
            if (choice == JOptionPane.YES_OPTION) {
                try (PrintWriter writer = new PrintWriter(new FileWriter(file, false))) {
                    for (String rec : records) {
                        writer.println(rec);
                    }
                    JOptionPane.showMessageDialog(DeleteUserDialog.this, "User deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(DeleteUserDialog.this, "Error deleting user!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        backButton.addActionListener(e -> {
            dispose();
        });

        setVisible(true);
    }
}
