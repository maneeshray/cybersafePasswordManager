package com.cybersafe.ui;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

/**
 * Parent class of every screen (inheritance). It builds the common header and status bar
 * and asks the subclass for its own content by calling the abstract method buildContent().
 */
public abstract class BaseFrame extends JFrame {
    private static final List<BaseFrame> OPEN = new ArrayList<>();
    private final JLabel statusBar = new JLabel(" ");
    private final String heading;

    protected BaseFrame(String title, String heading, int width, int height) {
        super("CyberSafe - " + title);
        this.heading = heading;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(width, height);
        setMinimumSize(new Dimension(Math.min(width, 520), Math.min(height, 420)));
        setLocationRelativeTo(null);
    }

    /** Each screen supplies its own content (overridden in every subclass). */
    protected abstract JComponent buildContent();

    /** Builds the window and shows it. Must be called on the Swing event thread. */
    public void launch() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BG);
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildContent(), BorderLayout.CENTER);
        statusBar.setFont(UiTheme.font(Font.BOLD, 13f));
        statusBar.setBorder(BorderFactory.createEmptyBorder(8, 18, 10, 18));
        statusBar.setName("status");
        root.add(statusBar, BorderLayout.SOUTH);
        setContentPane(root);
        OPEN.add(this);
        setVisible(true);
    }

    @Override
    public void dispose() {
        OPEN.remove(this);
        super.dispose();
    }

    /** Snapshot of the CyberSafe windows that are currently open. */
    public static List<BaseFrame> openFrames() {
        return new ArrayList<>(OPEN);
    }

    /** Closes every open CyberSafe window (used by Logout). */
    public static void closeAll() {
        for (BaseFrame f : openFrames()) {
            f.dispose();
        }
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(UiTheme.NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel logo = new JLabel(UiTheme.lockIcon(34));
        JLabel name = new JLabel("CyberSafe");
        name.setFont(UiTheme.font(Font.BOLD, 20f));
        name.setForeground(Color.WHITE);
        JLabel sub = new JLabel(heading);
        sub.setFont(UiTheme.font(Font.PLAIN, 13f));
        sub.setForeground(new Color(0xB5C4D6));
        JPanel text = new JPanel(new BorderLayout());
        text.setOpaque(false);
        text.add(name, BorderLayout.NORTH);
        text.add(sub, BorderLayout.SOUTH);
        header.add(logo, BorderLayout.WEST);
        header.add(text, BorderLayout.CENTER);
        return header;
    }

    public void showError(String message) {
        statusBar.setForeground(UiTheme.DANGER);
        statusBar.setText(message);
    }

    public void showSuccess(String message) {
        statusBar.setForeground(UiTheme.SUCCESS);
        statusBar.setText(message);
    }

    public void clearStatus() {
        statusBar.setText(" ");
    }
}
