package com.tlbbgmtool.ui.role;

import com.tlbbgmtool.common.DbConnection;
import com.tlbbgmtool.common.ServerType;
import com.tlbbgmtool.common.SharedData;
import com.tlbbgmtool.model.Role;
import com.tlbbgmtool.service.RoleDbService;
import com.tlbbgmtool.ui.UiUtils;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Role Management panel - equivalent to C# RoleListPage.
 */
public class RoleListPanel extends JPanel {

    private final Frame owner;
    private DbConnection dbConnection;
    private RoleDbService roleService;
    private ServerType serverType;

    private JTextField charKeywordField;
    private JTextField accKeywordField;
    private RoleTableModel tableModel;
    private JTable table;
    private List<Role> roles = new ArrayList<>();

    public RoleListPanel(Frame owner) {
        super(new BorderLayout(0, 4));
        this.owner = owner;
        buildUi();
    }

    private void buildUi() {
        // ---- Top toolbar ----
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));

        toolbar.add(new JLabel("Character keyword:"));
        charKeywordField = new JTextField(14);
        toolbar.add(charKeywordField);

        toolbar.add(new JLabel("Account keyword:"));
        accKeywordField = new JTextField(14);
        toolbar.add(accKeywordField);

        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> doSearch());
        charKeywordField.addActionListener(e -> doSearch());
        accKeywordField.addActionListener(e -> doSearch());
        toolbar.add(searchBtn);

        // ---- Table ----
        tableModel = new RoleTableModel(roles);
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(28);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumn("Actions").setCellRenderer(new ActionRenderer());
        table.getColumn("Actions").setCellEditor(new ActionEditor(this));
        table.getColumn("Actions").setMinWidth(200);
        table.getColumn("Actions").setMaxWidth(220);

        add(toolbar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void onConnected(DbConnection conn, ServerType type) {
        this.dbConnection = conn;
        this.serverType = type;
        this.roleService = new RoleDbService(conn);
    }

    public void onDisconnected() {
        this.dbConnection = null;
        this.roleService = null;
        roles.clear();
        tableModel.fireTableDataChanged();
    }

    // ---- Actions ----

    public void doSearch() {
        if (roleService == null) return;
        String charKw = charKeywordField.getText().trim();
        String accKw = accKeywordField.getText().trim();
        SwingWorker<List<Role>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Role> doInBackground() throws Exception {
                return roleService.searchRoles(charKw, accKw);
            }

            @Override
            protected void done() {
                try {
                    roles = get();
                    tableModel.setData(roles);
                } catch (Exception e) {
                    UiUtils.showError(owner, "Search failed: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    public void onEdit(int row) {
        if (row < 0 || row >= roles.size()) return;
        Role role = roles.get(row);
        RoleWindow win = new RoleWindow(owner, role, roleService, serverType);
        win.setVisible(true);
        // Refresh after editing
        doSearch();
    }

    public void onBan(int row) {
        if (row < 0 || row >= roles.size()) return;
        Role role = roles.get(row);
        if (!UiUtils.confirm(owner, "Ban character \"" + role.getCharName() + "\"?")) return;
        long id = role.getCharGuid();
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception { roleService.banRole(id); return null; }
            @Override protected void done() { handleSave(this); }
        };
        w.execute();
    }

    public void onUnban(int row) {
        if (row < 0 || row >= roles.size()) return;
        Role role = roles.get(row);
        if (!UiUtils.confirm(owner, "Unban character \"" + role.getCharName() + "\"?")) return;
        long id = role.getCharGuid();
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception { roleService.unbanRole(id); return null; }
            @Override protected void done() { handleSave(this); }
        };
        w.execute();
    }

    private void handleSave(SwingWorker<Void, Void> w) {
        try {
            w.get();
            doSearch();
        } catch (Exception e) {
            UiUtils.showError(owner, "Operation failed: " + e.getMessage());
        }
    }

    // ---- Table model ----

    static class RoleTableModel extends AbstractTableModel {
        private static final String[] COLS = {"Char ID", "Character Name", "Account", "Faction", "Level", "Yuan Bao", "Actions"};
        private List<Role> data;

        RoleTableModel(List<Role> data) { this.data = data; }

        void setData(List<Role> data) { this.data = data; fireTableDataChanged(); }
        List<Role> getData() { return data; }

        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return COLS.length; }
        @Override public String getColumnName(int col) { return COLS[col]; }
        @Override public boolean isCellEditable(int row, int col) { return col == 6; }

        @Override
        public Object getValueAt(int row, int col) {
            Role r = data.get(row);
            String factionName = SharedData.menpaiMap.getOrDefault(r.getMenpai(), "Faction " + r.getMenpai());
            return switch (col) {
                case 0 -> r.getCharGuid();
                case 1 -> r.getCharName();
                case 2 -> r.getAccName();
                case 3 -> factionName;
                case 4 -> r.getLevel();
                case 5 -> r.getYuanBao();
                case 6 -> "Actions";
                default -> "";
            };
        }
    }

    // ---- Action renderer/editor ----

    private static class ActionRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        ActionRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 4, 2));
            add(new JButton("Edit")); add(new JButton("Ban")); add(new JButton("Unban"));
            setOpaque(true);
        }
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            setBackground(sel ? t.getSelectionBackground() : t.getBackground()); return this;
        }
    }

    private static class ActionEditor extends AbstractCellEditor
            implements javax.swing.table.TableCellEditor {
        private final RoleListPanel panel;
        private final JPanel cell;
        private int currentRow = -1;

        ActionEditor(RoleListPanel panel) {
            this.panel = panel;
            cell = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 2));
            JButton editBtn = new JButton("Edit");
            editBtn.addActionListener(e -> { fireEditingStopped(); panel.onEdit(currentRow); });
            JButton banBtn = new JButton("Ban");
            banBtn.addActionListener(e -> { fireEditingStopped(); panel.onBan(currentRow); });
            JButton unbanBtn = new JButton("Unban");
            unbanBtn.addActionListener(e -> { fireEditingStopped(); panel.onUnban(currentRow); });
            cell.add(editBtn); cell.add(banBtn); cell.add(unbanBtn);
        }

        @Override
        public Component getTableCellEditorComponent(JTable t, Object v, boolean sel, int row, int col) {
            currentRow = row;
            cell.setBackground(t.getSelectionBackground());
            return cell;
        }
        @Override public Object getCellEditorValue() { return "Actions"; }
    }
}
