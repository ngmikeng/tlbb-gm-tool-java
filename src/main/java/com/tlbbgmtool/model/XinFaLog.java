package com.tlbbgmtool.model;

public class XinFaLog {
    private long id;
    private long charGuid;
    private int xinFaId;
    private int xinFaLevel;
    private String xinFaName = "";

    public XinFaLog() {}

    public long getId() { return id; }
    public void setId(long v) { this.id = v; }

    public long getCharGuid() { return charGuid; }
    public void setCharGuid(long v) { this.charGuid = v; }

    public int getXinFaId() { return xinFaId; }
    public void setXinFaId(int v) { this.xinFaId = v; }

    public int getXinFaLevel() { return xinFaLevel; }
    public void setXinFaLevel(int v) { this.xinFaLevel = v; }

    /** Display name from DBC data (populated by service, may be empty in Phase 1). */
    public String getXinFaName() { return xinFaName; }
    public void setXinFaName(String v) { this.xinFaName = v; }
}
