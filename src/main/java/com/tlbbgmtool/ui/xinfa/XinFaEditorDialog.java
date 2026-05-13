package com.tlbbgmtool.ui.xinfa;

import com.tlbbgmtool.model.XinFaLog;
import com.tlbbgmtool.ui.UiUtils;

import javax.swing.*;
import java.awt.*;

/**
 * Edit a single Inner Art level.
 * Equivalent to C# XinFaEditorWindow (~290×160).
 */
public class XinFaEditorDialog extends JDialog {

    private boolean saved = false;
    private int newLevel = 0;
    private JTextField levelField;

    public XinFaEditorDialog(Frame owner, XinFaLog xf) {
        super(owner, "Edit Inner Art Level", true);
        setSize(290, 160);
        setLocationRelativeTo(owner);
        setResizable(false);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 12, 6, 12));

        levelField = new JTextField(8);
        UiUtils.restrictToDigits(levelField);
        levelField.setText(String.valueOf(xf.getXinFaLevel()));

        UiUtils.addFormRow(form, "ID:", new JLabel(String.valueOf(xf.getId())), 0);
        UiUtils.addFormRow(form, "Name:", new JLabel(xf.getXinFaName()), 1);
        UiUtils.addFormRow(form, "Level:", levelField, 2);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        saveBtn.addActionListener(e -> onSave());
        cancelBtn.addActionListener(e -> dispose());
        btnPanel.add(saveBtn); btnPanel.add(cancelBtn);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void onSave() {
        try {
            newLevel = Integer.parseInt(levelField.getText().trim());
        } catch (NumberFormatException ex) {
            UiUtils.showError(this, "Invalid level value.");
            return;
        }
        saved = true;
        dispose();
    }

    public boolean isSaved() { return saved; }
    public int getNewLevel() { return newLevel; }
}
