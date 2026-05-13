package com.tlbbgmtool.ui.account;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.math.BigInteger;
import java.security.MessageDigest;

/**
 * Utility dialog that computes an MD5 hash of the entered plaintext.
 * Equivalent to C# HashToolWindow.
 */
public class HashToolDialog extends JDialog {

    private JTextField plaintextField;
    private JTextField hashField;
    private String chosenHash;

    public HashToolDialog(Dialog owner) {
        super(owner, "Password Hasher", true);
        buildUi();
        setSize(360, 150);
        setLocationRelativeTo(owner);
        setResizable(false);
    }

    private void buildUi() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        plaintextField = new JTextField(22);
        hashField = new JTextField(22);
        hashField.setEditable(false);

        // Live update
        plaintextField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { update(); }
            @Override public void removeUpdate(DocumentEvent e) { update(); }
            @Override public void changedUpdate(DocumentEvent e) { update(); }
            private void update() {
                String text = plaintextField.getText();
                hashField.setText(text.isEmpty() ? "" : md5(text));
            }
        });

        int row = 0;
        GridBagConstraints lc = new GridBagConstraints();
        lc.gridx = 0; lc.anchor = GridBagConstraints.EAST; lc.insets = new Insets(4, 4, 4, 4);
        GridBagConstraints fc = new GridBagConstraints();
        fc.gridx = 1; fc.fill = GridBagConstraints.HORIZONTAL; fc.weightx = 1; fc.insets = new Insets(4, 0, 4, 4);

        lc.gridy = row; fc.gridy = row++;
        form.add(new JLabel("Plaintext:"), lc);
        form.add(plaintextField, fc);

        lc.gridy = row; fc.gridy = row++;
        form.add(new JLabel("Hash (MD5):"), lc);
        form.add(hashField, fc);

        JButton useBtn = new JButton("Use this hash");
        useBtn.addActionListener(e -> {
            chosenHash = hashField.getText();
            dispose();
        });
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(useBtn);
        btnPanel.add(cancelBtn);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    /** Returns the chosen hash, or null if the dialog was cancelled. */
    public String getHash() { return chosenHash; }

    private static String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            BigInteger bigInt = new BigInteger(1, digest);
            return String.format("%032x", bigInt);
        } catch (Exception e) {
            return "";
        }
    }
}
