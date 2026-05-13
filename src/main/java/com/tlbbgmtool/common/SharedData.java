package com.tlbbgmtool.common;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Global static cache populated at startup.
 *
 * MenpaiMap, Attr0Map, Attr1Map - loaded from config/common.xml on startup.
 * ItemBaseMap, XinFaMap, PetSkillMap, DarkImpactMap - loaded from game client
 * DBC files after DB connect. Cleared on disconnect via {@link #clearItemData()}.
 */
public class SharedData {

    /** Faction names: id → English name */
    public static final Map<Integer, String> menpaiMap = new LinkedHashMap<>();

    /** Attack/defense attribute names (group 1): id → English name */
    public static final Map<Integer, String> attr0Map = new LinkedHashMap<>();

    /** Utility attribute names (group 2): id → English name */
    public static final Map<Integer, String> attr1Map = new LinkedHashMap<>();

    // Phase 2: item/xinfa/pet/darkImpact maps will be added here

    /** Clears only the item-data maps (called on DB disconnect). */
    public static void clearItemData() {
        // Phase 2: clear ItemBaseMap, XinFaMap, PetSkillMap, DarkImpactMap
    }

    private SharedData() {}
}
