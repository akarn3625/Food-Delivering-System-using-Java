package Admin;

// for adding user in the txt file

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.Scanner;

public class AddUserDialog extends JDialog {
    public AddUserDialog(String optionTitle, JFrame parent) {
        super(parent, "Add Details", true);
        setSize(350, 350);
        setLayout(new GridBagLayout());
        setLocationRelativeTo(parent);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Username Label and Field
        gbc.gridx = 0; gbc.gridy = 0;
        add(new JLabel("Username:"), gbc);
        JTextField usernameField = new JTextField(15);
        gbc.gridx = 1;
        add(usernameField, gbc);

        // Password Label and Field
        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("Password:"), gbc);
        JPasswordField passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        add(passwordField, gbc);

        // Age Label and Field
        gbc.gridx = 0; gbc.gridy = 2;
        add(new JLabel("Age:"), gbc);
        JTextField ageField = new JTextField(15);
        gbc.gridx = 1;
        add(ageField, gbc);

        // Phone Number Label and Field
        gbc.gridx = 0; gbc.gridy = 3;
        add(new JLabel("Phone num:"), gbc);
        JTextField phoneField = new JTextField(15);
        gbc.gridx = 1;
        add(phoneField, gbc);

        // ID Label and Field
        gbc.gridx = 0; gbc.gridy = 4;
        add(new JLabel("ID:"), gbc);
        JTextField idField = new JTextField(15);
        gbc.gridx = 1;
        add(idField, gbc);

        // Register Button
        JButton registerButton = new JButton("Register");
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(registerButton, gbc);

        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = usernameField.getText().trim();
                String password = new String(passwordField.getPassword()).trim();
                String ageText = ageField.getText().trim();
                String phone = phoneField.getText().trim();
                String id = idField.getText().trim();

                if (username.isEmpty() || password.isEmpty() || ageText.isEmpty() || phone.isEmpty() || id.isEmpty()) {
                    JOptionPane.showMessageDialog(AddUserDialog.this, "All fields must be filled!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (!ageText.matches("\\d+")) {
                    JOptionPane.showMessageDialog(AddUserDialog.this, "Age must be a valid number!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (!phone.matches("\\d+")) {
                    JOptionPane.showMessageDialog(AddUserDialog.this, "Phone number must contain only digits!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Determine file directory and name based on optionTitle
                String directory;
                String fileName;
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

                // Check uniqueness of ID by scanning the file
                File dir = new File(directory);
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                File file = new File(directory + File.separator + fileName);
                if (file.exists()) {
                    try (Scanner scanner = new Scanner(file)) {
                        while (scanner.hasNextLine()) {
                            String line = scanner.nextLine();
                            String[] parts = line.split(",");
                            if (parts.length == 5) {
                                String existingID = parts[4].trim();
                                if (existingID.equals(id)) {
                                    JOptionPane.showMessageDialog(AddUserDialog.this, "ID already exists! Please choose a unique ID.", "Error", JOptionPane.ERROR_MESSAGE);
                                    return;
                                }
                            }
                        }
                    } catch (FileNotFoundException ex) {
                        // This should not occur as we check file existence.
                        ex.printStackTrace();
                    }
                }

                // Append new record to the file
                String record = username + "," + password + "," + ageText + "," + phone + "," + id;
                try (PrintWriter writer = new PrintWriter(new FileWriter(file, true))) {
                    writer.println(record);
                    JOptionPane.showMessageDialog(AddUserDialog.this, "User Registered Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

                    // Reset fields after successful registration
                    usernameField.setText("");
                    passwordField.setText("");
                    ageField.setText("");
                    phoneField.setText("");
                    idField.setText("");
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(AddUserDialog.this, "Error saving details!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        setVisible(true);
    }
}
