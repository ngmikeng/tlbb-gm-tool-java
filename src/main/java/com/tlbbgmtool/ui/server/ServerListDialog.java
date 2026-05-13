package com.tlbbgmtool.ui.server;

import com.tlbbgmtool.model.GameServer;
import com.tlbbgmtool.service.ServerService;
import com.tlbbgmtool.ui.UiUtils;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Modal dialog for managing the server list.
 * Equivalent to C# ServerListWindow.
 */
public class ServerListDialog extends JDialog {

    private final List<GameServer> servers;
    private final String connectedServerName;

    private ServerTableModel tableModel;
    private JTable table;
    private JButton editButton;
    private JButton deleteButton;

    public ServerListDialog(Frame owner, List<GameServer> existingServers,
                            String connectedServerName) {
        super(owner, "Server List", true);
        this.servers = new ArrayList<>(existingServers);
        this.connectedServerName = connectedServerName;

        buildUi();
        setSize(450, 420);
        setLocationRelativeTo(owner);
        setResizable(false);
    }

    private void buildUi() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Server");
        addButton.addActionListener(e -> onAdd());
        top.add(addButton);

        tableModel = new ServerTableModel(servers);
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> updateButtonState());

        JScrollPane scroll = new JScrollPane(table);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        editButton = new JButton("Edit");
        editButton.setEnabled(false);
        editButton.addActionListener(e -> onEdit());

        deleteButton = new JButton("Delete");
        deleteButton.setEnabled(false);
        deleteButton.addActionListener(e -> onDelete());

        btnPanel.add(editButton);
        btnPanel.add(deleteButton);

        setLayout(new BorderLayout(0, 4));
        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        getRootPane().setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    }

    private void updateButtonState() {
        int row = table.getSelectedRow();
        if (row < 0) {
            editButton.setEnabled(false);
            deleteButton.setEnabled(false);
            return;
        }
        GameServer selected = servers.get(row);
        boolean isConnected = selected.getServerName() != null
                && selected.getServerName().equals(connectedServerName);
        editButton.setEnabled(!isConnected);
        deleteButton.setEnabled(!isConnected);
    }

    private void onAdd() {
        ServerEditorDialog dlg = new ServerEditorDialog(this, null);
        dlg.setVisible(true);
        GameServer result = dlg.getResult();
        if (result != null) {
            servers.add(result);
            tableModel.fireTableDataChanged();
            save();
        }
    }

    private void onEdit() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        GameServer original = servers.get(row);
        ServerEditorDialog dlg = new ServerEditorDialog(this, original);
        dlg.setVisible(true);
        GameServer result = dlg.getResult();
        if (result != null) {
            servers.set(row, result);
            tableModel.fireTableDataChanged();
            save();
        }
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        if (!UiUtils.confirm(this, "Delete server \"" + servers.get(row).getServerName() + "\"?")) return;
        servers.remove(row);
        tableModel.fireTableDataChanged();
        save();
    }

    private void save() {
        try {
            ServerService.saveServers(servers);
        } catch (Exception ex) {
            UiUtils.showError(this, "Failed to save server list: " + ex.getMessage());
        }
    }

    /** Returns the current (potentially modified) server list. */
    public List<GameServer> getServerList() {
        return servers;
    }

    // ---- Table model ----

    private static class ServerTableModel extends AbstractTableModel {
        private static final String[] COLUMNS = {"Name", "Host", "Type"};
        private final List<GameServer> data;

        ServerTableModel(List<GameServer> data) { this.data = data; }

        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return COLUMNS.length; }
        @Override public String getColumnName(int col) { return COLUMNS[col]; }

        @Override
        public Object getValueAt(int row, int col) {
            GameServer s = data.get(row);
            return switch (col) {
                case 0 -> s.getServerName();
                case 1 -> s.getDbHost() + ":" + s.getDbPort();
                case 2 -> s.getServerType().getDisplayName();
                default -> "";
            };
        }
    }
}
