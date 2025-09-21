package Customer;

import FinalAssignment.HomeCustomer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

public class ReadReviews extends JFrame {
    private final String REVIEWS_FILE = "Vendor/reviews.txt";  // Format: customerID,vendorID,itemList,rating,reviewText,timestamp
    private final String VENDORS_FILE = "Vendor/vendor_details.txt"; // First attribute is vendor username.
    private JTable reviewsTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> vendorFilterCombo;

    public ReadReviews(String customerID) {
        setTitle("Read Reviews");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));

        // Top Panel: Back arrow, title, and filter drop-down.
        JPanel topPanel = new JPanel(new BorderLayout());
        JButton backButton = new JButton("\u2190"); // Left arrow.
        backButton.setFont(new Font("Arial", Font.BOLD, 18));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            new CustomerDashboard(customerID).setVisible(true);
            dispose();
        });
        topPanel.add(backButton, BorderLayout.WEST);

        JLabel titleLabel = new JLabel("Read Reviews", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        topPanel.add(titleLabel, BorderLayout.CENTER);

        // Filter Panel on the right side of top panel.
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filterPanel.add(new JLabel("Filter by Vendor:"));
        vendorFilterCombo = new JComboBox<>();
        vendorFilterCombo.setPreferredSize(new Dimension(150, 25));
        populateVendorFilter();
        vendorFilterCombo.addActionListener(e -> loadReviews());
        filterPanel.add(vendorFilterCombo);
        topPanel.add(filterPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Center Panel: Reviews table.
        String[] columnNames = {"Vendor ID", "Item List", "Rating", "Review", "Timestamp"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // All cells non-editable.
            }
        };
        reviewsTable = new JTable(tableModel);
        reviewsTable.setRowHeight(30);
        // Use our new MultiLineCellRenderer for the Review column (index 3).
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

    // Populates the vendor filter combo box.
    private void populateVendorFilter() {
        vendorFilterCombo.removeAllItems();
        vendorFilterCombo.addItem("All");
        File file = new File(VENDORS_FILE);
        if(file.exists()){
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while((line = br.readLine()) != null) {
                    String[] parts = line.split(",");
                    if(parts.length >= 1) {
                        String vendorUsername = parts[0].trim();
                        vendorFilterCombo.addItem(vendorUsername);
                    }
                }
            } catch(IOException ex) {
                JOptionPane.showMessageDialog(this, "Error reading vendor details: " + ex.getMessage());
            }
        }
    }

    // Loads reviews from REVIEWS_FILE and populates the table.
    // Uses split limit of 6 to ensure that review text with commas remains intact.
    private void loadReviews() {
        tableModel.setRowCount(0);
        File file = new File(REVIEWS_FILE);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "No reviews available.");
            return;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SS");
        String selectedVendor = vendorFilterCombo.getSelectedItem().toString();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Use split limit 6: customerID, vendorID, itemList, rating, reviewText, timestamp.
                String[] parts = line.split(",", 6);
                if (parts.length >= 6) {
                    String vendorID = parts[1].trim();
                    // If filter is not "All", skip reviews that do not match.
                    if (!selectedVendor.equals("All") && !vendorID.equals(selectedVendor))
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
                    tableModel.addRow(new Object[]{vendorID, itemList, rating, reviewText, formattedTs});
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading reviews: " + ex.getMessage());
        }
    }

    // Custom cell renderer that creates a new JTextArea for each cell in the Review column.
    class MultiLineCellRenderer implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            JTextArea textArea = new JTextArea();
            textArea.setText(value == null ? "" : value.toString());
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);
            textArea.setOpaque(true);
            textArea.setFont(table.getFont());
            if (isSelected) {
                textArea.setBackground(table.getSelectionBackground());
                textArea.setForeground(table.getSelectionForeground());
            } else {
                textArea.setBackground(table.getBackground());
                textArea.setForeground(table.getForeground());
            }
            int currentWidth = table.getColumnModel().getColumn(column).getWidth();
            textArea.setSize(new Dimension(currentWidth, Short.MAX_VALUE));
            int preferredHeight = textArea.getPreferredSize().height;
            if (table.getRowHeight(row) != preferredHeight) {
                table.setRowHeight(row, preferredHeight);
            }
            return textArea;
        }
    }
}
