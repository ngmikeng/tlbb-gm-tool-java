package com.tlbbgmtool.ui;

import com.tlbbgmtool.common.DbConnection;
import com.tlbbgmtool.common.ServerType;
import com.tlbbgmtool.common.SharedData;
import com.tlbbgmtool.model.GameServer;
import com.tlbbgmtool.service.CommonConfigService;
import com.tlbbgmtool.service.ServerService;
import com.tlbbgmtool.ui.about.AboutDialog;
import com.tlbbgmtool.ui.account.AccountListPanel;
import com.tlbbgmtool.ui.role.RoleListPanel;
import com.tlbbgmtool.ui.server.ServerListDialog;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Main application window - 800×480.
 *
 * Layout mirrors the C# WPF MainWindow:
 *   - Menu bar (Menu, Help)
 *   - Toolbar (Server ComboBox, Connect, Disconnect)
 *   - JTabbedPane (Account Management | Role Management)
 */
public class MainFrame extends JFrame {

    // ---- State ----
    private List<GameServer> serverList = new ArrayList<>();
    private DbConnection dbConnection;
    private boolean gameDataLoaded = false;

    // ---- Toolbar controls ----
    private JComboBox<GameServer> serverComboBox;
    private JButton connectButton;
    private JButton disconnectButton;

    // ---- Tabs ----
    private JTabbedPane tabbedPane;
    private AccountListPanel accountListPanel;
    private RoleListPanel roleListPanel;

    public MainFrame() {
        super("TlbbGmTool");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(800, 480);
        setLocationRelativeTo(null);
        setResizable(true);

        buildMenu();
        buildToolbar();
        buildTabs();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                onExit();
            }
        });

        // Load config in background on startup
        SwingWorker<Void, Void> loader = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                CommonConfigService.loadConfig();
                serverList = ServerService.loadServers();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get(); // rethrow any exception
                } catch (Exception e) {
                    UiUtils.showError(MainFrame.this,
                            "Failed to load configuration: " + e.getMessage());
                }
                refreshServerComboBox();
            }
        };
        loader.execute();
    }

    // ---- Menu ----

    private void buildMenu() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuMenu = new JMenu("Menu");
        JMenuItem serverMgmtItem = new JMenuItem("Server Management");
        serverMgmtItem.addActionListener(e -> openServerManagement());
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> onExit());
        menuMenu.add(serverMgmtItem);
        menuMenu.addSeparator();
        menuMenu.add(exitItem);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> new AboutDialog(this).setVisible(true));
        helpMenu.add(aboutItem);

        menuBar.add(menuMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);
    }

    // ---- Toolbar ----

    private void buildToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0,
                UIManager.getColor("Separator.foreground")));

        toolbar.add(new JLabel("Server:"));

        serverComboBox = new JComboBox<>();
        serverComboBox.setPreferredSize(new Dimension(200, 26));
        toolbar.add(serverComboBox);

        connectButton = new JButton("Connect");
        connectButton.addActionListener(e -> onConnect());
        toolbar.add(connectButton);

        disconnectButton = new JButton("Disconnect");
        disconnectButton.setEnabled(false);
        disconnectButton.addActionListener(e -> onDisconnect());
        toolbar.add(disconnectButton);

        add(toolbar, BorderLayout.NORTH);
    }

    // ---- Tabs ----

    private void buildTabs() {
        tabbedPane = new JTabbedPane();

        accountListPanel = new AccountListPanel(this);
        tabbedPane.addTab("Account Management", accountListPanel);

        roleListPanel = new RoleListPanel(this);
        tabbedPane.addTab("Role Management", roleListPanel);
        tabbedPane.setEnabledAt(1, false);  // disabled until connected + data loaded

        add(tabbedPane, BorderLayout.CENTER);
    }

    // ---- Actions ----

    private void openServerManagement() {
        ServerListDialog dlg = new ServerListDialog(this, serverList,
                getSelectedServer() != null ? getSelectedServer().getServerName() : null);
        dlg.setVisible(true);
        // Refresh after dialog closes (servers may have been added/edited)
        serverList = dlg.getServerList();
        refreshServerComboBox();
    }

    private void onConnect() {
        GameServer selected = getSelectedServer();
        if (selected == null) {
            UiUtils.showError(this, "No server selected.");
            return;
        }

        connectButton.setEnabled(false);
        setTitle("TlbbGmTool - Connecting...");

        DbConnection conn = new DbConnection(selected);
        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                conn.open();
                return conn.queryServerVersion();
            }

            @Override
            protected void done() {
                try {
                    String version = get();
                    dbConnection = conn;
                    setTitle("TlbbGmTool - " + selected.getServerName() + " [MySQL " + version + "]");
                    disconnectButton.setEnabled(true);
                    serverComboBox.setEnabled(false);
                    // Account tab is always available when connected
                    accountListPanel.onConnected(dbConnection);
                    // Role tab requires game data (Phase 1: enable immediately)
                    roleListPanel.onConnected(dbConnection, selected.getServerType());
                    tabbedPane.setEnabledAt(1, true);
                } catch (Exception e) {
                    conn.close();
                    connectButton.setEnabled(true);
                    setTitle("TlbbGmTool");
                    UiUtils.showError(MainFrame.this,
                            "Connection failed:\n" + unwrapMessage(e));
                }
            }
        };
        worker.execute();
    }

    private void onDisconnect() {
        if (!UiUtils.confirm(this, "Disconnect from the server?")) return;

        if (dbConnection != null) {
            dbConnection.close();
            dbConnection = null;
        }
        SharedData.clearItemData();
        gameDataLoaded = false;

        setTitle("TlbbGmTool");
        connectButton.setEnabled(true);
        disconnectButton.setEnabled(false);
        serverComboBox.setEnabled(true);
        tabbedPane.setEnabledAt(1, false);
        accountListPanel.onDisconnected();
        roleListPanel.onDisconnected();
    }

    private void onExit() {
        if (dbConnection != null) dbConnection.close();
        dispose();
        System.exit(0);
    }

    // ---- Helpers ----

    private GameServer getSelectedServer() {
        return (GameServer) serverComboBox.getSelectedItem();
    }

    public void refreshServerComboBox() {
        serverComboBox.removeAllItems();
        for (GameServer s : serverList) {
            serverComboBox.addItem(s);
        }
    }

    public List<GameServer> getServerList() {
        return serverList;
    }

    public void setServerList(List<GameServer> list) {
        this.serverList = list;
        refreshServerComboBox();
    }

    private String unwrapMessage(Exception e) {
        Throwable t = e;
        while (t.getCause() != null) t = t.getCause();
        return t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName();
    }
}
