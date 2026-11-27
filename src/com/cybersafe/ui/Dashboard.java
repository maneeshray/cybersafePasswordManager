package com.cybersafe.ui;

import com.cybersafe.exception.CyberSafeException;
import com.cybersafe.model.Session;
import com.cybersafe.service.CredentialService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Home screen after login. Opens every password operation. */
public class Dashboard extends BaseFrame {
    private final Session session;
    private final CredentialService service;
    private final JLabel countLabel = new JLabel(" ");
    private final Map<Class<?>, BaseFrame> openWindows = new HashMap<>();

    public Dashboard(Session session) {
        super("Dashboard", "Signed in as " + session.getUser().getUsername(), 600, 470);
        this.session = session;
        this.service = new CredentialService(session);
    }

    @Override
    protected JComponent buildContent() {
        JLabel welcome = new JLabel("Welcome, " + session.getUser().getUsername());
        welcome.setFont(UiTheme.font(Font.BOLD, 22f));
        welcome.setForeground(UiTheme.TEXT);
        countLabel.setName("countLabel");
        countLabel.setFont(UiTheme.font(Font.PLAIN, 14f));
        countLabel.setForeground(UiTheme.MUTED);

        JPanel top = new JPanel(new BorderLayout(0, 4));
        top.setOpaque(false);
        top.add(welcome, BorderLayout.NORTH);
        top.add(countLabel, BorderLayout.SOUTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 14, 14));
        grid.setOpaque(false);
        grid.add(tile("Add Password", "addBtn", UiTheme.ACCENT, () -> open(AddPassword.class, () -> new AddPassword(session))));
        grid.add(tile("View Passwords", "viewBtn", new Color(0x2E5E8C), () -> open(ViewPasswords.class, () -> new ViewPasswords(session))));
        grid.add(tile("Update Password", "updateBtn", new Color(0x7D5BA6), () -> open(UpdatePassword.class, () -> new UpdatePassword(session))));
        grid.add(tile("Delete Password", "deleteBtn", UiTheme.DANGER, () -> open(DeletePassword.class, () -> new DeletePassword(session))));

        JButton logout = UiTheme.button("Logout", new Color(0x4B5563));
        logout.setName("logoutBtn");
        logout.addActionListener(e -> logout());
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(logout, BorderLayout.EAST);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(22, 30, 8, 30));
        body.add(top, BorderLayout.NORTH);
        body.add(grid, BorderLayout.CENTER);
        body.add(bottom, BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) { refreshCount(); }
        });
        refreshCount();
        return body;
    }

    private JButton tile(String text, String name, Color color, Runnable action) {
        JButton b = UiTheme.button(text, color);
        b.setName(name);
        b.setFont(UiTheme.font(Font.BOLD, 16f));
        b.addActionListener(e -> action.run());
        return b;
    }

    /** Opens a screen once; if it is already open it is just brought to the front. */
    private void open(Class<? extends BaseFrame> type, Supplier<? extends BaseFrame> factory) {
        BaseFrame frame = openWindows.get(type);
        if (frame == null || !frame.isDisplayable()) {
            frame = factory.get();
            openWindows.put(type, frame);
            frame.launch();
        } else {
            frame.toFront();
        }
    }

    private void refreshCount() {
        try {
            int n = service.list().size();
            countLabel.setText("You have " + n + " saved " + (n == 1 ? "password" : "passwords") + ".");
        } catch (CyberSafeException ex) {
            showError(ex.getMessage());
        }
    }

    private void logout() {
        BaseFrame.closeAll();
        new Login().launch();
    }
}
