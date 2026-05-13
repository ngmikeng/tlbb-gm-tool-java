package com.tlbbgmtool.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Utility helpers shared across all UI classes.
 */
public final class UiUtils {

    private UiUtils() {}

    /** Shows an error dialog parented to the given component. */
    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Shows an info dialog. */
    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Shows a Yes/No confirmation dialog.
     *
     * @return true if the user clicked Yes
     */
    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /**
     * Creates a labelled form row: returns a 2-element array [label, field].
     * Convenience for GridBagLayout forms.
     */
    public static JLabel createLabel(String text) {
        return new JLabel(text + ":");
    }

    /**
     * Adds a label + component pair to a GridBagLayout panel on the same row.
     *
     * @param panel  target panel (must use GridBagLayout)
     * @param label  text label
     * @param field  the input component
     * @param row    zero-based grid row
     */
    public static void addFormRow(JPanel panel, String label, JComponent field, int row) {
        GridBagConstraints lc = new GridBagConstraints();
        lc.gridx = 0;
        lc.gridy = row;
        lc.anchor = GridBagConstraints.EAST;
        lc.insets = new Insets(4, 8, 4, 4);
        panel.add(new JLabel(label + ":"), lc);

        GridBagConstraints fc = new GridBagConstraints();
        fc.gridx = 1;
        fc.gridy = row;
        fc.fill = GridBagConstraints.HORIZONTAL;
        fc.weightx = 1.0;
        fc.insets = new Insets(4, 0, 4, 8);
        panel.add(field, fc);
    }

    /**
     * Adds a wide component spanning both columns to a GridBagLayout panel.
     */
    public static void addWideRow(JPanel panel, JComponent comp, int row, int cols) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.gridwidth = cols;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        c.insets = new Insets(4, 8, 4, 8);
        panel.add(comp, c);
    }

    /**
     * Creates a standard integer-only document filter for JTextField.
     */
    public static void restrictToDigits(JTextField field) {
        ((javax.swing.text.AbstractDocument) field.getDocument())
                .setDocumentFilter(new javax.swing.text.DocumentFilter() {
                    @Override
                    public void insertString(FilterBypass fb, int offset, String string,
                                             javax.swing.text.AttributeSet attr)
                            throws javax.swing.text.BadLocationException {
                        if (string != null && string.matches("[0-9-]*")) super.insertString(fb, offset, string, attr);
                    }

                    @Override
                    public void replace(FilterBypass fb, int offset, int length, String text,
                                        javax.swing.text.AttributeSet attrs)
                            throws javax.swing.text.BadLocationException {
                        if (text != null && text.matches("[0-9-]*")) super.replace(fb, offset, length, text, attrs);
                    }
                });
    }
}
