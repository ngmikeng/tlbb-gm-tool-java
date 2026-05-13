package com.tlbbgmtool.model;

/**
 * One item in a character's bag, backed by t_iteminfo.
 * PData is kept as raw bytes for Phase 1; full decode deferred to Phase 2.
 */
public class ItemLog {
    private long id;
    private long charGuid;
    private long guid;
    private int world;
    private int server;
    private int itemBaseId;
    private int pos;
    private byte[] pData = new byte[68];
    private String creator = "";
    private int isValid;
    private int dbVersion;
    private int fixAttr;
    private int tVar;
    private int visualId;
    private int maxGemId;

    // Display-only fields resolved from SharedData (Phase 2)
    private String itemName = "";
    private int itemLevel;
    private int itemCount = 1;

    public ItemLog() {}

    public long getId() { return id; }
    public void setId(long v) { this.id = v; }

    public long getCharGuid() { return charGuid; }
    public void setCharGuid(long v) { this.charGuid = v; }

    public long getGuid() { return guid; }
    public void setGuid(long v) { this.guid = v; }

    public int getWorld() { return world; }
    public void setWorld(int v) { this.world = v; }

    public int getServer() { return server; }
    public void setServer(int v) { this.server = v; }

    public int getItemBaseId() { return itemBaseId; }
    public void setItemBaseId(int v) { this.itemBaseId = v; }

    public int getPos() { return pos; }
    public void setPos(int v) { this.pos = v; }

    public byte[] getPData() { return pData; }
    public void setPData(byte[] v) { this.pData = v; }

    public String getCreator() { return creator; }
    public void setCreator(String v) { this.creator = v; }

    public int getIsValid() { return isValid; }
    public void setIsValid(int v) { this.isValid = v; }

    public int getDbVersion() { return dbVersion; }
    public void setDbVersion(int v) { this.dbVersion = v; }

    public int getFixAttr() { return fixAttr; }
    public void setFixAttr(int v) { this.fixAttr = v; }

    public int getTVar() { return tVar; }
    public void setTVar(int v) { this.tVar = v; }

    public int getVisualId() { return visualId; }
    public void setVisualId(int v) { this.visualId = v; }

    public int getMaxGemId() { return maxGemId; }
    public void setMaxGemId(int v) { this.maxGemId = v; }

    public String getItemName() { return itemName; }
    public void setItemName(String v) { this.itemName = v; }

    public int getItemLevel() { return itemLevel; }
    public void setItemLevel(int v) { this.itemLevel = v; }

    public int getItemCount() { return itemCount; }
    public void setItemCount(int v) { this.itemCount = v; }
}
