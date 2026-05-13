package com.tlbbgmtool.ui.item;

import com.tlbbgmtool.common.ServerType;
import com.tlbbgmtool.model.BagType;
import com.tlbbgmtool.model.ItemLog;
import com.tlbbgmtool.service.RoleDbService;
import com.tlbbgmtool.ui.UiUtils;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Bag item list panel - shown in Items, Materials, and Quest Items tabs.
 * Phase 1: display + action button shells ("Not yet implemented").
 */
public class BagItemListPanel extends JPanel {

    private final Frame owner;
    private final long charGuid;
    private final BagType bagType;
    private final RoleDbService roleService;
    private final ServerType serverType;

    private final int posMin;
    private final int posMax;

    private List<ItemLog> items = new ArrayList<>();
    private ItemTableModel tableModel;
    private JTable table;

    public BagItemListPanel(Frame owner, long charGuid, BagType bagType,
                            RoleDbService roleService, ServerType serverType) {
        super(new BorderLayout(0, 4));
        this.owner = owner;
        this.charGuid = charGuid;
        this.bagType = bagType;
        this.roleService = roleService;
        this.serverType = serverType;

        boolean isHuaiJiu = serverType == ServerType.HUAIJIU;
        posMin = switch (bagType) {
            case ITEM_BAG      -> 0;
            case MATERIAL_BAG  -> isHuaiJiu ? 100 : 30;
            case TASK_BAG      -> isHuaiJiu ? 140 : 60;
        };
        posMax = switch (bagType) {
            case ITEM_BAG      -> isHuaiJiu ? 99 : 29;
            case MATERIAL_BAG  -> isHuaiJiu ? 139 : 59;
            case TASK_BAG      -> isHuaiJiu ? 169 : 89;
        };

        buildUi();
        loadData();
    }

    private void buildUi() {
        // Optional toolbar for ITEM_BAG
        if (bagType == BagType.ITEM_BAG) {
            JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
            JButton issueEquip = new JButton("Issue Equipment");
            JButton issueGem   = new JButton("Issue Gem");
            JButton issueItem  = new JButton("Issue Item");
            issueEquip.addActionListener(e -> UiUtils.showInfo(owner, "Not yet implemented."));
            issueGem.addActionListener(e -> UiUtils.showInfo(owner, "Not yet implemented."));
            issueItem.addActionListener(e -> UiUtils.showInfo(owner, "Not yet implemented."));
            toolbar.add(issueEquip); toolbar.add(issueGem); toolbar.add(issueItem);
            add(toolbar, BorderLayout.NORTH);
        }

        tableModel = new ItemTableModel(items);
        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumn("Actions").setCellRenderer(new ActionRenderer());
        table.getColumn("Actions").setCellEditor(new ActionEditor(this));
        table.getColumn("Actions").setMinWidth(200);
        table.getColumn("Actions").setMaxWidth(230);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void loadData() {
        SwingWorker<List<ItemLog>, Void> w = new SwingWorker<>() {
            @Override protected List<ItemLog> doInBackground() throws Exception {
                return roleService.loadItems(charGuid, posMin, posMax);
            }
            @Override protected void done() {
                try {
                    items = get();
                    tableModel.setData(items);
                } catch (Exception e) {
                    UiUtils.showError(owner, "Load items failed: " + e.getMessage());
                }
            }
        };
        w.execute();
    }

    public void onEdit(int row) {
        UiUtils.showInfo(owner, "Item editing is not yet implemented (Phase 2).");
    }

    public void onCopy(int row) {
        UiUtils.showInfo(owner, "Item copy is not yet implemented (Phase 2).");
    }

    public void onDelete(int row) {
        UiUtils.showInfo(owner, "Item delete is not yet implemented (Phase 2).");
    }

    // ---- Table model ----
    static class ItemTableModel extends AbstractTableModel {
        private static final String[] COLS = {"Slot", "Item ID", "Name", "Level", "Count", "Actions"};
        private List<ItemLog> data;

        ItemTableModel(List<ItemLog> d) { this.data = d; }
        void setData(List<ItemLog> d) { this.data = d; fireTableDataChanged(); }

        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return COLS.length; }
        @Override public String getColumnName(int c) { return COLS[c]; }
        @Override public boolean isCellEditable(int r, int c) { return c == 5; }

        @Override public Object getValueAt(int r, int c) {
            ItemLog it = data.get(r);
            return switch (c) {
                case 0 -> it.getPos();
                case 1 -> it.getItemBaseId();
                case 2 -> it.getItemName();
                case 3 -> it.getItemLevel();
                case 4 -> it.getItemCount();
                case 5 -> "Actions";
                default -> "";
            };
        }
    }

    private static class ActionRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        ActionRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 4, 2));
            add(new JButton("Edit")); add(new JButton("Copy")); add(new JButton("Delete"));
            setOpaque(true);
        }
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            setBackground(s ? t.getSelectionBackground() : t.getBackground()); return this;
        }
    }

    private static class ActionEditor extends AbstractCellEditor implements javax.swing.table.TableCellEditor {
        private final BagItemListPanel panel;
        private final JPanel cell;
        private int currentRow = -1;

        ActionEditor(BagItemListPanel panel) {
            this.panel = panel;
            cell = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 2));
            JButton editBtn = new JButton("Edit");
            editBtn.addActionListener(e -> { fireEditingStopped(); panel.onEdit(currentRow); });
            JButton copyBtn = new JButton("Copy");
            copyBtn.addActionListener(e -> { fireEditingStopped(); panel.onCopy(currentRow); });
            JButton delBtn = new JButton("Delete");
            delBtn.addActionListener(e -> { fireEditingStopped(); panel.onDelete(currentRow); });
            cell.add(editBtn); cell.add(copyBtn); cell.add(delBtn);
        }

        @Override public Component getTableCellEditorComponent(JTable t, Object v, boolean s, int r, int c) {
            currentRow = r; cell.setBackground(t.getSelectionBackground()); return cell;
        }
        @Override public Object getCellEditorValue() { return "Actions"; }
    }
}
