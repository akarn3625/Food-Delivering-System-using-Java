package Vendor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

public class ReadCustomerReviews extends JFrame {
    private String vendorID;
    private final String REVIEWS_FILE = "Vendor/reviews.txt"; // Format: customerID,vendorID,itemList,rating,reviewText,timestamp
    private JTable reviewsTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> customerFilterCombo; // Optional: filter by customer ID

    public ReadCustomerReviews(String vendorID) {
        this.vendorID = vendorID;
        setTitle("Read Customer Reviews");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));

        // Top Panel: Back arrow button and title.
        JPanel topPanel = new JPanel(new BorderLayout());
        JButton backButton = new JButton("\u2190"); // Unicode left arrow.
        backButton.setFont(new Font("Arial", Font.BOLD, 18));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            new VendorDashboard(vendorID).setVisible(true);
            dispose();
        });
        topPanel.add(backButton, BorderLayout.WEST);

        JLabel titleLabel = new JLabel("Customer Reviews", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        topPanel.add(titleLabel, BorderLayout.CENTER);

        // Optionally, add a filter drop-down to filter reviews by customer ID.
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filterPanel.add(new JLabel("Filter by Customer:"));
        customerFilterCombo = new JComboBox<>();
        customerFilterCombo.setPreferredSize(new Dimension(150, 25));
        populateCustomerFilter();
        customerFilterCombo.addActionListener(e -> loadReviews());
        filterPanel.add(customerFilterCombo);
        topPanel.add(filterPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Center Panel: Reviews Table.
        String[] columnNames = {"Customer ID", "Item List", "Rating", "Review", "Timestamp"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        reviewsTable = new JTable(tableModel);
        reviewsTable.setRowHeight(30);
        // Set a custom renderer for the Review column (index 3) to wrap text.
        reviewsTable.getColumnModel().getColumn(3).setCellRenderer(new MultiLineCellRenderer());
        JScrollPane scrollPane = new JScrollPane(reviewsTable);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Panel: Refresh button.
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadReviews());
        bottomPanel.add(refreshButton);
        add(bottomPanel, BorderLayout.SOUTH);

        loadReviews();
        setVisible(true);
    }

    // Populate the customer filter combo box based on reviews for this vendor.
    // This is optional; if you prefer, you can remove the filter and show all reviews.
    private void populateCustomerFilter() {
        customerFilterCombo.removeAllItems();
        customerFilterCombo.addItem("All");
        File file = new File(REVIEWS_FILE);
        if(file.exists()){
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while((line = br.readLine()) != null){
                    // Use split limit 6 to avoid splitting review text with commas.
                    String[] parts = line.split(",", 6);
                    if(parts.length >= 6){
                        String reviewVendorID = parts[1].trim();
                        if(reviewVendorID.equals(vendorID)){
                            String custID = parts[0].trim();
                            if(((DefaultComboBoxModel<String>) customerFilterCombo.getModel()).getIndexOf(custID) == -1) {
                                customerFilterCombo.addItem(custID);
                            }
                        }
                    }
                }
            } catch(IOException ex) {
                JOptionPane.showMessageDialog(this, "Error reading reviews for filter: " + ex.getMessage());
            }
        }
    }

    // Loads reviews from REVIEWS_FILE for this vendor and (optionally) filtered by customer.
    private void loadReviews() {
        tableModel.setRowCount(0);
        File file = new File(REVIEWS_FILE);
        if(!file.exists()){
            JOptionPane.showMessageDialog(this, "No reviews available.");
            return;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SS");
        String selectedCustomer = customerFilterCombo.getSelectedItem().toString();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Use split limit of 6 to keep review text intact.
                String[] parts = line.split(",", 6);
                if(parts.length >= 6) {
                    String custID = parts[0].trim();
                    String reviewVendorID = parts[1].trim();
                    if(!reviewVendorID.equals(vendorID))
                        continue;
                    if(!selectedCustomer.equals("All") && !custID.equals(selectedCustomer))
                        continue;
                    String itemList = parts[2].trim();
                    String rating = parts[3].trim();
                    String reviewText = parts[4].trim();
                    String timestampRaw = parts[5].trim();
                    String formattedTs;
                    try {
                        long ts = Long.parseLong(timestampRaw);
                        formattedTs = LocalDateTime.ofInstant(Instant.ofEpochMilli(ts), ZoneId.systemDefault()).format(formatter);
                    } catch(NumberFormatException ex) {
                        formattedTs = timestampRaw;
                    }
                    tableModel.addRow(new Object[]{custID, itemList, rating, reviewText, formattedTs});
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading reviews: " + ex.getMessage());
        }
    }

    // Custom cell renderer for multi-line text in the Review column.
    class MultiLineCellRenderer extends JTextArea implements TableCellRenderer {
        public MultiLineCellRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
        }
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            setText(value == null ? "" : value.toString());
            setSize(table.getColumnModel().getColumn(column).getWidth(), Short.MAX_VALUE);
            int preferredHeight = getPreferredSize().height;
            if (table.getRowHeight(row) != preferredHeight) {
                table.setRowHeight(row, preferredHeight);
            }
            if (isSelected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            } else {
                setBackground(table.getBackground());
                setForeground(table.getForeground());
            }
            return this;
        }
    }
}
