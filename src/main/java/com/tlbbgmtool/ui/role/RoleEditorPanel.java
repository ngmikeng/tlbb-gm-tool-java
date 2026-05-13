package com.tlbbgmtool.ui.role;

import com.tlbbgmtool.common.ComboBoxNode;
import com.tlbbgmtool.common.SharedData;
import com.tlbbgmtool.model.Role;
import com.tlbbgmtool.service.RoleDbService;
import com.tlbbgmtool.ui.UiUtils;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

/**
 * Character stats editor panel.
 * Equivalent to C# RoleEditorPage - 6-column, 11-row grid.
 */
public class RoleEditorPanel extends JPanel {

    private final Role role;
    private final RoleDbService roleService;

    // Column 1–2
    private JTextField charIdField, accNameField, charNameField, titleField;
    private JComboBox<ComboBoxNode<Integer>> menpaiCombo;
    private JTextField levelField, hpField, mpField, expField, sceneField, xPosField, zPosField;

    // Column 3–4
    private JTextField strField, sprField, conField, iprField, dexField, pointsField;
    private JTextField energyField, energyMaxField, vigorField, maxVigorField, pkValueField;

    // Column 5–6
    private JTextField vMoneyField, bankMoneyField, yuanBaoField, zengDianField, menpaiPointField;

    public RoleEditorPanel(Role role, RoleDbService roleService) {
        super(new BorderLayout());
        this.role = role;
        this.roleService = roleService;
        buildUi();
        populate();
    }

    private void buildUi() {
        // Main form with GridBagLayout in 6 columns
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        charIdField = readOnly(new JTextField(10));
        accNameField = readOnly(new JTextField(14));
        charNameField = new JTextField(14);
        titleField = new JTextField(14);
        menpaiCombo = buildMenpaiCombo();
        levelField = numericField(6);
        hpField = numericField(8);
        mpField = numericField(8);
        expField = numericField(12);
        sceneField = numericField(6);
        xPosField = numericField(6);
        zPosField = numericField(6);

        strField = numericField(6); sprField = numericField(6);
        conField = numericField(6); iprField = numericField(6); dexField = numericField(6);
        pointsField = numericField(6);
        energyField = numericField(8); energyMaxField = numericField(8);
        vigorField = numericField(8); maxVigorField = numericField(8);
        pkValueField = numericField(8);

        vMoneyField = numericField(10); bankMoneyField = numericField(10);
        yuanBaoField = numericField(8); zengDianField = numericField(8);
        menpaiPointField = numericField(8);

        // Go Home button resets scene to a safe default
        JButton goHomeBtn = new JButton("Go Home");
        goHomeBtn.addActionListener(e -> {
            sceneField.setText("210");
            xPosField.setText("0");
            zPosField.setText("0");
        });

        // Layout: 3 logical columns, each 2 grid columns wide
        // Column A (col 0-1): Char ID, Account, CharName, Title, Faction, Level, HP, MP, EXP, Scene+GoHome, X+Z
        // Column B (col 2-3): STR, SPR, CON, IPR, DEX, Free Points, Energy, MaxEnergy, Vigor, MaxVigor, PKValue
        // Column C (col 4-5): Gold, BankGold, YuanBao, GiftPts, SectPts, [Save btn]

        int row = 0;
        addRow(form, row++, "Char ID:", charIdField, "Strength:", strField, "Gold:", vMoneyField);
        addRow(form, row++, "Account:", accNameField, "Spirit:", sprField, "Bank Gold:", bankMoneyField);
        addRow(form, row++, "Name:", charNameField, "Constitution:", conField, "Yuan Bao:", yuanBaoField);
        addRow(form, row++, "Title:", titleField, "Will:", iprField, "Gift Points:", zengDianField);
        addRow(form, row++, "Faction:", menpaiCombo, "Agility:", dexField, "Sect Points:", menpaiPointField);
        addRow(form, row++, "Level:", levelField, "Free Points:", pointsField, "", null);
        addRow(form, row++, "Current HP:", hpField, "Energy:", energyField, "", null);
        addRow(form, row++, "Current MP:", mpField, "Max Energy:", energyMaxField, "", null);
        addRow(form, row++, "EXP:", expField, "Vigor:", vigorField, "", null);

        // Scene row with Go Home button
        JPanel scenePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        scenePanel.add(sceneField);
        scenePanel.add(goHomeBtn);
        addRow(form, row++, "Scene ID:", scenePanel, "Max Vigor:", maxVigorField, "", null);

        // Position row
        JPanel posPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        posPanel.add(new JLabel("X:"));
        posPanel.add(xPosField);
        posPanel.add(new JLabel("Z:"));
        posPanel.add(zPosField);
        addRow(form, row++, "Position:", posPanel, "PK Value:", pkValueField, "", null);

        // Save button
        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> doSave());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(saveBtn);

        add(form, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void addRow(JPanel panel, int row,
                        String label1, Component comp1,
                        String label2, Component comp2,
                        String label3, Component comp3) {
        Insets ins = new Insets(3, 6, 3, 4);

        addCell(panel, new JLabel(label1), 0, row, GridBagConstraints.EAST, false, ins);
        if (comp1 != null) addCell(panel, comp1, 1, row, GridBagConstraints.WEST, true, ins);

        addCell(panel, new JLabel(label2), 2, row, GridBagConstraints.EAST, false, ins);
        if (comp2 != null) addCell(panel, comp2, 3, row, GridBagConstraints.WEST, true, ins);

        addCell(panel, new JLabel(label3), 4, row, GridBagConstraints.EAST, false, ins);
        if (comp3 != null) addCell(panel, comp3, 5, row, GridBagConstraints.WEST, true, ins);
    }

    private void addCell(JPanel panel, Component c, int col, int row, int anchor,
                         boolean fill, Insets ins) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = col; gc.gridy = row;
        gc.anchor = anchor;
        gc.fill = fill ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
        gc.weightx = fill ? 0.2 : 0;
        gc.insets = ins;
        panel.add(c, gc);
    }

    private JComboBox<ComboBoxNode<Integer>> buildMenpaiCombo() {
        JComboBox<ComboBoxNode<Integer>> combo = new JComboBox<>();
        for (Map.Entry<Integer, String> e : SharedData.menpaiMap.entrySet()) {
            combo.addItem(new ComboBoxNode<>(e.getValue(), e.getKey()));
        }
        return combo;
    }

    private void populate() {
        charIdField.setText(String.valueOf(role.getCharGuid()));
        accNameField.setText(role.getAccName());
        charNameField.setText(role.getCharName());
        titleField.setText(role.getTitle() != null ? role.getTitle() : "");
        // Select faction
        for (int i = 0; i < menpaiCombo.getItemCount(); i++) {
            if (menpaiCombo.getItemAt(i).getValue() == role.getMenpai()) {
                menpaiCombo.setSelectedIndex(i);
                break;
            }
        }
        levelField.setText(String.valueOf(role.getLevel()));
        hpField.setText(String.valueOf(role.getHp()));
        mpField.setText(String.valueOf(role.getMp()));
        expField.setText(String.valueOf(role.getExp()));
        sceneField.setText(String.valueOf(role.getScene()));
        xPosField.setText(String.valueOf(role.getXPos()));
        zPosField.setText(String.valueOf(role.getZPos()));
        strField.setText(String.valueOf(role.getStr()));
        sprField.setText(String.valueOf(role.getSpr()));
        conField.setText(String.valueOf(role.getCon()));
        iprField.setText(String.valueOf(role.getIpr()));
        dexField.setText(String.valueOf(role.getDex()));
        pointsField.setText(String.valueOf(role.getPoints()));
        energyField.setText(String.valueOf(role.getEnegry()));
        energyMaxField.setText(String.valueOf(role.getEnergyMax()));
        vigorField.setText(String.valueOf(role.getVigor()));
        maxVigorField.setText(String.valueOf(role.getMaxVigor()));
        pkValueField.setText(String.valueOf(role.getPkValue()));
        vMoneyField.setText(String.valueOf(role.getVMoney()));
        bankMoneyField.setText(String.valueOf(role.getBankMoney()));
        yuanBaoField.setText(String.valueOf(role.getYuanBao()));
        zengDianField.setText(String.valueOf(role.getZengDian()));
        menpaiPointField.setText(String.valueOf(role.getMenpaiPoint()));
    }

    @SuppressWarnings("unchecked")
    private void doSave() {
        try {
            role.setCharName(charNameField.getText().trim());
            role.setTitle(titleField.getText().trim());
            ComboBoxNode<Integer> sel = (ComboBoxNode<Integer>) menpaiCombo.getSelectedItem();
            role.setMenpai(sel != null ? sel.getValue() : 0);
            role.setLevel(Integer.parseInt(levelField.getText().trim()));
            role.setHp(Integer.parseInt(hpField.getText().trim()));
            role.setMp(Integer.parseInt(mpField.getText().trim()));
            role.setExp(Long.parseLong(expField.getText().trim()));
            role.setScene(Integer.parseInt(sceneField.getText().trim()));
            role.setXPos(Integer.parseInt(xPosField.getText().trim()));
            role.setZPos(Integer.parseInt(zPosField.getText().trim()));
            role.setStr(Integer.parseInt(strField.getText().trim()));
            role.setSpr(Integer.parseInt(sprField.getText().trim()));
            role.setCon(Integer.parseInt(conField.getText().trim()));
            role.setIpr(Integer.parseInt(iprField.getText().trim()));
            role.setDex(Integer.parseInt(dexField.getText().trim()));
            role.setPoints(Integer.parseInt(pointsField.getText().trim()));
            role.setEnegry(Integer.parseInt(energyField.getText().trim()));
            role.setEnergyMax(Integer.parseInt(energyMaxField.getText().trim()));
            role.setVigor(Integer.parseInt(vigorField.getText().trim()));
            role.setMaxVigor(Integer.parseInt(maxVigorField.getText().trim()));
            role.setPkValue(Integer.parseInt(pkValueField.getText().trim()));
            role.setVMoney(Long.parseLong(vMoneyField.getText().trim()));
            role.setBankMoney(Long.parseLong(bankMoneyField.getText().trim()));
            role.setYuanBao(Integer.parseInt(yuanBaoField.getText().trim()));
            role.setZengDian(Integer.parseInt(zengDianField.getText().trim()));
            role.setMenpaiPoint(Integer.parseInt(menpaiPointField.getText().trim()));
        } catch (NumberFormatException ex) {
            UiUtils.showError(this, "Invalid numeric value: " + ex.getMessage());
            return;
        }

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception { roleService.saveRole(role); return null; }
            @Override protected void done() {
                try { get(); UiUtils.showInfo(RoleEditorPanel.this, "Character saved successfully."); }
                catch (Exception e) { UiUtils.showError(RoleEditorPanel.this, "Save failed: " + e.getMessage()); }
            }
        };
        worker.execute();
    }

    private JTextField readOnly(JTextField f) { f.setEditable(false); return f; }

    private JTextField numericField(int cols) {
        JTextField f = new JTextField(cols);
        UiUtils.restrictToDigits(f);
        return f;
    }
}
