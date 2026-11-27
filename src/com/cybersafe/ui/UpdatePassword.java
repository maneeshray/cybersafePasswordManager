package com.cybersafe.ui;

import com.cybersafe.exception.CyberSafeException;
import com.cybersafe.model.Credential;
import com.cybersafe.model.Session;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridLayout;

/** Select a row, edit it in the form below and save the change. */
public class UpdatePassword extends CredentialTableFrame {
    private final JTextField websiteField = UiTheme.style(new JTextField());
    private final JTextField usernameField = UiTheme.style(new JTextField());
    private final JPasswordField passwordField = UiTheme.style(new JPasswordField());
    private final JButton updateBtn = UiTheme.button("Update selected", UiTheme.ACCENT);

    public UpdatePassword(Session session) {
        super("Update Password", "Select a credential and edit it", session, 820, 700);
    }

    @Override
    protected JComponent buildActionPanel() {
        websiteField.setName("website");
        usernameField.setName("accountUser");
        passwordField.setName("accountPass");
        updateBtn.setName("updateSelectedBtn");
        updateBtn.setEnabled(false);
        JCheckBox show = UiTheme.showToggle(passwordField);

        JPanel fields = new JPanel(new GridLayout(2, 3, 12, 4));
        fields.setOpaque(false);
        fields.add(UiTheme.label("Website / account name"));
        fields.add(UiTheme.label("Username"));
        fields.add(UiTheme.label("Password"));
        fields.add(websiteField);
        fields.add(usernameField);
        fields.add(passwordField);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(show, BorderLayout.WEST);
        bottom.add(updateBtn, BorderLayout.EAST);

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(6, 0, 4, 0));
        panel.add(fields, BorderLayout.NORTH);
        panel.add(bottom, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillForm();
            }
        });
        updateBtn.addActionListener(e -> doUpdate());
        return panel;
    }

    private void fillForm() {
        Credential c = selected();
        boolean has = c != null;
        websiteField.setText(has ? c.getWebsite() : "");
        usernameField.setText(has ? c.getAccountUsername() : "");
        passwordField.setText(has ? c.getPassword() : "");
        updateBtn.setEnabled(has);
    }

    private void doUpdate() {
        Credential c = selected();
        if (c == null) {
            showError("Select a credential in the table first.");
            return;
        }
        try {
            service.update(c.getId(), websiteField.getText(), usernameField.getText(), passwordField.getPassword());
            reload();
            showSuccess("Credential updated.");
        } catch (CyberSafeException ex) {
            showError(ex.getMessage());
        }
    }
}
