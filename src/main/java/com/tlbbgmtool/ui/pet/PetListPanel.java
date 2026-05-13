package com.tlbbgmtool.ui.pet;

import com.tlbbgmtool.common.ServerType;
import com.tlbbgmtool.model.PetLog;
import com.tlbbgmtool.service.RoleDbService;
import com.tlbbgmtool.ui.UiUtils;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Pet list panel - shown in the "Pets" tab of RoleWindow.
 */
public class PetListPanel extends JPanel {

    private final Frame owner;
    private final long charGuid;
    private final RoleDbService roleService;
    private final ServerType serverType;

    private List<PetLog> pets = new ArrayList<>();
    private PetTableModel tableModel;
    private JTable table;

    public PetListPanel(Frame owner, long charGuid, RoleDbService roleService, ServerType serverType) {
        super(new BorderLayout());
        this.owner = owner;
        this.charGuid = charGuid;
        this.roleService = roleService;
        this.serverType = serverType;
        buildUi();
        loadData();
    }

    private void buildUi() {
        tableModel = new PetTableModel(pets);
        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumn("Actions").setCellRenderer(new ActionRenderer());
        table.getColumn("Actions").setCellEditor(new ActionEditor(this));
        table.getColumn("Actions").setMinWidth(170);
        table.getColumn("Actions").setMaxWidth(190);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void loadData() {
        SwingWorker<List<PetLog>, Void> w = new SwingWorker<>() {
            @Override protected List<PetLog> doInBackground() throws Exception {
                return roleService.loadPetList(charGuid);
            }
            @Override protected void done() {
                try {
                    pets = get();
                    tableModel.setData(pets);
                } catch (Exception e) {
                    UiUtils.showError(owner, "Load pets failed: " + e.getMessage());
                }
            }
        };
        w.execute();
    }

    public void onEdit(int row) {
        if (row < 0 || row >= pets.size()) return;
        PetLog pet = pets.get(row);
        PetEditorDialog dlg = new PetEditorDialog(owner, pet);
        dlg.setVisible(true);
        if (!dlg.isSaved()) return;
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception { roleService.savePet(pet); return null; }
            @Override protected void done() {
                try { get(); tableModel.fireTableRowsUpdated(row, row); }
                catch (Exception e) { UiUtils.showError(owner, "Save failed: " + e.getMessage()); }
            }
        };
        w.execute();
    }

    public void onDelete(int row) {
        if (row < 0 || row >= pets.size()) return;
        PetLog pet = pets.get(row);
        if (!UiUtils.confirm(owner, "Delete pet \"" + pet.getPetName() + "\" (ID: " + pet.getId() + ")?")) return;
        long id = pet.getId();
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception { roleService.deletePet(id); return null; }
            @Override protected void done() {
                try {
                    get();
                    pets.remove(row);
                    tableModel.fireTableRowsDeleted(row, row);
                } catch (Exception e) {
                    UiUtils.showError(owner, "Delete failed: " + e.getMessage());
                }
            }
        };
        w.execute();
    }

    // ---- Table model ----
    static class PetTableModel extends AbstractTableModel {
        private static final String[] COLS = {"ID", "Name", "Level", "Required Level", "Actions"};
        private List<PetLog> data;

        PetTableModel(List<PetLog> d) { this.data = d; }
        void setData(List<PetLog> d) { this.data = d; fireTableDataChanged(); }

        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return COLS.length; }
        @Override public String getColumnName(int c) { return COLS[c]; }
        @Override public boolean isCellEditable(int r, int c) { return c == 4; }

        @Override public Object getValueAt(int r, int c) {
            PetLog p = data.get(r);
            return switch (c) {
                case 0 -> p.getId();
                case 1 -> p.getPetName();
                case 2 -> p.getLevel();
                case 3 -> p.getNeedLevel();
                case 4 -> "Actions";
                default -> "";
            };
        }
    }

    private static class ActionRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        ActionRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 4, 2));
            add(new JButton("Edit Attributes")); add(new JButton("Delete"));
            setOpaque(true);
        }
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            setBackground(s ? t.getSelectionBackground() : t.getBackground()); return this;
        }
    }

    private static class ActionEditor extends AbstractCellEditor implements javax.swing.table.TableCellEditor {
        private final PetListPanel panel;
        private final JPanel cell;
        private int currentRow = -1;

        ActionEditor(PetListPanel panel) {
            this.panel = panel;
            cell = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 2));
            JButton editBtn = new JButton("Edit Attributes");
            editBtn.addActionListener(e -> { fireEditingStopped(); panel.onEdit(currentRow); });
            JButton delBtn = new JButton("Delete");
            delBtn.addActionListener(e -> { fireEditingStopped(); panel.onDelete(currentRow); });
            cell.add(editBtn); cell.add(delBtn);
        }

        @Override public Component getTableCellEditorComponent(JTable t, Object v, boolean s, int r, int c) {
            currentRow = r; cell.setBackground(t.getSelectionBackground()); return cell;
        }
        @Override public Object getCellEditorValue() { return "Actions"; }
    }
}
