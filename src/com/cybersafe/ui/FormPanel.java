package com.cybersafe.ui;

import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Simple vertical form: caption above each input field. */
public class FormPanel extends JPanel {
    private int row = 0;

    public FormPanel() {
        super(new GridBagLayout());
        setOpaque(false);
    }

    public void addField(String caption, JComponent field) {
        add(UiTheme.label(caption), constraints(new Insets(row == 0 ? 0 : 12, 0, 4, 0)));
        add(field, constraints(new Insets(0, 0, 0, 0)));
    }

    public void addFull(JComponent component, int topGap) {
        add(component, constraints(new Insets(topGap, 0, 0, 0)));
    }

    private GridBagConstraints constraints(Insets insets) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row++;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.insets = insets;
        return c;
    }
}
