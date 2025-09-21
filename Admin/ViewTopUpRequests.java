package Admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableCellEditor;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;

public class ViewTopUpRequests extends JFrame {
    private JTable requestsTable;
    private DefaultTableModel tableModel;
    private final String REQUESTS_FILE = "Admin/topup_requests.txt";
    private final String CUSTOMERS_FILE = "Customer/customer_details.txt";
    private final String NOTIFICATIONS_FILE = "Customer/notifications.txt";

    public ViewTopUpRequests() {
        setTitle("View TopUp Requests");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Setup table with four columns.
        String[] columnNames = {"Username", "Requested Amount", "Approve", "Decline"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 2 || column == 3) {
                    return JButton.class;
                }
                return String.class;
            }
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2 || column == 3;
            }
        };

        requestsTable = new JTable(tableModel);
        requestsTable.setRowHeight(30);

        // Set custom renderer and editor for button columns.
        requestsTable.getColumn("Approve").setCellRenderer(new ButtonRenderer());
        requestsTable.getColumn("Decline").setCellRenderer(new ButtonRenderer());
        requestsTable.getColumn("Approve").setCellEditor(new ButtonEditor(new JCheckBox()));
        requestsTable.getColumn("Decline").setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane scrollPane = new JScrollPane(requestsTable);
        add(scrollPane, BorderLayout.CENTER);

        loadRequests();
        setVisible(true);
    }

    private void loadRequests() {
        tableModel.setRowCount(0);
        try (BufferedReader reader = new BufferedReader(new FileReader(REQUESTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                // Expecting 4 fields: username, requestedAmount, approveStatus, declineStatus.
                if (data.length == 4) {
                    addRowToTable(data[0].trim(), data[1].trim(), data[2].trim(), data[3].trim());
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading requests!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addRowToTable(String username, String amount, String approveStatus, String declineStatus) {
        JButton approveButton = new JButton("Approve");
        JButton declineButton = new JButton("Decline");

        approveButton.addActionListener(e -> processRequest(username, amount, true));
        declineButton.addActionListener(e -> processRequest(username, amount, false));

        tableModel.addRow(new Object[]{username, amount, approveButton, declineButton});
    }

    private void processRequest(String username, String amount, boolean isApproved) {
        ArrayList<String> updatedRequests = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(REQUESTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith(username + "," + amount + ",")) {
                    updatedRequests.add(line);
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error processing request!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (isApproved) {
            updateCustomerBalance(username, amount);
            sendNotification(username, "Your credit has been topped up by $" + amount + ".");
        } else {
            sendNotification(username, "Your credit request has been declined.");
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(REQUESTS_FILE))) {
            for (String request : updatedRequests) {
                writer.println(request);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error updating requests file!", "Error", JOptionPane.ERROR_MESSAGE);
        }

        loadRequests();
    }

    // Updated to use double parsing to handle decimal values.
    private void updateCustomerBalance(String username, String amount) {
        ArrayList<String> updatedCustomers = new ArrayList<>();
        boolean userFound = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(CUSTOMERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                // Assuming first attribute is username and sixth attribute is credit amount.
                if (data.length >= 5 && data[0].trim().equals(username)) {
                    double currentBalance = (data.length == 6) ? Double.parseDouble(data[5].trim()) : 0;
                    double newBalance = currentBalance + Double.parseDouble(amount);
                    if (data.length < 6) {
                        updatedCustomers.add(String.join(",", data[0], data[1], data[2], data[3], data[4], String.valueOf(newBalance)));
                    } else {
                        data[5] = String.valueOf(newBalance);
                        updatedCustomers.add(String.join(",", data));
                    }
                    userFound = true;
                } else {
                    updatedCustomers.add(line);
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading customer data!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!userFound) {
            JOptionPane.showMessageDialog(this, "Customer not found!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(CUSTOMERS_FILE))) {
            for (String customer : updatedCustomers) {
                writer.println(customer);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error updating customer balance!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sendNotification(String username, String message) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(NOTIFICATIONS_FILE, true))) {
            writer.println(username + "," + message + "," + java.time.LocalDateTime.now());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error sending notification!", "Error", JOptionPane.ERROR_MESSAGE);
        }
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
