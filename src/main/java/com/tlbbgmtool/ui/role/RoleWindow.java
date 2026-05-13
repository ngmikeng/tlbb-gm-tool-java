package com.tlbbgmtool.ui.role;

import com.tlbbgmtool.common.ServerType;
import com.tlbbgmtool.model.BagType;
import com.tlbbgmtool.model.Role;
import com.tlbbgmtool.service.RoleDbService;
import com.tlbbgmtool.ui.item.BagItemListPanel;
import com.tlbbgmtool.ui.pet.PetListPanel;
import com.tlbbgmtool.ui.xinfa.XinFaListPanel;

import javax.swing.*;
import java.awt.*;

/**
 * Per-role management window with 6 tabs.
 * Equivalent to C# RoleWindow (800×480).
 */
public class RoleWindow extends JFrame {

    private final Role role;
    private final RoleDbService roleService;
    private final ServerType serverType;

    public RoleWindow(Frame owner, Role role, RoleDbService roleService, ServerType serverType) {
        super("Manage " + role.getCharName() + " (Char ID: " + role.getCharGuid() + ")");
        this.role = role;
        this.roleService = roleService;
        this.serverType = serverType;

        setSize(800, 480);
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        buildTabs();
    }

    private void buildTabs() {
        JTabbedPane tabs = new JTabbedPane();

        // Tab 1: Character stats
        tabs.addTab("Character", new RoleEditorPanel(role, roleService));

        // Tab 2: Inner Arts
        tabs.addTab("Inner Arts", new XinFaListPanel(this, role.getCharGuid(), roleService));

        // Tab 3: Pets
        tabs.addTab("Pets", new PetListPanel(this, role.getCharGuid(), roleService, serverType));

        // Tabs 4–6: Bags (display only in Phase 1)
        tabs.addTab("Items",       new BagItemListPanel(this, role.getCharGuid(), BagType.ITEM_BAG, roleService, serverType));
        tabs.addTab("Materials",   new BagItemListPanel(this, role.getCharGuid(), BagType.MATERIAL_BAG, roleService, serverType));
        tabs.addTab("Quest Items", new BagItemListPanel(this, role.getCharGuid(), BagType.TASK_BAG, roleService, serverType));

        add(tabs, BorderLayout.CENTER);
    }
}
