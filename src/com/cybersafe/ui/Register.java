package com.cybersafe.ui;

import com.cybersafe.exception.CyberSafeException;
import com.cybersafe.model.User;
import com.cybersafe.service.AuthService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;

/** Registration screen for new users. */
public class Register extends BaseFrame {
    private final Login parent;
    private final AuthService auth = new AuthService();
    private final JTextField usernameField = UiTheme.style(new JTextField());
    private final JPasswordField passwordField = UiTheme.style(new JPasswordField());
    private final JPasswordField confirmField = UiTheme.style(new JPasswordField());

    public Register(Login parent) {
        super("Register", "Create your master account", 440, 560);
        this.parent = parent;
    }

    @Override
    protected JComponent buildContent() {
        usernameField.setName("username");
        passwordField.setName("password");
        confirmField.setName("confirm");
        JCheckBox show = UiTheme.showToggle(passwordField);
        show.addActionListener(e -> confirmField.setEchoChar(show.isSelected() ? (char) 0 : '*'));
        JButton registerBtn = UiTheme.button("Register", UiTheme.ACCENT);
        registerBtn.setName("registerBtn");

        FormPanel form = new FormPanel();
        form.addField("Username", usernameField);
        form.addField("Master password (min. 8 characters)", passwordField);
        form.addField("Confirm master password", confirmField);
        form.addFull(show, 8);
        form.addFull(registerBtn, 16);

        JPanel card = new JPanel(new BorderLayout());
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(24, 40, 10, 40));
        card.add(form, BorderLayout.NORTH);

        registerBtn.addActionListener(e -> doRegister());
        getRootPane().setDefaultButton(registerBtn);
        return card;
    }

    private void doRegister() {
        try {
            User user = auth.register(usernameField.getText(), passwordField.getPassword(),
                    confirmField.getPassword());
            parent.onRegistered(user.getUsername());
            dispose();
        } catch (CyberSafeException ex) {
            showError(ex.getMessage());
        }
    }
}
