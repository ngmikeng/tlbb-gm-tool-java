package com.tlbbgmtool.common;

import com.tlbbgmtool.model.GameServer;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Wraps a MySQL JDBC connection for the game's two logical databases:
 * the account DB (e.g. "web") and the game DB (e.g. "tlbbdb").
 */
public class DbConnection {

    private Connection connection;
    private final String accountDbName;
    private final String gameDbName;
    private String currentDb;
    private final String host;
    private final int port;
    private final String user;
    private final String password;
    private final boolean disableSsl;

    public DbConnection(GameServer server) {
        this.host = server.getDbHost();
        this.port = server.getDbPort();
        this.accountDbName = server.getAccountDbName();
        this.gameDbName = server.getGameDbName();
        this.user = server.getDbUser();
        this.password = server.getDbPassword();
        this.disableSsl = server.isDisabledSsl();
    }

    /**
     * Opens the MySQL connection starting on the account database.
     *
     * @throws SQLException if the connection cannot be established
     */
    public void open() throws SQLException {
        String url = buildUrl(accountDbName);
        Properties props = new Properties();
        props.setProperty("user", user);
        props.setProperty("password", password);
        props.setProperty("connectTimeout", "20000");
        props.setProperty("socketTimeout", "30000");
        props.setProperty("useSSL", disableSsl ? "false" : "true");
        if (disableSsl) {
            props.setProperty("allowPublicKeyRetrieval", "true");
        }
        props.setProperty("characterEncoding", "ISO-8859-1");
        props.setProperty("characterSetResults", "ISO-8859-1");
        connection = DriverManager.getConnection(url, props);
        currentDb = accountDbName;
    }

    private String buildUrl(String dbName) {
        return "jdbc:mysql://" + host + ":" + port + "/" + dbName;
    }

    /** Switches the active database to the game DB if not already there. */
    public void switchToGameDb() throws SQLException {
        ensureOpen();
        if (!gameDbName.equals(currentDb)) {
            connection.setCatalog(gameDbName);
            currentDb = gameDbName;
        }
    }

    /** Switches the active database to the account DB if not already there. */
    public void switchToAccountDb() throws SQLException {
        ensureOpen();
        if (!accountDbName.equals(currentDb)) {
            connection.setCatalog(accountDbName);
            currentDb = accountDbName;
        }
    }

    /**
     * Returns the underlying JDBC connection.
     * Callers must call {@link #switchToGameDb()} or {@link #switchToAccountDb()} first.
     */
    public Connection getConnection() {
        return connection;
    }

    /** Closes the connection gracefully. */
    public void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
            } finally {
                connection = null;
                currentDb = null;
            }
        }
    }

    public boolean isOpen() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Queries and returns the MySQL server version string.
     *
     * @throws SQLException if the query fails
     */
    public String queryServerVersion() throws SQLException {
        ensureOpen();
        try (var stmt = connection.createStatement();
             var rs = stmt.executeQuery("SELECT VERSION()")) {
            if (rs.next()) {
                return rs.getString(1);
            }
        }
        return "unknown";
    }

    private void ensureOpen() throws SQLException {
        if (connection == null || connection.isClosed()) {
            throw new SQLException("Database connection is not open.");
        }
    }
}
