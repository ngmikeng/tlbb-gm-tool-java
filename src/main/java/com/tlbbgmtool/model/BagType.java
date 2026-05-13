package com.tlbbgmtool.model;

public enum BagType {
    ITEM_BAG("Items"),
    MATERIAL_BAG("Materials"),
    TASK_BAG("Quest Items");

    private final String displayName;

    BagType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
