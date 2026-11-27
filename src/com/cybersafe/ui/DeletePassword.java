package com.cybersafe.ui;

import com.cybersafe.exception.CyberSafeException;
import com.cybersafe.model.Credential;
import com.cybersafe.model.Session;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/** Select a row and delete it after confirmation. */
public class DeletePassword extends CredentialTableFrame {

    public DeletePassword(Session session) {
        super("Delete Password", "Select a credential to remove", session, 780, 540);
    }

    @Override
    protected JComponent buildActionPanel() {
        JButton delete = UiTheme.button("Delete selected", UiTheme.DANGER);
        delete.setName("deleteSelectedBtn");
        delete.addActionListener(e -> doDelete());
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(delete);
        row.add(right, BorderLayout.EAST);
        return row;
    }

    private void doDelete() {
        Credential c = selected();
        if (c == null) {
            showError("Select a credential in the table first.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete the saved password for \"" + c.getWebsite() + "\" (" + c.getAccountUsername() + ")?\n"
                        + "This cannot be undone.",
                "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.delete(c.getId());
            reload();
            showSuccess("Deleted \"" + c.getWebsite() + "\".");
        } catch (CyberSafeException ex) {
            showError(ex.getMessage());
        }
    }
}
