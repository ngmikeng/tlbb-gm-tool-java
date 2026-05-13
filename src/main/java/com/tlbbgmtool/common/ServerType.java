package com.tlbbgmtool.common;

/**
 * Server variant type - controls MySQL binary PData layout differences.
 */
public enum ServerType {
    COMMON("Classic"),
    HUAIJIU("Legacy (HuaiJiu)");

    private final String displayName;

    ServerType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static ServerType fromValue(int value) {
        return value == 1 ? HUAIJIU : COMMON;
    }

    public int toValue() {
        return this == HUAIJIU ? 1 : 0;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
