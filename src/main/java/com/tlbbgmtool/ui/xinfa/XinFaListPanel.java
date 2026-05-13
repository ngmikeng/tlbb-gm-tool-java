package com.tlbbgmtool.ui.xinfa;

import com.tlbbgmtool.model.XinFaLog;
import com.tlbbgmtool.service.RoleDbService;
import com.tlbbgmtool.ui.UiUtils;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Inner Arts list panel - shown in the "Inner Arts" tab of RoleWindow.
 */
public class XinFaListPanel extends JPanel {

    private final Frame owner;
    private final long charGuid;
    private final RoleDbService roleService;

    private List<XinFaLog> xinFaList = new ArrayList<>();
    private XinFaTableModel tableModel;
    private JTable table;

    public XinFaListPanel(Frame owner, long charGuid, RoleDbService roleService) {
        super(new BorderLayout());
        this.owner = owner;
        this.charGuid = charGuid;
        this.roleService = roleService;
        buildUi();
        loadData();
    }

    private void buildUi() {
        tableModel = new XinFaTableModel(xinFaList);
        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumn("Actions").setCellRenderer(new ActionRenderer());
        table.getColumn("Actions").setCellEditor(new ActionEditor(this));
        table.getColumn("Actions").setMinWidth(90);
        table.getColumn("Actions").setMaxWidth(110);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void loadData() {
        SwingWorker<List<XinFaLog>, Void> w = new SwingWorker<>() {
            @Override protected List<XinFaLog> doInBackground() throws Exception {
                return roleService.loadXinFaList(charGuid);
            }
            @Override protected void done() {
                try {
                    xinFaList = get();
                    tableModel.setData(xinFaList);
                } catch (Exception e) {
                    UiUtils.showError(owner, "Load failed: " + e.getMessage());
                }
            }
        };
        w.execute();
    }

    public void onEdit(int row) {
        if (row < 0 || row >= xinFaList.size()) return;
        XinFaLog xf = xinFaList.get(row);
        XinFaEditorDialog dlg = new XinFaEditorDialog(owner, xf);
        dlg.setVisible(true);
        if (!dlg.isSaved()) return;
        int newLevel = dlg.getNewLevel();
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception {
                roleService.saveXinFaLevel(xf.getId(), newLevel);
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    xf.setXinFaLevel(newLevel);
                    tableModel.fireTableRowsUpdated(row, row);
                } catch (Exception e) {
                    UiUtils.showError(owner, "Save failed: " + e.getMessage());
                }
            }
        };
        w.execute();
    }

    // ---- Table model ----
    static class XinFaTableModel extends AbstractTableModel {
        private static final String[] COLS = {"ID", "Name", "Level", "Actions"};
        private List<XinFaLog> data;

        XinFaTableModel(List<XinFaLog> data) { this.data = data; }
        void setData(List<XinFaLog> d) { this.data = d; fireTableDataChanged(); }

        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return COLS.length; }
        @Override public String getColumnName(int c) { return COLS[c]; }
        @Override public boolean isCellEditable(int r, int c) { return c == 3; }

        @Override public Object getValueAt(int r, int c) {
            XinFaLog x = data.get(r);
            return switch (c) {
                case 0 -> x.getId();
                case 1 -> x.getXinFaName();
                case 2 -> x.getXinFaLevel();
                case 3 -> "Actions";
                default -> "";
            };
        }
    }

    private static class ActionRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        ActionRenderer() { setLayout(new FlowLayout(FlowLayout.CENTER, 4, 2)); add(new JButton("Edit")); setOpaque(true); }
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            setBackground(s ? t.getSelectionBackground() : t.getBackground()); return this;
        }
    }

    private static class ActionEditor extends AbstractCellEditor implements javax.swing.table.TableCellEditor {
        private final XinFaListPanel panel;
        private final JPanel cell;
        private int currentRow = -1;

        ActionEditor(XinFaListPanel panel) {
            this.panel = panel;
            cell = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 2));
            JButton editBtn = new JButton("Edit");
            editBtn.addActionListener(e -> { fireEditingStopped(); panel.onEdit(currentRow); });
            cell.add(editBtn);
        }

        @Override public Component getTableCellEditorComponent(JTable t, Object v, boolean s, int r, int c) {
            currentRow = r; cell.setBackground(t.getSelectionBackground()); return cell;
        }
        @Override public Object getCellEditorValue() { return "Actions"; }
    }
}
