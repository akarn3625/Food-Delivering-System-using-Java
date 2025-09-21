package FinalAssignment;

import javax.swing.*;

public abstract class   BaseLogin extends JFrame {
    protected int attempts = 3; // Common attempt counter for all logins

    protected void handleFailedAttempt() {
        attempts--;
        if (attempts > 0) {
            JOptionPane.showMessageDialog(this, "Incorrect credentials! " + attempts + " attempts left.");
        } else {
            JOptionPane.showMessageDialog(this, "Too many failed attempts! Returning to Home.");
            SwingUtilities.invokeLater(() -> {
                new HomeCustomer().setVisible(true);
                dispose();
            });
        }
    }
}
