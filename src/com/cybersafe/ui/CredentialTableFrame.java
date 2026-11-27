package com.cybersafe.ui;

import com.cybersafe.exception.CyberSafeException;
import com.cybersafe.model.Credential;
import com.cybersafe.model.Session;
import com.cybersafe.service.CredentialService;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Parent of the View, Update and Delete screens: a searchable table of the user's credentials.
 * Subclasses add their own action panel below the table.
 */
public abstract class CredentialTableFrame extends BaseFrame {
    private static final String[] COLUMNS = {"Website / Account", "Username", "Password"};

    protected final CredentialService service;
    protected final DefaultTableModel model;
    protected final JTable table;
    private final JTextField searchField = UiTheme.style(new JTextField());
    private List<Credential> all = new ArrayList<>();
    private List<Credential> shown = new ArrayList<>();

    protected CredentialTableFrame(String title, String heading, Session session, int width, int height) {
        super(title, heading, width, height);
        this.service = new CredentialService(session);
        this.model = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        this.table = new JTable(model);
    }

    /** The row of buttons / form shown under the table (overridden by each screen). */
    protected abstract JComponent buildActionPanel();

    /** How the password column is displayed. Overridden by ViewPasswords to reveal it. */
    protected String displayPassword(Credential c) { return "********"; }

    @Override
    protected JComponent buildContent() {
        UiTheme.styleTable(table);
        table.setName("table");
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        searchField.setName("search");
        UiTheme.onTextChange(searchField, this::refillTable);

        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);
        searchRow.add(UiTheme.label("Search"), BorderLayout.WEST);
        searchRow.add(searchField, BorderLayout.CENTER);
        JLabel hint = UiTheme.muted("by website or username");
        searchRow.add(hint, BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        scroll.getViewport().setBackground(java.awt.Color.WHITE);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(16, 20, 4, 20));
        body.add(searchRow, BorderLayout.NORTH);
        body.add(scroll, BorderLayout.CENTER);
        body.add(buildActionPanel(), BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) { reload(); }
        });
        reload();
        return body;
    }

    /** Reads the database again; the table is only rebuilt if something changed. */
    protected void reload() {
        try {
            List<Credential> fresh = service.list();
            if (!fresh.equals(all)) {
                all = fresh;
                refillTable();
            }
        } catch (CyberSafeException ex) {
            showError(ex.getMessage());
        }
    }

    /** Filters the loaded credentials with a lambda and shows the matches. */
    protected void refillTable() {
        Credential previous = selected();
        String query = searchField.getText();
        shown = all.stream().filter(c -> c.matches(query)).collect(Collectors.toList());
        model.setRowCount(0);
        for (Credential c : shown) {
            model.addRow(new Object[] {c.getWebsite(), c.getAccountUsername(), displayPassword(c)});
        }
        if (previous != null) {
            for (int i = 0; i < shown.size(); i++) {
                if (shown.get(i).getId() == previous.getId()) {
                    int view = table.convertRowIndexToView(i);
                    table.setRowSelectionInterval(view, view);
                    break;
                }
            }
        }
    }

    /** The credential whose row is selected, or null. */
    protected Credential selected() {
        int row = table.getSelectedRow();
        if (row < 0 || table.convertRowIndexToModel(row) >= shown.size()) {
            return null;
        }
        return shown.get(table.convertRowIndexToModel(row));
    }
}
