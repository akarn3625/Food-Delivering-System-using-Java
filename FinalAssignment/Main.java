package FinalAssignment;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new HomeCustomer().setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}
