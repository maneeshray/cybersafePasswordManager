package com.cybersafe;

import com.cybersafe.db.DatabaseConnection;
import com.cybersafe.exception.DatabaseException;
import com.cybersafe.ui.Login;
import com.cybersafe.ui.UiTheme;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** Entry point of the CyberSafe Password Management System. */
public class Main {
    public static void main(String[] args) {
        UiTheme.install();
        SwingUtilities.invokeLater(() -> {
            try {
                DatabaseConnection.initializeSchema();
                new Login().launch();
            } catch (DatabaseException ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage(),
                        "CyberSafe - Database error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
