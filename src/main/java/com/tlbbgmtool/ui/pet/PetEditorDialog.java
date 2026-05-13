package com.tlbbgmtool.ui.pet;

import com.tlbbgmtool.model.PetLog;
import com.tlbbgmtool.ui.UiUtils;

import javax.swing.*;
import java.awt.*;

/**
 * Pet attributes editor dialog - 530×450.
 * Equivalent to C# PetEditorWindow.
 */
public class PetEditorDialog extends JDialog {

    private boolean saved = false;
    private final PetLog pet;

    private JTextField petNameField, levelField, needLevelField, aiTypeField, petTypeField;
    private JTextField lifeField, generaField, enjoyField, savvyField, genguField, growRateField, repointField, expField;
    private JTextField strField, sprField, conField, iprField, dexField;
    private JTextField strAptField, sprAptField, conAptField, iprAptField, dexAptField;

    public PetEditorDialog(Frame owner, PetLog pet) {
        super(owner, "Edit " + pet.getPetName() + " (ID: " + pet.getId() + ")", true);
        this.pet = pet;
        setSize(530, 450);
        setLocationRelativeTo(owner);
        setResizable(false);
        buildUi();
        populate();
    }

    private void buildUi() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 6, 10));

        petNameField = new JTextField(14);
        levelField = numField(6); needLevelField = numField(6);
        aiTypeField = numField(6); petTypeField = numField(6);
        lifeField = numField(8); generaField = numField(8);
        enjoyField = numField(8); savvyField = numField(8);
        genguField = numField(8); growRateField = numField(8);
        repointField = numField(6); expField = numField(12);

        strField = numField(6); sprField = numField(6); conField = numField(6);
        iprField = numField(6); dexField = numField(6);
        strAptField = numField(6); sprAptField = numField(6); conAptField = numField(6);
        iprAptField = numField(6); dexAptField = numField(6);

        // 4-column layout: label1, field1, label2, field2
        int row = 0;
        row = addRow(form, row, "ID:", new JLabel(String.valueOf(pet.getId())), "Name:", petNameField);
        row = addRow(form, row, "Level:", levelField, "Required Level:", needLevelField);
        row = addRow(form, row, "AI Type:", aiTypeField, "Pet Type:", petTypeField);
        row = addRow(form, row, "Life:", lifeField, "Genera:", generaField);
        row = addRow(form, row, "Enjoy:", enjoyField, "Savvy:", savvyField);
        row = addRow(form, row, "Gengu:", genguField, "Grow Rate:", growRateField);
        row = addRow(form, row, "Repoint:", repointField, "EXP:", expField);

        // Separator label
        GridBagConstraints sep = new GridBagConstraints();
        sep.gridx = 0; sep.gridy = row++; sep.gridwidth = 4;
        sep.anchor = GridBagConstraints.WEST; sep.insets = new Insets(6, 0, 2, 0);
        form.add(new JLabel("- Base Stats / Aptitudes -"), sep);

        row = addRow(form, row, "STR:", strField, "STR Apt:", strAptField);
        row = addRow(form, row, "SPR:", sprField, "SPR Apt:", sprAptField);
        row = addRow(form, row, "CON:", conField, "CON Apt:", conAptField);
        row = addRow(form, row, "IPR:", iprField, "IPR Apt:", iprAptField);
        addRow(form, row, "DEX:", dexField, "DEX Apt:", dexAptField);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        saveBtn.addActionListener(e -> onSave());
        cancelBtn.addActionListener(e -> dispose());
        btnPanel.add(saveBtn); btnPanel.add(cancelBtn);

        setLayout(new BorderLayout());
        add(new JScrollPane(form), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private int addRow(JPanel panel, int row, String lbl1, Component c1, String lbl2, Component c2) {
        Insets ins = new Insets(3, 6, 3, 4);
        addCell(panel, new JLabel(lbl1), 0, row, false, ins);
        addCell(panel, c1, 1, row, true, ins);
        addCell(panel, new JLabel(lbl2), 2, row, false, ins);
        addCell(panel, c2, 3, row, true, ins);
        return row + 1;
    }

    private void addCell(JPanel p, Component c, int col, int row, boolean fill, Insets ins) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = col; gc.gridy = row;
        gc.anchor = fill ? GridBagConstraints.WEST : GridBagConstraints.EAST;
        gc.fill = fill ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
        gc.weightx = fill ? 0.3 : 0;
        gc.insets = ins;
        p.add(c, gc);
    }

    private void populate() {
        petNameField.setText(pet.getPetName());
        levelField.setText(String.valueOf(pet.getLevel()));
        needLevelField.setText(String.valueOf(pet.getNeedLevel()));
        aiTypeField.setText(String.valueOf(pet.getAiType()));
        petTypeField.setText(String.valueOf(pet.getPetType()));
        lifeField.setText(String.valueOf(pet.getLife()));
        generaField.setText(String.valueOf(pet.getGenera()));
        enjoyField.setText(String.valueOf(pet.getEnjoy()));
        savvyField.setText(String.valueOf(pet.getSavvy()));
        genguField.setText(String.valueOf(pet.getGengu()));
        growRateField.setText(String.valueOf(pet.getGrowRate()));
        repointField.setText(String.valueOf(pet.getRepoint()));
        expField.setText(String.valueOf(pet.getExp()));
        strField.setText(String.valueOf(pet.getStr()));
        sprField.setText(String.valueOf(pet.getSpr()));
        conField.setText(String.valueOf(pet.getCon()));
        iprField.setText(String.valueOf(pet.getIpr()));
        dexField.setText(String.valueOf(pet.getDex()));
        strAptField.setText(String.valueOf(pet.getStrApt()));
        sprAptField.setText(String.valueOf(pet.getSprApt()));
        conAptField.setText(String.valueOf(pet.getConApt()));
        iprAptField.setText(String.valueOf(pet.getIprApt()));
        dexAptField.setText(String.valueOf(pet.getDexApt()));
    }

    private void onSave() {
        try {
            pet.setPetName(petNameField.getText().trim());
            pet.setLevel(Integer.parseInt(levelField.getText().trim()));
            pet.setNeedLevel(Integer.parseInt(needLevelField.getText().trim()));
            pet.setAiType(Integer.parseInt(aiTypeField.getText().trim()));
            pet.setPetType(Integer.parseInt(petTypeField.getText().trim()));
            pet.setLife(Integer.parseInt(lifeField.getText().trim()));
            pet.setGenera(Integer.parseInt(generaField.getText().trim()));
            pet.setEnjoy(Integer.parseInt(enjoyField.getText().trim()));
            pet.setSavvy(Integer.parseInt(savvyField.getText().trim()));
            pet.setGengu(Integer.parseInt(genguField.getText().trim()));
            pet.setGrowRate(Integer.parseInt(growRateField.getText().trim()));
            pet.setRepoint(Integer.parseInt(repointField.getText().trim()));
            pet.setExp(Long.parseLong(expField.getText().trim()));
            pet.setStr(Integer.parseInt(strField.getText().trim()));
            pet.setSpr(Integer.parseInt(sprField.getText().trim()));
            pet.setCon(Integer.parseInt(conField.getText().trim()));
            pet.setIpr(Integer.parseInt(iprField.getText().trim()));
            pet.setDex(Integer.parseInt(dexField.getText().trim()));
            pet.setStrApt(Integer.parseInt(strAptField.getText().trim()));
            pet.setSprApt(Integer.parseInt(sprAptField.getText().trim()));
            pet.setConApt(Integer.parseInt(conAptField.getText().trim()));
            pet.setIprApt(Integer.parseInt(iprAptField.getText().trim()));
            pet.setDexApt(Integer.parseInt(dexAptField.getText().trim()));
        } catch (NumberFormatException ex) {
            UiUtils.showError(this, "Invalid value: " + ex.getMessage());
            return;
        }
        saved = true;
        dispose();
    }

    private JTextField numField(int cols) {
        JTextField f = new JTextField(cols);
        UiUtils.restrictToDigits(f);
        return f;
    }

    public boolean isSaved() { return saved; }
}
