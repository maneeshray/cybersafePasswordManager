package com.cybersafe.ui;

import com.cybersafe.exception.CyberSafeException;
import com.cybersafe.model.Session;
import com.cybersafe.service.AuthService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/** Login screen: authenticates the user with the master password. */
public class Login extends BaseFrame {
    private final AuthService auth = new AuthService();
    private final JTextField usernameField = UiTheme.style(new JTextField());
    private final JPasswordField passwordField = UiTheme.style(new JPasswordField());

    public Login() {
        super("Login", "Sign in with your master password", 440, 470);
    }

    @Override
    protected JComponent buildContent() {
        usernameField.setName("username");
        passwordField.setName("password");
        JCheckBox show = UiTheme.showToggle(passwordField);
        JButton loginBtn = UiTheme.button("Login", UiTheme.ACCENT);
        loginBtn.setName("loginBtn");
        JButton registerBtn = UiTheme.linkButton("Create an account");
        registerBtn.setName("registerLink");

        FormPanel form = new FormPanel();
        form.addField("Username", usernameField);
        form.addField("Master password", passwordField);
        form.addFull(show, 8);
        form.addFull(loginBtn, 16);

        JPanel links = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        links.setOpaque(false);
        links.add(UiTheme.muted("New user?"));
        links.add(registerBtn);

        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(26, 40, 10, 40));
        card.add(form, BorderLayout.NORTH);
        card.add(links, BorderLayout.CENTER);

        loginBtn.addActionListener(e -> doLogin());
        registerBtn.addActionListener(e -> new Register(this).launch());
        getRootPane().setDefaultButton(loginBtn);
        return card;
    }

    private void doLogin() {
        char[] password = passwordField.getPassword();
        try {
            Session session = auth.login(usernameField.getText(), password);
            new Dashboard(session).launch();
            dispose();
        } catch (CyberSafeException ex) {
            showError(ex.getMessage());
            passwordField.setText("");
        }
    }

    /** Called by the Register screen after a successful sign-up. */
    void onRegistered(String username) {
        usernameField.setText(username);
        passwordField.setText("");
        showSuccess("Account created. Please log in.");
        passwordField.requestFocusInWindow();
    }
}
