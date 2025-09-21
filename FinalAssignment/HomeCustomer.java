package FinalAssignment;

import Admin.AdminLogin;
import Vendor.VendorLogin;
import Customer.CustomerLogin;
import DeliveryRunner.DeliveryRunnerLogin;
import javax.swing.*;
import java.awt.*;

public class HomeCustomer extends JFrame {

    // Custom panel that draws a background image.
    class BackgroundPanel extends JPanel {
        private Image background;

        public BackgroundPanel(Image background) {
            this.background = background;
            setLayout(new BorderLayout());
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if(background != null) {
                g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }

    public HomeCustomer() {
        setTitle("University Cafe - Customer Home");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Load background image with absolute path
        ImageIcon bgIcon = new ImageIcon(getClass().getResource("/FinalAssignment/background.jpg"));
        Image bgImage = bgIcon.getImage().getScaledInstance(800, 500, Image.SCALE_SMOOTH);
        BackgroundPanel backgroundPanel = new BackgroundPanel(bgImage);
        setContentPane(backgroundPanel);

        // 🔹 Top Navigation Bar
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false); // Transparent

        // 🔹 Logo Replacement: Load "Logo.jpg" from the same package and scale it
        ImageIcon logoIcon = new ImageIcon(getClass().getResource("/FinalAssignment/Logo.jpg"));
        Image scaledLogo = logoIcon.getImage().getScaledInstance(90, 90, Image.SCALE_SMOOTH);
        JLabel logoLabel = new JLabel(new ImageIcon(scaledLogo));
        topPanel.add(logoLabel, BorderLayout.WEST);

        // 🔹 Navigation Options
        JPanel navPanel = new JPanel();
        navPanel.setOpaque(false);
        navPanel.add(new JLabel("About us      "));
        navPanel.add(new JLabel("           Contact Us"));
        navPanel.setFont(new Font("Arial", Font.BOLD, 17));
        topPanel.add(navPanel, BorderLayout.CENTER);

        // 🔹 Login Dropdown (Reduced size)
        JPanel loginPanel = new JPanel();
        loginPanel.setOpaque(false);
        loginPanel.add(new JLabel("Login as:"));
        String[] userTypes = {"Administrator", "Vendor", "Customer", "DeliveryRunner"};
        JComboBox<String> loginDropdown = new JComboBox<>(userTypes);
        loginDropdown.setPreferredSize(new Dimension(110, 22));
        loginPanel.add(loginDropdown);
        topPanel.add(loginPanel, BorderLayout.EAST);

        backgroundPanel.add(topPanel, BorderLayout.NORTH);

        // 🔹 Main Panel (Top Choices Section)
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        JLabel topChoicesLabel = new JLabel("Top Choices", SwingConstants.CENTER);
        topChoicesLabel.setFont(new Font("Arial", Font.BOLD, 18));
        mainPanel.add(topChoicesLabel, BorderLayout.NORTH);

        // 🔹 List of vendors with associated food images
        String[] vendors = {
                "Vendor 1 - Aesthetic Buff Momo",
                "Vendor 2 - Devil's Chicken Wings",
                "Vendor 3 - The Good Pizza",
                "Vendor 4 - Burger & Fries",
                "Vendor 5 - Queen Ice Cream",
                "Vendor 6 - Thenthuk",
                "Vendor 7 - Sweet Pancakes"
        };

        JList<String> vendorList = new JList<>(vendors);
        vendorList.setFixedCellHeight(100);
        vendorList.setFont(new Font("Arial", Font.PLAIN, 16));
        vendorList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Custom cell renderer to display images alongside text
        vendorList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                String text = value.toString();
                String imageName = "defaultFood.jpg"; // Fallback image
                if (text.contains("Vendor 1")) {
                    imageName = "vendorA.jpg";
                } else if (text.contains("Vendor 2")) {
                    imageName = "vendorB.jpg";
                } else if (text.contains("Vendor 3")) {
                    imageName = "vendorC.jpg";
                } else if (text.contains("Vendor 4")) {
                    imageName = "vendorD.jpg";
                } else if (text.contains("Vendor 5")) {
                    imageName = "vendorE.jpg";
                } else if (text.contains("Vendor 6")) {
                    imageName = "vendorF.jpg";
                } else if (text.contains("Vendor 7")) {
                    imageName = "vendorG.jpg";
                }
                // Load image from absolute path
                ImageIcon icon = new ImageIcon(getClass().getResource("/FinalAssignment/" + imageName));
                Image scaledImage = icon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
                label.setIcon(new ImageIcon(scaledImage));
                label.setHorizontalTextPosition(SwingConstants.RIGHT);
                label.setVerticalTextPosition(SwingConstants.CENTER);
                label.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
                // Increase preferred width to make list bigger
                label.setPreferredSize(new Dimension(400, 100));
                return label;
            }
        });

        // Increase scroll pane width to give more room
        JScrollPane scrollPane = new JScrollPane(vendorList);
        scrollPane.setPreferredSize(new Dimension(500, 300));
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

        JPanel listPanel = new JPanel(new GridBagLayout());
        listPanel.setOpaque(false);
        listPanel.add(scrollPane);

        mainPanel.add(listPanel, BorderLayout.CENTER);
        backgroundPanel.add(mainPanel, BorderLayout.CENTER);

        // 🔹 Action Listener for Login Selection
        loginDropdown.addActionListener(e -> {
            String selectedUser = (String) loginDropdown.getSelectedItem();
            setVisible(false);
            SwingUtilities.invokeLater(() -> {
                if ("Administrator".equals(selectedUser)) {
                    new AdminLogin().setVisible(true);
                } else if ("Vendor".equals(selectedUser)) {
                    new VendorLogin().setVisible(true);
                } else if ("Customer".equals(selectedUser)) {
                    new CustomerLogin().setVisible(true);
                } else if ("DeliveryRunner".equals(selectedUser)) {
                    new DeliveryRunnerLogin().setVisible(true);
                }
                dispose();
            });
        });
    }
}
