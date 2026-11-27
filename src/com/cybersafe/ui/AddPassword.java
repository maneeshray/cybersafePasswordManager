package com.cybersafe.ui;

import com.cybersafe.exception.CyberSafeException;
import com.cybersafe.model.Session;
import com.cybersafe.service.CredentialService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;

/** Form to add a new credential. */
public class AddPassword extends BaseFrame {
    private final CredentialService service;
    private final JTextField websiteField = UiTheme.style(new JTextField());
    private final JTextField usernameField = UiTheme.style(new JTextField());
    private final JPasswordField passwordField = UiTheme.style(new JPasswordField());

    public AddPassword(Session session) {
        super("Add Password", "Save a new credential", 480, 540);
        this.service = new CredentialService(session);
    }

    @Override
    protected JComponent buildContent() {
        websiteField.setName("website");
        usernameField.setName("accountUser");
        passwordField.setName("accountPass");
        JCheckBox show = UiTheme.showToggle(passwordField);
        JButton save = UiTheme.button("Save", UiTheme.ACCENT);
        save.setName("saveBtn");
        JButton clear = UiTheme.button("Clear", new Color(0x4B5563));
        clear.setName("clearBtn");
        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 0));
        buttons.setOpaque(false);
        buttons.add(save);
        buttons.add(clear);

        FormPanel form = new FormPanel();
        form.addField("Website / account name", websiteField);
        form.addField("Username", usernameField);
        form.addField("Password", passwordField);
        form.addFull(show, 8);
        form.addFull(buttons, 16);

        JPanel card = new JPanel(new BorderLayout());
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(24, 40, 10, 40));
        card.add(form, BorderLayout.NORTH);

        save.addActionListener(e -> doSave());
        clear.addActionListener(e -> clearForm());
        getRootPane().setDefaultButton(save);
        return card;
    }

    private void doSave() {
        try {
            service.add(websiteField.getText(), usernameField.getText(), passwordField.getPassword());
            showSuccess("Saved \"" + websiteField.getText().trim() + "\" (password encrypted).");
            clearFields();
        } catch (CyberSafeException ex) {
            showError(ex.getMessage());
        }
    }

    private void clearForm() {
        clearFields();
        clearStatus();
    }

    private void clearFields() {
        websiteField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        websiteField.requestFocusInWindow();
    }
}
