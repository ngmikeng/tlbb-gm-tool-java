package com.tlbbgmtool.ui.about;

import com.tlbbgmtool.ui.UiUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URI;

/**
 * About dialog - ~640×394.
 * Equivalent to C# AboutWindow.
 */
public class AboutDialog extends JDialog {

    private static final String GITHUB_URL = "https://github.com/";
    private static final String VERSION = "1.0.0";

    public AboutDialog(Frame owner) {
        super(owner, "About This Program", true);
        setSize(640, 394);
        setLocationRelativeTo(owner);
        setResizable(false);
        buildUi();
    }

    private void buildUi() {
        JPanel main = new JPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        // Title
        JLabel title = new JLabel("TlbbGmTool - Game Master Tool");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        main.add(title);
        main.add(Box.createVerticalStrut(4));

        // Version + runtime
        String runtime = "Java " + System.getProperty("java.version")
                + " | OS: " + System.getProperty("os.name");
        JLabel info = new JLabel("Version: " + VERSION + "   |   " + runtime);
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        main.add(info);
        main.add(Box.createVerticalStrut(8));

        // Disclaimer
        JTextArea disclaimer = new JTextArea(
                "DISCLAIMER: This tool is provided for educational and administrative purposes only.\n" +
                "Use it only on servers you own or have explicit permission to manage.\n" +
                "The authors are not responsible for any misuse or data loss caused by this software.");
        disclaimer.setEditable(false);
        disclaimer.setWrapStyleWord(true);
        disclaimer.setLineWrap(true);
        disclaimer.setOpaque(false);
        disclaimer.setAlignmentX(Component.LEFT_ALIGNMENT);
        main.add(disclaimer);
        main.add(Box.createVerticalStrut(10));

        // GitHub link
        JLabel linkLabel = new JLabel("<html><a href='" + GITHUB_URL + "'>" + GITHUB_URL + "</a></html>");
        linkLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        linkLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        linkLabel.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                try { Desktop.getDesktop().browse(new URI(GITHUB_URL)); }
                catch (Exception ex) { UiUtils.showError(AboutDialog.this, "Cannot open link: " + ex.getMessage()); }
            }
        });
        main.add(new JLabel("Source Code:"));
        main.add(linkLabel);
        main.add(Box.createVerticalStrut(12));

        // Usage guide
        JLabel guideTitle = new JLabel("Usage Guide");
        guideTitle.setFont(guideTitle.getFont().deriveFont(Font.BOLD));
        guideTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        main.add(guideTitle);
        main.add(Box.createVerticalStrut(4));

        String[] tips = {
            "1. Add your game server connection details via Menu → Server Management.",
            "2. Select a server from the dropdown and click Connect.",
            "3. Use the Account Management tab to search, add, edit, or delete accounts.",
            "4. Use the Role Management tab to find characters and edit their stats.",
            "5. Within a character, use the Inner Arts, Pets, and Bag tabs for deeper management."
        };
        for (String tip : tips) {
            JLabel tipLabel = new JLabel(tip);
            tipLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            main.add(tipLabel);
            main.add(Box.createVerticalStrut(2));
        }

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dispose());
        btnPanel.add(closeBtn);

        setLayout(new BorderLayout());
        add(new JScrollPane(main), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }
}
