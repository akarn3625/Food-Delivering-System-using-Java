package Customer;

import FinalAssignment.HomeCustomer;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ProvideReview extends JFrame {
    private String customerID;
    private final String ORDERS_FILE = "Vendor/orders.txt";   // CSV: vendorID,orderID,customerID,orderType,itemList,amount,status,timestamp
    private final String REVIEWS_FILE = "Vendor/reviews.txt";   // CSV: customerID,vendorID,itemList,rating,reviewText,timestamp
    private JTable ordersTable;
    private DefaultTableModel tableModel;

    // Review form components
    private JSlider ratingSlider;
    private JTextArea reviewTextArea;
    private JButton submitReviewButton;

    // Currently selected order details.
    private String selectedOrderID;
    private String selectedVendorID;
    private String selectedItemList;

    public ProvideReview(String customerID) {
        this.customerID = customerID;
        setTitle("Provide Review");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top Panel: Back arrow and title.
        JPanel topPanel = new JPanel(new BorderLayout());
        JButton backButton = new JButton("\u2190");  // Left arrow.
        backButton.setFont(new Font("Arial", Font.BOLD, 18));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            new CustomerDashboard(customerID).setVisible(true);
            dispose();
        });
        topPanel.add(backButton, BorderLayout.WEST);
        JLabel titleLabel = new JLabel("Provide Review", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        topPanel.add(titleLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel: Split Pane (Left: delivered orders; Right: review form).
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(450);
        add(splitPane, BorderLayout.CENTER);

        // Left Panel: Table of delivered orders.
        JPanel leftPanel = new JPanel(new BorderLayout());
        String[] columnNames = {"Order ID", "Vendor ID", "Order Type", "Item List", "Amount", "Timestamp"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        ordersTable = new JTable(tableModel);
        ordersTable.setRowHeight(30);
        JScrollPane tableScrollPane = new JScrollPane(ordersTable);
        leftPanel.add(tableScrollPane, BorderLayout.CENTER);
        splitPane.setLeftComponent(leftPanel);

        // Add a selection listener to load review form data.
        ordersTable.getSelectionModel().addListSelectionListener(new ListSelectionListener(){
            public void valueChanged(ListSelectionEvent e) {
                int selectedRow = ordersTable.getSelectedRow();
                if(selectedRow != -1) {
                    selectedOrderID = tableModel.getValueAt(selectedRow, 0).toString();
                    selectedVendorID = tableModel.getValueAt(selectedRow, 1).toString();
                    selectedItemList = tableModel.getValueAt(selectedRow, 3).toString();
                    loadExistingReview();
                }
            }
        });

        // Right Panel: Review Form.
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        splitPane.setRightComponent(rightPanel);

        // Rating Panel.
        JLabel ratingLabel = new JLabel("Rating (1-5):");
        ratingLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        rightPanel.add(ratingLabel);
        ratingSlider = new JSlider(1, 5, 3);
        ratingSlider.setMajorTickSpacing(1);
        ratingSlider.setPaintTicks(true);
        ratingSlider.setPaintLabels(true);
        ratingSlider.setMaximumSize(new Dimension(300, 50));  // Reduced height.
        rightPanel.add(ratingSlider);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Review Text Area.
        JLabel reviewLabel = new JLabel("Your Review:");
        reviewLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        rightPanel.add(reviewLabel);
        reviewTextArea = new JTextArea(8, 30);
        reviewTextArea.setLineWrap(true);
        reviewTextArea.setWrapStyleWord(true);
        JScrollPane reviewScrollPane = new JScrollPane(reviewTextArea);
        reviewScrollPane.setMaximumSize(new Dimension(300, 150));
        rightPanel.add(reviewScrollPane);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Submit Review Button.
        submitReviewButton = new JButton("Submit Review");
        submitReviewButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        submitReviewButton.addActionListener(e -> submitReview());
        rightPanel.add(submitReviewButton);

        // Bottom Panel: Refresh Orders.
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh Orders");
        refreshButton.addActionListener(e -> loadOrders());
        bottomPanel.add(refreshButton);
        add(bottomPanel, BorderLayout.SOUTH);

        loadOrders();
        setVisible(true);
    }

    // Loads delivered orders for this customer.
    private void loadOrders() {
        tableModel.setRowCount(0);
        File file = new File(ORDERS_FILE);
        if(!file.exists()){
            JOptionPane.showMessageDialog(this, "Orders file not found.");
            return;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while((line = br.readLine()) != null) {
                // CSV format: vendorID,orderID,customerID,orderType,itemList,amount,status,timestamp
                String[] parts = line.split(",");
                if(parts.length >= 8) {
                    String custID = parts[2].trim();
                    String status = parts[6].trim();
                    if(custID.equals(customerID) && status.equalsIgnoreCase("Delivered")) {
                        long ts;
                        try {
                            ts = Long.parseLong(parts[7].trim());
                        } catch(NumberFormatException e) {
                            ts = 0;
                        }
                        String formattedTs = (ts > 0) ? LocalDateTime.ofInstant(Instant.ofEpochMilli(ts), ZoneId.systemDefault()).format(formatter) : "";
                        tableModel.addRow(new Object[]{
                                parts[1].trim(),  // Order ID
                                parts[0].trim(),  // Vendor ID
                                parts[3].trim(),  // Order Type
                                parts[4].trim(),  // Item List
                                parts[5].trim(),  // Amount
                                status,
                                formattedTs
                        });
                    }
                }
            }
        } catch(IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading orders file: " + ex.getMessage());
        }
    }

    // Loads existing review from REVIEWS_FILE for the selected order (matching customerID, vendorID, itemList).
    private void loadExistingReview() {
        File file = new File(REVIEWS_FILE);
        if (!file.exists()) {
            ratingSlider.setValue(3);
            reviewTextArea.setText("");
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean reviewFound = false;
            while((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if(parts.length >= 6) {
                    String custID = parts[0].trim();
                    String vendID = parts[1].trim();
                    String items = parts[2].trim();
                    if(custID.equals(customerID) && vendID.equals(selectedVendorID) && items.equals(selectedItemList)) {
                        int rating = Integer.parseInt(parts[3].trim());
                        String reviewText = parts[4].trim();
                        ratingSlider.setValue(rating);
                        reviewTextArea.setText(reviewText);
                        reviewFound = true;
                        break;
                    }
                }
            }
            if(!reviewFound) {
                ratingSlider.setValue(3);
                reviewTextArea.setText("");
            }
        } catch(IOException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error loading review: " + ex.getMessage());
        }
    }

    // Submits the review: if a review exists for the selected order, update it; otherwise, append a new review.
    private void submitReview() {
        if(selectedVendorID == null || selectedItemList == null || selectedOrderID == null) {
            JOptionPane.showMessageDialog(this, "Please select an order to review.");
            return;
        }
        int rating = ratingSlider.getValue();
        String reviewText = reviewTextArea.getText().trim();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SS");
        String timestamp = LocalDateTime.now().format(formatter);

        File file = new File(REVIEWS_FILE);
        List<String> reviews = new ArrayList<>();
        boolean reviewExists = false;
        if(file.exists()){
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while((line = br.readLine()) != null) {
                    String[] parts = line.split(",");
                    if(parts.length >= 6) {
                        String custID = parts[0].trim();
                        String vendID = parts[1].trim();
                        String items = parts[2].trim();
                        if(custID.equals(customerID) && vendID.equals(selectedVendorID) && items.equals(selectedItemList)) {
                            // Update review.
                            reviews.add(customerID + "," + selectedVendorID + "," + selectedItemList + "," + rating + "," + reviewText + "," + timestamp);
                            reviewExists = true;
                        } else {
                            reviews.add(line);
                        }
                    } else {
                        reviews.add(line);
                    }
                }
            } catch(IOException ex) {
                JOptionPane.showMessageDialog(this, "Error reading reviews file: " + ex.getMessage());
                return;
            }
        }
        if(!reviewExists) {
            reviews.add(customerID + "," + selectedVendorID + "," + selectedItemList + "," + rating + "," + reviewText + "," + timestamp);
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            for(String rev : reviews) {
                writer.println(rev);
            }
        } catch(IOException ex) {
            JOptionPane.showMessageDialog(this, "Error writing reviews file: " + ex.getMessage());
            return;
        }
        JOptionPane.showMessageDialog(this, "Review submitted successfully.");
    }

    // Custom renderer for JButton cells.
    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            if(value instanceof JButton) {
                return (JButton)value;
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
            button.addActionListener(new ActionListener(){
                public void actionPerformed(ActionEvent e) {
                    fireEditingStopped();
                }
            });
        }
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            if(value instanceof JButton) {
                button = (JButton)value;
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
