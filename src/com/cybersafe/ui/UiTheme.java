package com.cybersafe.ui;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.text.JTextComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;

/** Colours, fonts and small factory methods that give every screen the same look. */
public final class UiTheme {
    public static final Color NAVY = new Color(0x12263F);
    public static final Color ACCENT = new Color(0x1F7A8C);
    public static final Color DANGER = new Color(0xC0392B);
    public static final Color SUCCESS = new Color(0x1E8449);
    public static final Color BG = new Color(0xF3F5F9);
    public static final Color BORDER = new Color(0xCBD3DF);
    public static final Color TEXT = new Color(0x1F2933);
    public static final Color MUTED = new Color(0x6B7785);
    public static final Color STRIPE = new Color(0xEEF3F8);

    private static String fontName = "SansSerif";

    private UiTheme() { }

    public static Font font(int style, float size) {
        return new Font(fontName, Font.PLAIN, 12).deriveFont(style, size);
    }

    /** Call once before creating any window. */
    public static void install() {
        Set<String> families = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String candidate : new String[] {"Segoe UI", "Open Sans", "Noto Sans", "Helvetica Neue"}) {
            if (families.contains(candidate)) {
                fontName = candidate;
                break;
            }
        }
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // keep the default look and feel
        }
        FontUIResource base = new FontUIResource(font(Font.PLAIN, 14f));
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            if (UIManager.get(key) instanceof FontUIResource) {
                UIManager.put(key, base);
            }
        }
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.BOLD, 13f));
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.PLAIN, 13f));
        l.setForeground(MUTED);
        return l;
    }

    public static <T extends JTextComponent> T style(T field) {
        field.setFont(font(Font.PLAIN, 14f));
        field.setForeground(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(7, 9, 7, 9)));
        return field;
    }

    /** Rounded, flat button painted by hand so the background colour works on every platform. */
    public static JButton button(String text, Color bg) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = !isEnabled() ? new Color(0xB8C0CC)
                        : getModel().isPressed() ? bg.darker().darker()
                        : getModel().isRollover() ? bg.darker() : bg;
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setForeground(Color.WHITE);
        b.setFont(font(Font.BOLD, 14f));
        b.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Text-only button that looks like a link. */
    public static JButton linkButton(String text) {
        JButton b = new JButton(text);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setForeground(ACCENT);
        b.setFont(font(Font.BOLD, 13f));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Check box that shows or hides the characters of a password field. */
    public static JCheckBox showToggle(JPasswordField field) {
        JCheckBox box = new JCheckBox("Show password");
        box.setOpaque(false);
        box.setFont(font(Font.PLAIN, 13f));
        box.setForeground(MUTED);
        char hidden = field.getEchoChar();
        box.addActionListener(e -> field.setEchoChar(box.isSelected() ? (char) 0 : hidden));
        return box;
    }

    /** Runs the action whenever the text of the component changes (lambda friendly). */
    public static void onTextChange(JTextComponent c, Runnable action) {
        c.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { action.run(); }
            @Override public void removeUpdate(DocumentEvent e) { action.run(); }
            @Override public void changedUpdate(DocumentEvent e) { action.run(); }
        });
    }

    public static void styleTable(JTable t) {
        t.setRowHeight(32);
        t.setFont(font(Font.PLAIN, 14f));
        t.setForeground(TEXT);
        t.setGridColor(new Color(0xE3E8EF));
        t.setShowVerticalLines(false);
        t.setSelectionBackground(new Color(0xBFE3EA));
        t.setSelectionForeground(TEXT);
        t.setFillsViewportHeight(true);
        Border pad = BorderFactory.createEmptyBorder(0, 10, 0, 10);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object v, boolean sel, boolean foc,
                                                           int row, int col) {
                super.getTableCellRendererComponent(table, v, sel, false, row, col);
                setBorder(pad);
                if (!sel) {
                    setBackground(row % 2 == 0 ? Color.WHITE : STRIPE);
                }
                return this;
            }
        });
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object v, boolean sel, boolean foc,
                                                           int row, int col) {
                super.getTableCellRendererComponent(table, v, false, false, row, col);
                setBackground(NAVY);
                setForeground(Color.WHITE);
                setFont(font(Font.BOLD, 13f));
                setBorder(pad);
                setOpaque(true);
                return this;
            }
        });
        t.getTableHeader().setPreferredSize(new java.awt.Dimension(10, 34));
    }

    /** Small padlock drawn with Java2D, used in every window header. */
    public static Icon lockIcon(int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.translate(x, y);
                float s = size / 32f;
                g2.setStroke(new BasicStroke(3.2f * s, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(Color.WHITE);
                g2.drawArc(Math.round(8 * s), Math.round(3 * s), Math.round(16 * s), Math.round(16 * s), 0, 180);
                g2.drawLine(Math.round(8 * s), Math.round(11 * s), Math.round(8 * s), Math.round(15 * s));
                g2.drawLine(Math.round(24 * s), Math.round(11 * s), Math.round(24 * s), Math.round(15 * s));
                g2.setColor(new Color(0x5FD0C5));
                g2.fillRoundRect(Math.round(4 * s), Math.round(14 * s), Math.round(24 * s), Math.round(16 * s),
                        Math.round(6 * s), Math.round(6 * s));
                g2.setColor(NAVY);
                g2.fillOval(Math.round(14 * s), Math.round(19 * s), Math.round(4 * s), Math.round(4 * s));
                g2.fillRect(Math.round(15 * s), Math.round(21 * s), Math.round(2 * s), Math.round(5 * s));
                g2.dispose();
            }
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }
}
