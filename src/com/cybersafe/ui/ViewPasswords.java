package com.cybersafe.ui;

import com.cybersafe.model.Credential;
import com.cybersafe.model.Session;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;

/** Displays the stored credentials; passwords can be revealed or copied. */
public class ViewPasswords extends CredentialTableFrame {
    private final JCheckBox revealBox = new JCheckBox("Show passwords");

    public ViewPasswords(Session session) {
        super("View Passwords", "Your saved credentials", session, 780, 560);
    }

    @Override
    protected JComponent buildActionPanel() {
        revealBox.setName("revealBox");
        revealBox.setOpaque(false);
        revealBox.setFont(UiTheme.font(java.awt.Font.PLAIN, 13f));
        revealBox.addActionListener(e -> refillTable());

        JButton copy = UiTheme.button("Copy password", UiTheme.ACCENT);
        copy.setName("copyBtn");
        JButton refresh = UiTheme.button("Refresh", new Color(0x4B5563));
        refresh.setName("refreshBtn");
        copy.addActionListener(e -> copySelected());
        refresh.addActionListener(e -> { reload(); showSuccess("List refreshed."); });

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(revealBox);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(copy);
        right.add(refresh);
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(left, BorderLayout.WEST);
        row.add(right, BorderLayout.EAST);
        return row;
    }

    /** Overrides the parent: show the real password when the box is ticked. */
    @Override
    protected String displayPassword(Credential c) {
        return revealBox.isSelected() ? c.getPassword() : super.displayPassword(c);
    }

    private void copySelected() {
        Credential c = selected();
        if (c == null) {
            showError("Select a row first.");
            return;
        }
        try {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(c.getPassword()), null);
            showSuccess("Password for \"" + c.getWebsite() + "\" copied to the clipboard.");
        } catch (IllegalStateException ex) {
            showError("Clipboard is not available.");
        }
    }
}
