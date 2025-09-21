package Vendor;

// one of the feature of VendorDashboard

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class ManageMenuItems extends JFrame {

    private String vendorID; // The logged-in vendor's ID
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField tfItemID, tfItemName, tfPrice, tfAvailability;
    private final String filePath = "Vendor/menu_items.txt"; // CSV file: vendorID,itemID,itemName,price,availability

    public ManageMenuItems(String vendorID) {
        this.vendorID = vendorID;
        setTitle("Manage Menu Items");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top panel with back button (returns to VendorDashboard) and title
        JPanel topPanel = new JPanel(new BorderLayout());
        JButton backButton = new JButton("\u2190"); // Back arrow icon
        backButton.setFont(new Font("Arial", Font.BOLD, 18));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            new VendorDashboard(vendorID).setVisible(true);
            dispose();
        });
        topPanel.add(backButton, BorderLayout.WEST);
        JLabel titleLabel = new JLabel("Manage Menu Items", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        topPanel.add(titleLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Center panel containing the table and the form panel
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));

        // Table for displaying existing menu items
        tableModel = new DefaultTableModel(new Object[]{"ItemID", "Item Name", "Price", "Availability"}, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        // Form panel for adding/updating menu items
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ItemID field
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Item ID:"), gbc);
        gbc.gridx = 1;
        tfItemID = new JTextField(15);
        formPanel.add(tfItemID, gbc);

        // Item Name field
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Item Name:"), gbc);
        gbc.gridx = 1;
        tfItemName = new JTextField(15);
        formPanel.add(tfItemName, gbc);

        // Price field
        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Price:"), gbc);
        gbc.gridx = 1;
        tfPrice = new JTextField(15);
        formPanel.add(tfPrice, gbc);

        // Availability field
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("Availability:"), gbc);
        gbc.gridx = 1;
        tfAvailability = new JTextField(15);
        formPanel.add(tfAvailability, gbc);

        // Buttons for Add, Update, Delete, and Refresh
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton refreshButton = new JButton("Refresh");
        buttonsPanel.add(addButton);
        buttonsPanel.add(updateButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(refreshButton);

        // Container for form and buttons
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(formPanel, BorderLayout.CENTER);
        bottomPanel.add(buttonsPanel, BorderLayout.SOUTH);

        centerPanel.add(bottomPanel, BorderLayout.SOUTH);
        add(centerPanel, BorderLayout.CENTER);

        // Load the vendor's menu items from file
        loadTableData();

        // When a table row is selected, populate the form fields
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int selectedRow = table.getSelectedRow();
                tfItemID.setText(tableModel.getValueAt(selectedRow, 0).toString());
                tfItemName.setText(tableModel.getValueAt(selectedRow, 1).toString());
                tfPrice.setText(tableModel.getValueAt(selectedRow, 2).toString());
                tfAvailability.setText(tableModel.getValueAt(selectedRow, 3).toString());
            }
        });

        // Button actions
        addButton.addActionListener(e -> addMenuItem());
        updateButton.addActionListener(e -> updateMenuItem());
        deleteButton.addActionListener(e -> deleteMenuItem());
        refreshButton.addActionListener(e -> loadTableData());

        setVisible(true);
    }

    // Loads the menu items from the file for the logged-in vendor
    private void loadTableData() {
        tableModel.setRowCount(0);
        File file = new File(filePath);
        if (!file.exists()) {
            // If file doesn't exist, nothing to load
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                // CSV format: vendorID,itemID,itemName,price,availability
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    String fileVendorID = parts[0].trim();
                    if (fileVendorID.equals(vendorID)) {
                        String itemID = parts[1].trim();
                        String itemName = parts[2].trim();
                        String price = parts[3].trim();
                        String availability = parts[4].trim();
                        tableModel.addRow(new Object[]{itemID, itemName, price, availability});
                    }
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading menu items file: " + ex.getMessage());
        }
    }

    // Adds a new menu item after checking for duplicate itemID for the same vendor
    private void addMenuItem() {
        String itemID = tfItemID.getText().trim();
        String itemName = tfItemName.getText().trim();
        String price = tfPrice.getText().trim();
        String availability = tfAvailability.getText().trim();

        if (itemID.isEmpty() || itemName.isEmpty() || price.isEmpty() || availability.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        // Check for duplicate itemID for this vendor
        File file = new File(filePath);
        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 5) {
                        String fileVendorID = parts[0].trim();
                        String fileItemID = parts[1].trim();
                        if (fileVendorID.equals(vendorID) && fileItemID.equals(itemID)) {
                            JOptionPane.showMessageDialog(this, "Item with this ID already exists for your account.");
                            return;
                        }
                    }
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error checking for duplicates: " + ex.getMessage());
                return;
            }
        }

        // Append new record: vendorID,itemID,itemName,price,availability
        try (FileWriter fw = new FileWriter(filePath, true);
             BufferedWriter bw = new BufferedWriter(fw)) {
            String newRecord = vendorID + "," + itemID + "," + itemName + "," + price + "," + availability;
            bw.write(newRecord);
            bw.newLine();
            JOptionPane.showMessageDialog(this, "Menu item added successfully.");
            clearForm();
            loadTableData();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error writing to file: " + ex.getMessage());
        }
    }

    // Updates an existing menu item
    private void updateMenuItem() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item to update.");
            return;
        }
        String selectedItemID = tableModel.getValueAt(selectedRow, 0).toString();
        String newItemID = tfItemID.getText().trim();
        String newItemName = tfItemName.getText().trim();
        String newPrice = tfPrice.getText().trim();
        String newAvailability = tfAvailability.getText().trim();

        if (newItemID.isEmpty() || newItemName.isEmpty() || newPrice.isEmpty() || newAvailability.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        File file = new File(filePath);
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    String fileVendorID = parts[0].trim();
                    String fileItemID = parts[1].trim();
                    if (fileVendorID.equals(vendorID) && fileItemID.equals(selectedItemID)) {
                        // Replace with updated record
                        line = vendorID + "," + newItemID + "," + newItemName + "," + newPrice + "," + newAvailability;
                    }
                }
                lines.add(line);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading file: " + ex.getMessage());
            return;
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
            JOptionPane.showMessageDialog(this, "Menu item updated successfully.");
            clearForm();
            loadTableData();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error writing file: " + ex.getMessage());
        }
    }

    // Deletes the selected menu item
    private void deleteMenuItem() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item to delete.");
            return;
        }
        String selectedItemID = tableModel.getValueAt(selectedRow, 0).toString();
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this menu item?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        File file = new File(filePath);
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    String fileVendorID = parts[0].trim();
                    String fileItemID = parts[1].trim();
                    if (fileVendorID.equals(vendorID) && fileItemID.equals(selectedItemID)) {
                        continue; // Skip this record (delete)
                    }
                }
                lines.add(line);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading file: " + ex.getMessage());
            return;
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
            JOptionPane.showMessageDialog(this, "Menu item deleted successfully.");
            clearForm();
            loadTableData();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error writing file: " + ex.getMessage());
        }
    }

    // Clears the input form fields
    private void clearForm() {
        tfItemID.setText("");
        tfItemName.setText("");
        tfPrice.setText("");
        tfAvailability.setText("");
    }
}
