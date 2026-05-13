package com.tlbbgmtool.ui.server;

import com.tlbbgmtool.common.ComboBoxNode;
import com.tlbbgmtool.common.ServerType;
import com.tlbbgmtool.model.GameServer;
import com.tlbbgmtool.ui.UiUtils;

import javax.swing.*;
import java.awt.*;
import java.io.File;

/**
 * Modal form for adding or editing a server connection.
 */
public class ServerEditorDialog extends JDialog {

    private final GameServer original;
    private GameServer result;

    private JTextField nameField;
    private JTextField hostField;
    private JTextField portField;
    private JTextField accountDbField;
    private JTextField gameDbField;
    private JTextField userField;
    private JPasswordField passwordField;
    private JCheckBox disableSslCheck;
    private JComboBox<ComboBoxNode<ServerType>> serverTypeCombo;
    private JTextField clientPathField;

    public ServerEditorDialog(Dialog owner, GameServer existing) {
        super(owner, existing == null ? "Add Server" : "Edit Server", true);
        this.original = existing;
        buildUi();
        if (existing != null) populate(existing);
        setSize(460, 360);
        setLocationRelativeTo(owner);
        setResizable(false);
    }

    @SuppressWarnings("unchecked")
    private void buildUi() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        nameField = new JTextField(20);
        hostField = new JTextField(20);
        portField = new JTextField("3306", 6);
        UiUtils.restrictToDigits(portField);
        accountDbField = new JTextField("web", 12);
        gameDbField = new JTextField("tlbbdb", 12);
        userField = new JTextField(12);
        passwordField = new JPasswordField(12);
        disableSslCheck = new JCheckBox("Disable SSL");
        disableSslCheck.setSelected(true);

        serverTypeCombo = new JComboBox<>();
        serverTypeCombo.addItem(new ComboBoxNode<>("Classic", ServerType.COMMON));
        serverTypeCombo.addItem(new ComboBoxNode<>("Legacy (HuaiJiu)", ServerType.HUAIJIU));

        clientPathField = new JTextField(20);
        JButton browseBtn = new JButton("Browse…");
        browseBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            if (!clientPathField.getText().isBlank()) {
                fc.setCurrentDirectory(new File(clientPathField.getText()));
            }
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                clientPathField.setText(fc.getSelectedFile().getAbsolutePath());
            }
        });

        int row = 0;
        UiUtils.addFormRow(form, "Name", nameField, row++);
        UiUtils.addFormRow(form, "Host", hostField, row++);
        UiUtils.addFormRow(form, "Port", portField, row++);
        UiUtils.addFormRow(form, "Account DB", accountDbField, row++);
        UiUtils.addFormRow(form, "Game DB", gameDbField, row++);
        UiUtils.addFormRow(form, "Username", userField, row++);
        UiUtils.addFormRow(form, "Password", passwordField, row++);

        // SSL + Server type on same row pair
        UiUtils.addFormRow(form, "SSL", disableSslCheck, row++);
        UiUtils.addFormRow(form, "Server Type", serverTypeCombo, row++);

        // Client path with browse button
        JPanel pathPanel = new JPanel(new BorderLayout(4, 0));
        pathPanel.add(clientPathField, BorderLayout.CENTER);
        pathPanel.add(browseBtn, BorderLayout.EAST);
        UiUtils.addFormRow(form, "Client Path", pathPanel, row++);

        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> onSave());
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        setLayout(new BorderLayout());
        add(new JScrollPane(form), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void populate(GameServer s) {
        nameField.setText(s.getServerName());
        hostField.setText(s.getDbHost());
        portField.setText(String.valueOf(s.getDbPort()));
        accountDbField.setText(s.getAccountDbName());
        gameDbField.setText(s.getGameDbName());
        userField.setText(s.getDbUser());
        passwordField.setText(s.getDbPassword());
        disableSslCheck.setSelected(s.isDisabledSsl());
        for (int i = 0; i < serverTypeCombo.getItemCount(); i++) {
            if (serverTypeCombo.getItemAt(i).getValue() == s.getServerType()) {
                serverTypeCombo.setSelectedIndex(i);
                break;
            }
        }
        clientPathField.setText(s.getClientPath());
    }

    @SuppressWarnings("unchecked")
    private void onSave() {
        String name = nameField.getText().trim();
        String host = hostField.getText().trim();
        if (name.isEmpty() || host.isEmpty()) {
            UiUtils.showError(this, "Name and Host are required.");
            return;
        }
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException e) {
            UiUtils.showError(this, "Port must be a valid number.");
            return;
        }

        GameServer s = new GameServer();
        s.setServerName(name);
        s.setDbHost(host);
        s.setDbPort(port);
        s.setAccountDbName(accountDbField.getText().trim());
        s.setGameDbName(gameDbField.getText().trim());
        s.setDbUser(userField.getText().trim());
        s.setDbPassword(new String(passwordField.getPassword()));
        s.setDisabledSsl(disableSslCheck.isSelected());
        ComboBoxNode<ServerType> selected = (ComboBoxNode<ServerType>) serverTypeCombo.getSelectedItem();
        s.setServerType(selected != null ? selected.getValue() : ServerType.COMMON);
        s.setClientPath(clientPathField.getText().trim());

        result = s;
        dispose();
    }

    /** Returns the saved server, or null if the dialog was cancelled. */
    public GameServer getResult() {
        return result;
    }
}
