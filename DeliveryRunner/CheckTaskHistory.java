package DeliveryRunner;

import FinalAssignment.HomeCustomer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

public class CheckTaskHistory extends JFrame {
    private final String HISTORY_FILE = "DeliveryRunner/history.txt"; // Format: vendorUsername,100,timestamp
    private JTable historyTable;
    private DefaultTableModel tableModel;
    private JLabel summaryLabel;
    private JButton refreshButton;

    public CheckTaskHistory(String deliveryRunnerID) {
        setTitle("Task History");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top Panel: Back arrow and title.
        JPanel topPanel = new JPanel(new BorderLayout());
        JButton backButton = new JButton("\u2190"); // Back arrow icon.
        backButton.setFont(new Font("Arial", Font.BOLD, 18));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            new DeliveryRunnerDashboard(deliveryRunnerID).setVisible(true);
            dispose();
        });
        topPanel.add(backButton, BorderLayout.WEST);
        JLabel titleLabel = new JLabel("Task History", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        topPanel.add(titleLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel: Table to display history.
        String[] columnNames = {"Runner Username", "Amount Earned", "Timestamp"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        historyTable = new JTable(tableModel);
        historyTable.setRowHeight(30);
        JScrollPane scrollPane = new JScrollPane(historyTable);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Panel: Refresh button and summary.
        JPanel bottomPanel = new JPanel(new BorderLayout());
        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadHistory());
        bottomPanel.add(refreshButton, BorderLayout.WEST);
        summaryLabel = new JLabel("Total Tasks: 0, Total Earnings: 0 credits");
        summaryLabel.setFont(new Font("Arial", Font.BOLD, 16));
        bottomPanel.add(summaryLabel, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        loadHistory();
        setVisible(true);
    }

    // Loads the task history from the HISTORY_FILE.
    private void loadHistory() {
        tableModel.setRowCount(0);
        int totalTasks = 0;
        int totalEarnings = 0;
        File file = new File(HISTORY_FILE);
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "No history available.");
            summaryLabel.setText("Total Tasks: 0, Total Earnings: 0 credits");
            return;
        }
        // Formatter for timestamp (assuming it is stored as a long or already formatted)
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SS");
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Each line: vendorUsername,100,timestamp
                String[] parts = line.split(",", 3);
                if (parts.length >= 3) {
                    String vendorUsername = parts[0].trim();
                    String amountStr = parts[1].trim();
                    String timestampStr = parts[2].trim();
                    // If timestamp is stored as a long, convert it:
                    try {
                        long ts = Long.parseLong(timestampStr);
                        timestampStr = LocalDateTime.ofInstant(Instant.ofEpochMilli(ts), ZoneId.systemDefault()).format(formatter);
                    } catch (NumberFormatException ex) {
                        // Otherwise, assume it's already formatted.
                    }
                    tableModel.addRow(new Object[]{vendorUsername, amountStr, timestampStr});
                    totalTasks++;
                    try {
                        totalEarnings += Integer.parseInt(amountStr);
                    } catch (NumberFormatException ex) {
                        // Skip if parsing fails.
                    }
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading history: " + ex.getMessage());
        }
        summaryLabel.setText("Total Tasks: " + totalTasks + ", Total Earnings: " + totalEarnings + " credits");
    }
}
