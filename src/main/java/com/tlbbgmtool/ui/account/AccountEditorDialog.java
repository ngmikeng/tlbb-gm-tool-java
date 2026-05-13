package com.tlbbgmtool.ui.account;

import com.tlbbgmtool.model.UserAccount;
import com.tlbbgmtool.ui.UiUtils;

import javax.swing.*;
import java.awt.*;

/**
 * Modal form for adding or editing a user account.
 * Equivalent to C# AccountEditorWindow.
 */
public class AccountEditorDialog extends JDialog {

    private final UserAccount original;
    private UserAccount result;
    private boolean saved = false;

    private JTextField idField;
    private JTextField nameField;
    private JTextField passwordField;
    private JTextField questionField;
    private JTextField answerField;
    private JTextField emailField;
    private JTextField pointField;
    private JComboBox<String> statusCombo;

    public AccountEditorDialog(Frame owner, UserAccount existing) {
        super(owner, existing == null ? "Add New Account" : "Edit Account", true);
        this.original = existing;
        buildUi();
        if (existing != null) populate(existing);
        setSize(420, 330);
        setLocationRelativeTo(owner);
        setResizable(false);
    }

    private void buildUi() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        idField = new JTextField(10);
        idField.setEditable(false);
        idField.setText("(auto)");

        nameField = new JTextField(18);
        passwordField = new JTextField(18);
        questionField = new JTextField(18);
        answerField = new JTextField(18);
        emailField = new JTextField(18);
        pointField = new JTextField("0", 10);
        UiUtils.restrictToDigits(pointField);

        statusCombo = new JComboBox<>(new String[]{"Normal", "Locked"});

        // Password hasher button
        JPanel pwPanel = new JPanel(new BorderLayout(4, 0));
        pwPanel.add(passwordField, BorderLayout.CENTER);
        JButton hashBtn = new JButton("Password Hasher");
        hashBtn.addActionListener(e -> {
            HashToolDialog dlg = new HashToolDialog(this);
            dlg.setVisible(true);
            String hash = dlg.getHash();
            if (hash != null) passwordField.setText(hash);
        });
        pwPanel.add(hashBtn, BorderLayout.EAST);

        int row = 0;
        UiUtils.addFormRow(form, "ID", idField, row++);
        UiUtils.addFormRow(form, "Account Name", nameField, row++);
        UiUtils.addFormRow(form, "Password", pwPanel, row++);
        UiUtils.addFormRow(form, "Security Question", questionField, row++);
        UiUtils.addFormRow(form, "Security Answer", answerField, row++);
        UiUtils.addFormRow(form, "Email", emailField, row++);
        UiUtils.addFormRow(form, "Points", pointField, row++);
        UiUtils.addFormRow(form, "Status", statusCombo, row++);

        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> onSave());
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void populate(UserAccount a) {
        idField.setText(String.valueOf(a.getId()));
        nameField.setText(a.getName());
        passwordField.setText(a.getPassword());
        questionField.setText(a.getQuestion() != null ? a.getQuestion() : "");
        answerField.setText(a.getAnswer() != null ? a.getAnswer() : "");
        emailField.setText(a.getEmail() != null ? a.getEmail() : "");
        pointField.setText(String.valueOf(a.getPoint()));
        statusCombo.setSelectedIndex(a.isLocked() ? 1 : 0);
    }

    private void onSave() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            UiUtils.showError(this, "Account name is required.");
            return;
        }
        int points;
        try {
            points = Integer.parseInt(pointField.getText().trim());
        } catch (NumberFormatException e) {
            UiUtils.showError(this, "Points must be a valid number.");
            return;
        }

        UserAccount a = new UserAccount();
        if (original != null) a.setId(original.getId());
        a.setName(name);
        a.setPassword(passwordField.getText());
        a.setQuestion(questionField.getText().trim());
        a.setAnswer(answerField.getText().trim());
        a.setEmail(emailField.getText().trim());
        a.setPoint(points);
        a.setLocked(statusCombo.getSelectedIndex() == 1);

        result = a;
        saved = true;
        dispose();
    }

    public boolean isSaved() { return saved; }
    public UserAccount getAccount() { return result; }
}
