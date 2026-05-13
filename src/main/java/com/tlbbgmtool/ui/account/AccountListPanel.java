package com.tlbbgmtool.ui.account;

import com.tlbbgmtool.common.DbConnection;
import com.tlbbgmtool.model.UserAccount;
import com.tlbbgmtool.service.AccountDbService;
import com.tlbbgmtool.ui.UiUtils;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Account Management panel - hosts the account search/list.
 * Equivalent to C# AccountListPage.
 */
public class AccountListPanel extends JPanel {

    private final Frame owner;
    private DbConnection dbConnection;
    private AccountDbService accountService;

    private JTextField searchField;
    private AccountTableModel tableModel;
    private JTable table;
    private List<UserAccount> accounts = new ArrayList<>();

    public AccountListPanel(Frame owner) {
        super(new BorderLayout(0, 4));
        this.owner = owner;
        buildUi();
    }

    private void buildUi() {
        // ---- Top toolbar ----
        JPanel toolbar = new JPanel(new BorderLayout(8, 0));
        toolbar.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        searchPanel.add(new JLabel("Account keyword:"));
        searchField = new JTextField(18);
        searchPanel.add(searchField);
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> doSearch());
        searchPanel.add(searchBtn);
        // Allow Enter key in search field
        searchField.addActionListener(e -> doSearch());

        JButton addBtn = new JButton("Add Account");
        addBtn.addActionListener(e -> onAdd());

        toolbar.add(searchPanel, BorderLayout.CENTER);
        toolbar.add(addBtn, BorderLayout.EAST);

        // ---- Table ----
        tableModel = new AccountTableModel(accounts);
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.getTableHeader().setReorderingAllowed(false);

        // Action column as buttons rendered via a custom renderer/editor
        table.getColumn("Actions").setCellRenderer(new ActionButtonRenderer());
        table.getColumn("Actions").setCellEditor(new ActionButtonEditor(this));
        table.getColumn("Actions").setMinWidth(140);
        table.getColumn("Actions").setMaxWidth(160);
        table.setRowHeight(28);

        JScrollPane scroll = new JScrollPane(table);

        add(toolbar, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    /** Called when DB connection is established. */
    public void onConnected(DbConnection conn) {
        this.dbConnection = conn;
        this.accountService = new AccountDbService(conn);
        doSearch();
    }

    /** Called when disconnected. */
    public void onDisconnected() {
        this.dbConnection = null;
        this.accountService = null;
        accounts.clear();
        tableModel.fireTableDataChanged();
    }

    // ---- Actions ----

    public void doSearch() {
        if (accountService == null) return;
        String keyword = searchField.getText().trim();
        SwingWorker<List<UserAccount>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<UserAccount> doInBackground() throws Exception {
                return accountService.searchAccounts(keyword);
            }

            @Override
            protected void done() {
                try {
                    accounts = get();
                    tableModel.setData(accounts);
                } catch (Exception e) {
                    UiUtils.showError(owner, "Search failed: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void onAdd() {
        if (accountService == null) return;
        AccountEditorDialog dlg = new AccountEditorDialog(owner, null);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            UserAccount account = dlg.getAccount();
            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() throws Exception {
                    accountService.insertAccount(account);
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        doSearch();
                    } catch (Exception e) {
                        UiUtils.showError(owner, "Failed to add account: " + e.getMessage());
                    }
                }
            };
            worker.execute();
        }
    }

    public void onEdit(int row) {
        if (row < 0 || row >= accounts.size()) return;
        UserAccount account = accounts.get(row);
        AccountEditorDialog dlg = new AccountEditorDialog(owner, account);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() throws Exception {
                    accountService.updateAccount(dlg.getAccount());
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        doSearch();
                    } catch (Exception e) {
                        UiUtils.showError(owner, "Failed to update account: " + e.getMessage());
                    }
                }
            };
            worker.execute();
        }
    }

    public void onDelete(int row) {
        if (row < 0 || row >= accounts.size()) return;
        UserAccount account = accounts.get(row);
        if (!UiUtils.confirm(owner, "Delete account \"" + account.getName() + "\"?")) return;
        long id = account.getId();
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                accountService.deleteAccount(id);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    doSearch();
                } catch (Exception e) {
                    UiUtils.showError(owner, "Failed to delete account: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    // ---- Table model ----

    static class AccountTableModel extends AbstractTableModel {
        private static final String[] COLS = {"ID", "Account Name", "Password", "Email", "Points", "Status", "Actions"};
        private List<UserAccount> data;

        AccountTableModel(List<UserAccount> data) { this.data = data; }

        void setData(List<UserAccount> data) {
            this.data = data;
            fireTableDataChanged();
        }

        List<UserAccount> getData() { return data; }

        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return COLS.length; }
        @Override public String getColumnName(int col) { return COLS[col]; }
        @Override public boolean isCellEditable(int row, int col) { return col == 6; }

        @Override
        public Object getValueAt(int row, int col) {
            UserAccount a = data.get(row);
            return switch (col) {
                case 0 -> a.getId();
                case 1 -> a.getName();
                case 2 -> "••••••••";
                case 3 -> a.getEmail();
                case 4 -> a.getPoint();
                case 5 -> a.isLocked() ? "Locked" : "Normal";
                case 6 -> "Actions";
                default -> "";
            };
        }
    }

    // ---- Action button renderer ----

    private static class ActionButtonRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        ActionButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 4, 2));
            add(new JButton("Edit"));
            add(new JButton("Delete"));
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            setBackground(sel ? t.getSelectionBackground() : t.getBackground());
            return this;
        }
    }

    // ---- Action button editor ----

    private static class ActionButtonEditor extends AbstractCellEditor
            implements javax.swing.table.TableCellEditor {

        private final AccountListPanel panel;
        private final JPanel cellPanel;
        private final JButton editBtn;
        private final JButton deleteBtn;
        private int currentRow = -1;

        ActionButtonEditor(AccountListPanel panel) {
            this.panel = panel;
            cellPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 2));

            editBtn = new JButton("Edit");
            editBtn.addActionListener(e -> {
                fireEditingStopped();
                panel.onEdit(currentRow);
            });

            deleteBtn = new JButton("Delete");
            deleteBtn.addActionListener(e -> {
                fireEditingStopped();
                panel.onDelete(currentRow);
            });

            cellPanel.add(editBtn);
            cellPanel.add(deleteBtn);
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                      boolean isSelected, int row, int column) {
            currentRow = row;
            cellPanel.setBackground(table.getSelectionBackground());
            return cellPanel;
        }

        @Override
        public Object getCellEditorValue() { return "Actions"; }
    }
}
