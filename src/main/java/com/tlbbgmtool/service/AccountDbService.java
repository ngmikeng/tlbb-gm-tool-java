package com.tlbbgmtool.service;

import com.tlbbgmtool.common.DbConnection;
import com.tlbbgmtool.common.DbStringService;
import com.tlbbgmtool.model.UserAccount;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Account CRUD against the "web" account database.
 * Table: account (id, name, password, question, answer, email, id_card, point)
 *
 * All string columns are decoded through {@link DbStringService}.
 */
public class AccountDbService {

    private final DbConnection db;

    public AccountDbService(DbConnection db) {
        this.db = db;
    }

    /**
     * Searches accounts by a keyword match on the account name.
     * An empty keyword returns all accounts (capped at 200 rows for safety).
     */
    public List<UserAccount> searchAccounts(String keyword) throws SQLException {
        db.switchToAccountDb();
        Connection conn = db.getConnection();

        String sql;
        if (keyword == null || keyword.isBlank()) {
            sql = "SELECT id, name, password, question, answer, email, id_card, point " +
                  "FROM account LIMIT 200";
        } else {
            sql = "SELECT id, name, password, question, answer, email, id_card, point " +
                  "FROM account WHERE name LIKE ? LIMIT 200";
        }

        List<UserAccount> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (keyword != null && !keyword.isBlank()) {
                ps.setString(1, "%" + DbStringService.toDbString(keyword) + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
        }
        return result;
    }

    /** Inserts a new account record. Sets {@code account.id} after insert. */
    public void insertAccount(UserAccount account) throws SQLException {
        db.switchToAccountDb();
        Connection conn = db.getConnection();
        String sql = "INSERT INTO account (name, password, question, answer, email, id_card, point) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, DbStringService.toDbString(account.getName()));
            ps.setString(2, account.getPassword());
            ps.setString(3, DbStringService.toDbString(account.getQuestion()));
            ps.setString(4, DbStringService.toDbString(account.getAnswer()));
            ps.setString(5, DbStringService.toDbString(account.getEmail()));
            ps.setString(6, account.getIdCard() != null ? account.getIdCard() : "");
            ps.setInt(7, account.getPoint());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) account.setId(keys.getLong(1));
            }
        }
    }

    /** Updates an existing account record by id. */
    public void updateAccount(UserAccount account) throws SQLException {
        db.switchToAccountDb();
        Connection conn = db.getConnection();
        String sql = "UPDATE account SET name=?, password=?, question=?, answer=?, email=?, id_card=?, point=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, DbStringService.toDbString(account.getName()));
            ps.setString(2, account.getPassword());
            ps.setString(3, DbStringService.toDbString(account.getQuestion()));
            ps.setString(4, DbStringService.toDbString(account.getAnswer()));
            ps.setString(5, DbStringService.toDbString(account.getEmail()));
            ps.setString(6, account.getIdCard() != null ? account.getIdCard() : "");
            ps.setInt(7, account.getPoint());
            ps.setLong(8, account.getId());
            ps.executeUpdate();
        }
    }

    /** Deletes an account record by id. */
    public void deleteAccount(long id) throws SQLException {
        db.switchToAccountDb();
        Connection conn = db.getConnection();
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM account WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private UserAccount map(ResultSet rs) throws SQLException {
        UserAccount a = new UserAccount();
        a.setId(rs.getLong("id"));
        a.setName(DbStringService.toDisplayString(rs.getString("name")));
        a.setPassword(rs.getString("password"));
        a.setQuestion(DbStringService.toDisplayString(rs.getString("question")));
        a.setAnswer(DbStringService.toDisplayString(rs.getString("answer")));
        a.setEmail(DbStringService.toDisplayString(rs.getString("email")));
        a.setIdCard(rs.getString("id_card"));
        a.setPoint(rs.getInt("point"));
        return a;
    }
}
