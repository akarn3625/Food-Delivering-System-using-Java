package Customer;

import FinalAssignment.HomeCustomer;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableCellEditor;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ViewMenu extends JFrame {

    // File paths
    private final String menuFilePath = "Vendor/menu_items.txt"; // Format: vendorID,itemID,itemName,price,availability
    private final String ordersFilePath = "Vendor/orders.txt";     // Format: vendorID,orderID,customerID,orderType,itemList,amount,status,timestamp
    private final String customerDetailsPath = "Customer/customer_details.txt"; // CSV: username,..., credit (6th field)

    // UI Components for the left (menu) side:
    private JTable menuTable;
    private DefaultTableModel menuTableModel;

    // UI Components for the right (order configuration) side:
    private JSpinner quantitySpinner;
    private JComboBox<String> orderTypeCombo;
    private JLabel selectedItemLabel;

    // "Your Plate" components:
    private DefaultListModel<PlateItem> plateListModel;
    private JList<PlateItem> plateList;
    private JLabel totalLabel;

    private String customerID;

    // Inner class representing an item added to the plate.
    class PlateItem {
        String vendorID;
        String itemID;
        String itemName;
        int quantity;
        String orderType; // "Dine-in", "Takeaway", or "Delivery"
        double cost;      // Computed cost (including extra 100 if delivery)

        public PlateItem(String vendorID, String itemID, String itemName, int quantity, String orderType, double cost) {
            this.vendorID = vendorID;
            this.itemID = itemID;
            this.itemName = itemName;
            this.quantity = quantity;
            this.orderType = orderType;
            this.cost = cost;
        }

        @Override
        public String toString() {
            return itemName + " (x" + quantity + ") - " + orderType + " - " + cost + " credits";
        }
    }

    public ViewMenu(String customerID) {
        this.customerID = customerID;
        setTitle("View Menu & Place Order");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top panel with back button
        JPanel topPanel = new JPanel(new BorderLayout());
        JButton backButton = new JButton("\u2190");
        backButton.setFont(new Font("Arial", Font.BOLD, 18));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            new CustomerDashboard(customerID).setVisible(true);
            dispose();
        });
        topPanel.add(backButton, BorderLayout.WEST);
        JLabel titleLabel = new JLabel("View Menu & Place Order", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        topPanel.add(titleLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Split pane divides the screen into two panels.
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(500);
        add(splitPane, BorderLayout.CENTER);

        // Left panel: Menu Table
        menuTableModel = new DefaultTableModel(new Object[]{"Vendor", "Item ID", "Item Name", "Price"}, 0);
        menuTable = new JTable(menuTableModel);
        menuTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane menuScrollPane = new JScrollPane(menuTable);
        splitPane.setLeftComponent(menuScrollPane);
        loadMenuItems();

        // Right panel: Order configuration and plate
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        splitPane.setRightComponent(rightPanel);

        // Selected item label
        selectedItemLabel = new JLabel("Selected: None");
        selectedItemLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        rightPanel.add(selectedItemLabel);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Panel for quantity and order type controls.
        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel quantityLabel = new JLabel("Quantity:");
        quantityLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        controlsPanel.add(quantityLabel);
        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        quantitySpinner.setPreferredSize(new Dimension(60, 25)); // Smaller height
        controlsPanel.add(quantitySpinner);
        JLabel orderTypeLabel = new JLabel("Order Type:");
        orderTypeLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        controlsPanel.add(orderTypeLabel);
        String[] orderTypes = {"Dine-in", "Takeaway", "Delivery"};
        orderTypeCombo = new JComboBox<>(orderTypes);
        orderTypeCombo.setPreferredSize(new Dimension(140, 25)); // Smaller height
        controlsPanel.add(orderTypeCombo);
        rightPanel.add(controlsPanel);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Panel for the two buttons: "Add to Plate" and "Place Order"
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addToPlateButton = new JButton("Add to Plate");
        addToPlateButton.setPreferredSize(new Dimension(120, 30)); // Smaller button
        buttonsPanel.add(addToPlateButton);
        JButton placeOrderButton = new JButton("Place Order");
        placeOrderButton.setPreferredSize(new Dimension(120, 30));
        buttonsPanel.add(placeOrderButton);
        rightPanel.add(buttonsPanel);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // "Your Plate" area
        JLabel plateLabel = new JLabel("Your Plate:");
        plateLabel.setFont(new Font("Arial", Font.BOLD, 16));
        rightPanel.add(plateLabel);
        plateListModel = new DefaultListModel<>();
        plateList = new JList<>(plateListModel);
        plateList.setVisibleRowCount(5);
        JScrollPane plateScrollPane = new JScrollPane(plateList);
        plateScrollPane.setPreferredSize(new Dimension(400, 100));
        rightPanel.add(plateScrollPane);
        totalLabel = new JLabel("Total: 0 credits");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        rightPanel.add(totalLabel);

        // Table selection listener: update the selected item label
        menuTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                int sel = menuTable.getSelectedRow();
                if (sel != -1) {
                    String vendor = menuTableModel.getValueAt(sel, 0).toString();
                    String itemID = menuTableModel.getValueAt(sel, 1).toString();
                    String itemName = menuTableModel.getValueAt(sel, 2).toString();
                    String price = menuTableModel.getValueAt(sel, 3).toString();
                    selectedItemLabel.setText("Selected: " + itemName + " (ID: " + itemID + ", Price: " + price + ")");
                }
            }
        });

        // "Add to Plate" action: adds the current selection to the plate list.
        addToPlateButton.addActionListener(e -> addToPlate());

        // "Place Order" action: processes all items in the plate.
        placeOrderButton.addActionListener(e -> placeOrder());

        setVisible(true);
    }

    // Loads available menu items from Vendor/menu_items.txt (only items with availability "Yes").
    private void loadMenuItems() {
        menuTableModel.setRowCount(0);
        File file = new File(menuFilePath);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "Menu file not found.");
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Expected CSV: vendorID,itemID,itemName,price,availability
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    String vendor = parts[0].trim();
                    String itemID = parts[1].trim();
                    String itemName = parts[2].trim();
                    String price = parts[3].trim();
                    String availability = parts[4].trim();
                    if (availability.equalsIgnoreCase("Yes")) {
                        menuTableModel.addRow(new Object[]{vendor, itemID, itemName, price});
                    }
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading menu file: " + ex.getMessage());
        }
    }

    // Adds the currently selected item (with chosen quantity and order type) to the plate list.
    private void addToPlate() {
        int sel = menuTable.getSelectedRow();
        if (sel == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item from the menu.");
            return;
        }
        String vendor = menuTableModel.getValueAt(sel, 0).toString();
        String itemID = menuTableModel.getValueAt(sel, 1).toString();
        String itemName = menuTableModel.getValueAt(sel, 2).toString();
        String priceStr = menuTableModel.getValueAt(sel, 3).toString();
        double unitPrice;
        try {
            unitPrice = Double.parseDouble(priceStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid price format.");
            return;
        }
        int quantity = (Integer) quantitySpinner.getValue();
        String orderType = orderTypeCombo.getSelectedItem().toString();
        double cost = unitPrice * quantity;
        if (orderType.startsWith("Delivery")) { // "Delivery" type gets extra 100 credits.
            cost += 100;
        }
        PlateItem plateItem = new PlateItem(vendor, itemID, itemName, quantity, orderType, cost);
        plateListModel.addElement(plateItem);
        updateTotal();
    }

    // Updates the total cost label based on the items in the plate.
    private void updateTotal() {
        double total = 0;
        for (int i = 0; i < plateListModel.getSize(); i++) {
            total += plateListModel.get(i).cost;
        }
        totalLabel.setText("Total: " + total + " credits");
    }

    // Places the order for all items in the plate.
    private void placeOrder() {
        if (plateListModel.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your plate is empty.");
            return;
        }
        double totalCost = 0;
        for (int i = 0; i < plateListModel.getSize(); i++) {
            totalCost += plateListModel.get(i).cost;
        }
        double customerCredit = getCustomerCredit();
        if (customerCredit < totalCost) {
            JOptionPane.showMessageDialog(this, "Insufficient credits. You have " + customerCredit + " credits.");
            return;
        }
        if (!updateCustomerCredit(customerCredit - totalCost)) {
            JOptionPane.showMessageDialog(this, "Failed to update your credit balance.");
            return;
        }
        // Use formatted timestamp.
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SS");
        LocalDateTime now = LocalDateTime.now();
        String formattedTime = now.format(formatter);
        long baseTime = System.currentTimeMillis();
        for (int i = 0; i < plateListModel.getSize(); i++) {
            PlateItem item = plateListModel.get(i);
            String orderID = baseTime + "_" + i;
            String itemList = item.itemName + " x" + item.quantity;
            String status = "Pending";
            String record = item.vendorID + "," + orderID + "," + customerID + "," + item.orderType + "," + itemList + "," + item.cost + "," + status + "," + formattedTime;
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(ordersFilePath, true))) {
                bw.write(record);
                bw.newLine();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error writing order: " + ex.getMessage());
            }
        }
        JOptionPane.showMessageDialog(this, "Order placed successfully!");
        plateListModel.clear();
        updateTotal();
    }

    // Reads the customer's credit from Customer/customer_details.txt.
    private double getCustomerCredit() {
        File file = new File(customerDetailsPath);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "Customer details file not found.");
            return 0;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    String id = parts[0].trim();
                    if (id.equals(customerID)) {
                        return Double.parseDouble(parts[5].trim());
                    }
                }
            }
        } catch (IOException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error reading customer credit: " + ex.getMessage());
        }
        return 0;
    }

    // Updates the customer's credit in Customer/customer_details.txt.
    private boolean updateCustomerCredit(double newCredit) {
        File file = new File(customerDetailsPath);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "Customer details file not found.");
            return false;
        }
        List<String> lines = new ArrayList<>();
        boolean updated = false;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    String id = parts[0].trim();
                    if (id.equals(customerID)) {
                        parts[5] = String.valueOf(newCredit);
                        updated = true;
                    }
                    String newLine = String.join(",", parts);
                    lines.add(newLine);
                } else {
                    lines.add(line);
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading customer details: " + ex.getMessage());
            return false;
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error updating customer details: " + ex.getMessage());
            return false;
        }
        return updated;
    }

    // Custom renderer for JButton cells.
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            if (value instanceof JButton) {
                return (JButton) value;
            } else {
                setText((value == null) ? "" : value.toString());
                return this;
            }
        }
    }

    // Custom editor to handle button clicks.
    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private boolean isPushed;
        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    fireEditingStopped();
                }
            });
        }
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            if (value instanceof JButton) {
                button = (JButton) value;
            } else {
                button.setText((value == null) ? "" : value.toString());
            }
            isPushed = true;
            return button;
        }
        @Override
        public Object getCellEditorValue() {
            isPushed = false;
            return button.getText();
        }
    }
}
