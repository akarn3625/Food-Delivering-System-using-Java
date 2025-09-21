package Admin;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class EditUserDialog extends JDialog {
    private CardLayout cardLayout = new CardLayout();
    private JPanel cards = new JPanel(cardLayout);

    // Components for the ID lookup panel
    private JTextField lookupIdField = new JTextField(15);

    // Components for the editing panel
    private JTextField usernameField = new JTextField(15);
    private JPasswordField passwordField = new JPasswordField(15);
    private JTextField ageField = new JTextField(15);
    private JTextField phoneField = new JTextField(15);
    private JTextField idField = new JTextField(15); // disabled after loading

    private String optionTitle;
    private JFrame parent;
    private String directory;
    private String fileName;

    // Abstraction
    private AbstractUserDataHandler handler;

    public EditUserDialog(String optionTitle, JFrame parent) {
        super(parent, "Edit User Details", true);
        this.optionTitle = optionTitle;
        this.parent = parent;
        setSize(400, 350);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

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
        String filePath = directory + File.separator + fileName;
        // Instantiate the proper handler based on user type
        if (optionTitle.equalsIgnoreCase("Manage Customers")) {
            handler = new CustomerDataHandler(filePath);
        } else {
            handler = new GenericUserDataHandler(filePath);
        }

        // Build the two cards
        buildLookupPanel();
        buildEditPanel();

        add(cards, BorderLayout.CENTER);
        setVisible(true);
    }

    private void buildLookupPanel() {
        JPanel lookupPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        lookupPanel.add(new JLabel("Enter ID:"), gbc);
        gbc.gridx = 1;
        lookupPanel.add(lookupIdField, gbc);

        // Panel for buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton loadButton = new JButton("Load");
        JButton backButton = new JButton("Back");
        buttonPanel.add(loadButton);
        buttonPanel.add(backButton);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        lookupPanel.add(buttonPanel, gbc);

        loadButton.addActionListener(e -> {
            String searchId = lookupIdField.getText().trim();
            if (searchId.isEmpty()) {
                JOptionPane.showMessageDialog(EditUserDialog.this, "Please enter an ID.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // Use abstraction to load the record
            String recordLine = handler.loadRecord(searchId);
            if (recordLine == null) {
                JOptionPane.showMessageDialog(EditUserDialog.this, "No user with such ID exists.", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                // Populate fields using setter methods
                String[] parts = recordLine.split(",");
                setUsername(parts[0].trim());
                setPassword(parts[1].trim());
                setAge(parts[2].trim());
                setPhone(parts[3].trim());
                setId(parts[4].trim());
                cardLayout.show(cards, "edit");
            }
        });

        backButton.addActionListener(e -> {
            dispose();
        });

        cards.add(lookupPanel, "lookup");
    }

    private void buildEditPanel() {
        JPanel editPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Username
        gbc.gridx = 0; gbc.gridy = 0;
        editPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        editPanel.add(usernameField, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 1;
        editPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        editPanel.add(passwordField, gbc);

        // Age
        gbc.gridx = 0; gbc.gridy = 2;
        editPanel.add(new JLabel("Age:"), gbc);
        gbc.gridx = 1;
        editPanel.add(ageField, gbc);

        // Phone Number
        gbc.gridx = 0; gbc.gridy = 3;
        editPanel.add(new JLabel("Phone num:"), gbc);
        gbc.gridx = 1;
        editPanel.add(phoneField, gbc);

        // ID (non-editable)
        gbc.gridx = 0; gbc.gridy = 4;
        editPanel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1;
        editPanel.add(idField, gbc);

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton saveButton = new JButton("Save Changes");
        JButton backButton = new JButton("Back");
        buttonPanel.add(saveButton);
        buttonPanel.add(backButton);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        editPanel.add(buttonPanel, gbc);

        saveButton.addActionListener(e -> {
            // Validate fields using getter methods
            String username = getUsername();
            String password = getPassword();
            String ageText = getAge();
            String phone = getPhone();
            String id = getId(); // Not editable

            if (username.isEmpty() || password.isEmpty() || ageText.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(EditUserDialog.this, "All fields must be filled!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!ageText.matches("\\d+")) {
                JOptionPane.showMessageDialog(EditUserDialog.this, "Age must be a valid number!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!phone.matches("\\d+")) {
                JOptionPane.showMessageDialog(EditUserDialog.this, "Phone number must contain only digits!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // Use abstraction to update the record
            boolean updated = handler.updateRecord(username, password, ageText, phone, id);
            if (!updated) {
                JOptionPane.showMessageDialog(EditUserDialog.this, "No user with such ID exists.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(EditUserDialog.this, "User details updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        });

        backButton.addActionListener(e -> {
            cardLayout.show(cards, "lookup");
        });

        cards.add(editPanel, "edit");
    }

    // Getter methods for encapsulated fields
    public String getUsername() {
        return usernameField.getText().trim();
    }
    public String getPassword() {
        return new String(passwordField.getPassword()).trim();
    }
    public String getAge() {
        return ageField.getText().trim();
    }
    public String getPhone() {
        return phoneField.getText().trim();
    }
    public String getId() {
        return idField.getText().trim();
    }

    // Setter methods for encapsulated fields
    public void setUsername(String username) {
        usernameField.setText(username);
    }
    public void setPassword(String password) {
        passwordField.setText(password);
    }
    public void setAge(String age) {
        ageField.setText(age);
    }
    public void setPhone(String phone) {
        phoneField.setText(phone);
    }
    public void setId(String id) {
        idField.setText(id);
        idField.setEditable(false);
    }

    // --- Abstraction and Polymorphism using Abstract Class ---

    // Abstract class defining file operations for user records
    private abstract class AbstractUserDataHandler {
        protected String filePath;
        public AbstractUserDataHandler(String filePath) {
            this.filePath = filePath;
        }
        public abstract String loadRecord(String id);
        public abstract boolean updateRecord(String username, String password, String age, String phone, String id);
    }

    // Concrete subclass for customer records (which may have a credit field)
    private class CustomerDataHandler extends AbstractUserDataHandler {
        public CustomerDataHandler(String filePath) {
            super(filePath);
        }
        @Override
        public String loadRecord(String id) {
            File file = new File(filePath);
            if (!file.exists()) return null;
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 5 && parts[4].trim().equals(id)) {
                        return line;
                    }
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
            return null;
        }
        @Override
        public boolean updateRecord(String username, String password, String age, String phone, String id) {
            File file = new File(filePath);
            if (!file.exists()) return false;
            List<String> records = new ArrayList<>();
            boolean updated = false;
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 5 && parts[4].trim().equals(id)) {
                        String newRecord;
                        // Preserve credit field if present (6th attribute)
                        if (parts.length == 6) {
                            newRecord = username + "," + password + "," + age + "," + phone + "," + id + "," + parts[5].trim();
                        } else {
                            newRecord = username + "," + password + "," + age + "," + phone + "," + id;
                        }
                        records.add(newRecord);
                        updated = true;
                    } else {
                        records.add(line);
                    }
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
            if (!updated) return false;
            try (PrintWriter writer = new PrintWriter(new FileWriter(file, false))) {
                for (String rec : records) {
                    writer.println(rec);
                }
            } catch (IOException ex) {
                ex.printStackTrace();
                return false;
            }
            return true;
        }
    }

    // Concrete subclass for non-customer records (exactly 5 fields)
    private class GenericUserDataHandler extends AbstractUserDataHandler {
        public GenericUserDataHandler(String filePath) {
            super(filePath);
        }
        @Override
        public String loadRecord(String id) {
            File file = new File(filePath);
            if (!file.exists()) return null;
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 5 && parts[4].trim().equals(id)) {
                        return line;
                    }
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
            return null;
        }
        @Override
        public boolean updateRecord(String username, String password, String age, String phone, String id) {
            File file = new File(filePath);
            if (!file.exists()) return false;
            List<String> records = new ArrayList<>();
            boolean updated = false;
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 5 && parts[4].trim().equals(id)) {
                        String newRecord = username + "," + password + "," + age + "," + phone + "," + id;
                        records.add(newRecord);
                        updated = true;
                    } else {
                        records.add(line);
                    }
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
            if (!updated) return false;
            try (PrintWriter writer = new PrintWriter(new FileWriter(file, false))) {
                for (String rec : records) {
                    writer.println(rec);
                }
            } catch (IOException ex) {
                ex.printStackTrace();
                return false;
            }
            return true;
        }
    }
}
