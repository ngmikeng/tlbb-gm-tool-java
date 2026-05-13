package com.tlbbgmtool;

import com.formdev.flatlaf.FlatLightLaf;
import com.tlbbgmtool.ui.MainFrame;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        // Install FlatLaf Look & Feel before any Swing components are created
        FlatLightLaf.setup();

        // All Swing work must happen on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
