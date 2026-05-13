package com.tlbbgmtool.model;

import com.tlbbgmtool.common.ServerType;

/**
 * A configured game server connection profile.
 * Persisted to / loaded from config/servers.xml.
 */
public class GameServer {
    private String serverName;
    private String dbHost;
    private int dbPort = 3306;
    private String accountDbName = "web";
    private String gameDbName = "tlbbdb";
    private String dbUser;
    private String dbPassword;
    private boolean disabledSsl = true;
    private ServerType serverType = ServerType.COMMON;
    private String clientPath = "";

    public GameServer() {}

    public String getServerName() { return serverName; }
    public void setServerName(String v) { this.serverName = v; }

    public String getDbHost() { return dbHost; }
    public void setDbHost(String v) { this.dbHost = v; }

    public int getDbPort() { return dbPort; }
    public void setDbPort(int v) { this.dbPort = v; }

    public String getAccountDbName() { return accountDbName; }
    public void setAccountDbName(String v) { this.accountDbName = v; }

    public String getGameDbName() { return gameDbName; }
    public void setGameDbName(String v) { this.gameDbName = v; }

    public String getDbUser() { return dbUser; }
    public void setDbUser(String v) { this.dbUser = v; }

    public String getDbPassword() { return dbPassword; }
    public void setDbPassword(String v) { this.dbPassword = v; }

    public boolean isDisabledSsl() { return disabledSsl; }
    public void setDisabledSsl(boolean v) { this.disabledSsl = v; }

    public ServerType getServerType() { return serverType; }
    public void setServerType(ServerType v) { this.serverType = v; }

    public String getClientPath() { return clientPath; }
    public void setClientPath(String v) { this.clientPath = v; }

    @Override
    public String toString() {
        return serverName != null ? serverName : "(unnamed)";
    }
}
