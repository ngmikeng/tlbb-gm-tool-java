package com.tlbbgmtool.service;

import com.tlbbgmtool.common.DbConnection;
import com.tlbbgmtool.common.DbStringService;
import com.tlbbgmtool.common.SharedData;
import com.tlbbgmtool.model.ItemLog;
import com.tlbbgmtool.model.PetLog;
import com.tlbbgmtool.model.Role;
import com.tlbbgmtool.model.XinFaLog;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Role-related queries against the game database (t_char, t_xinfa, t_pet, t_iteminfo).
 */
public class RoleDbService {

    private final DbConnection db;

    public RoleDbService(DbConnection db) {
        this.db = db;
    }

    // ---- Role search ----

    /**
     * Searches roles by character name and/or account name.
     * Either keyword may be empty/null to skip that filter.
     */
    public List<Role> searchRoles(String charKeyword, String accKeyword) throws SQLException {
        db.switchToGameDb();
        Connection conn = db.getConnection();

        StringBuilder sql = new StringBuilder(
            "SELECT charguid, accname, charname, title, menpai, level, scene, " +
            "xpos, zpos, hp, mp, str, spr, con, ipr, dex, points, enegry, energymax, " +
            "vigor, maxvigor, exp, pkvalue, vmoney, bankmoney, yuanbao, menpaipoint, zengdian " +
            "FROM t_char WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (charKeyword != null && !charKeyword.isBlank()) {
            sql.append(" AND charname LIKE ?");
            params.add("%" + DbStringService.toDbString(charKeyword) + "%");
        }
        if (accKeyword != null && !accKeyword.isBlank()) {
            sql.append(" AND accname LIKE ?");
            params.add("%" + DbStringService.toDbString(accKeyword) + "%");
        }
        sql.append(" LIMIT 200");

        List<Role> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRole(rs));
                }
            }
        }
        return result;
    }

    /** Loads a single role by CharGuid. */
    public Role loadRole(long charGuid) throws SQLException {
        db.switchToGameDb();
        Connection conn = db.getConnection();
        String sql =
            "SELECT charguid, accname, charname, title, menpai, level, scene, " +
            "xpos, zpos, hp, mp, str, spr, con, ipr, dex, points, enegry, energymax, " +
            "vigor, maxvigor, exp, pkvalue, vmoney, bankmoney, yuanbao, menpaipoint, zengdian " +
            "FROM t_char WHERE charguid=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, charGuid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRole(rs);
            }
        }
        return null;
    }

    /** Saves all editable role fields. */
    public void saveRole(Role role) throws SQLException {
        db.switchToGameDb();
        Connection conn = db.getConnection();
        String sql =
            "UPDATE t_char SET charname=?, title=?, menpai=?, level=?, scene=?, xpos=?, zpos=?, " +
            "hp=?, mp=?, str=?, spr=?, con=?, ipr=?, dex=?, points=?, enegry=?, energymax=?, " +
            "vigor=?, maxvigor=?, exp=?, pkvalue=?, vmoney=?, bankmoney=?, yuanbao=?, " +
            "menpaipoint=?, zengdian=? WHERE charguid=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, DbStringService.toDbString(role.getCharName()));
            ps.setString(2, DbStringService.toDbString(role.getTitle()));
            ps.setInt(3, role.getMenpai());
            ps.setInt(4, role.getLevel());
            ps.setInt(5, role.getScene());
            ps.setInt(6, role.getXPos());
            ps.setInt(7, role.getZPos());
            ps.setInt(8, role.getHp());
            ps.setInt(9, role.getMp());
            ps.setInt(10, role.getStr());
            ps.setInt(11, role.getSpr());
            ps.setInt(12, role.getCon());
            ps.setInt(13, role.getIpr());
            ps.setInt(14, role.getDex());
            ps.setInt(15, role.getPoints());
            ps.setInt(16, role.getEnegry());
            ps.setInt(17, role.getEnergyMax());
            ps.setInt(18, role.getVigor());
            ps.setInt(19, role.getMaxVigor());
            ps.setLong(20, role.getExp());
            ps.setInt(21, role.getPkValue());
            ps.setLong(22, role.getVMoney());
            ps.setLong(23, role.getBankMoney());
            ps.setInt(24, role.getYuanBao());
            ps.setInt(25, role.getMenpaiPoint());
            ps.setInt(26, role.getZengDian());
            ps.setLong(27, role.getCharGuid());
            ps.executeUpdate();
        }
    }

    /** Bans a role (sets isdisabled=1 in account table or a ban flag in t_char). */
    public void banRole(long charGuid) throws SQLException {
        setRoleBan(charGuid, 1);
    }

    /** Unbans a role. */
    public void unbanRole(long charGuid) throws SQLException {
        setRoleBan(charGuid, 0);
    }

    private void setRoleBan(long charGuid, int value) throws SQLException {
        db.switchToGameDb();
        Connection conn = db.getConnection();
        // The exact column name may vary by server version; "isdisabled" is common
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE t_char SET isdisabled=? WHERE charguid=?")) {
            ps.setInt(1, value);
            ps.setLong(2, charGuid);
            ps.executeUpdate();
        }
    }

    // ---- XinFa ----

    public List<XinFaLog> loadXinFaList(long charGuid) throws SQLException {
        db.switchToGameDb();
        Connection conn = db.getConnection();
        String sql = "SELECT aid, charguid, xinfaid, xinfalvl FROM t_xinfa WHERE charguid=?";
        List<XinFaLog> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, charGuid);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    XinFaLog x = new XinFaLog();
                    x.setId(rs.getLong("aid"));
                    x.setCharGuid(rs.getLong("charguid"));
                    x.setXinFaId(rs.getInt("xinfaid"));
                    x.setXinFaLevel(rs.getInt("xinfalvl"));
                    // Name lookup from SharedData (Phase 2 - leave empty for now)
                    x.setXinFaName("XinFa #" + x.getXinFaId());
                    result.add(x);
                }
            }
        }
        return result;
    }

    public void saveXinFaLevel(long id, int level) throws SQLException {
        db.switchToGameDb();
        Connection conn = db.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE t_xinfa SET xinfalvl=? WHERE aid=?")) {
            ps.setInt(1, level);
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    // ---- Pet ----

    public List<PetLog> loadPetList(long charGuid) throws SQLException {
        db.switchToGameDb();
        Connection conn = db.getConnection();
        String sql =
            "SELECT aid, charguid, petname, level, needlevel, aitype, pettype, life, genera, " +
            "enjoy, savvy, gengu, growrate, repoint, exp, str, spr, con, ipr, dex, " +
            "strper, sprper, conper, iprper, dexper " +
            "FROM t_pet WHERE charguid=?";
        List<PetLog> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, charGuid);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapPet(rs));
                }
            }
        }
        return result;
    }

    public void savePet(PetLog pet) throws SQLException {
        db.switchToGameDb();
        Connection conn = db.getConnection();
        String sql =
            "UPDATE t_pet SET petname=?, level=?, needlevel=?, aitype=?, pettype=?, life=?, " +
            "genera=?, enjoy=?, savvy=?, gengu=?, growrate=?, repoint=?, exp=?, " +
            "str=?, spr=?, con=?, ipr=?, dex=?, strper=?, sprper=?, conper=?, iprper=?, dexper=? " +
            "WHERE aid=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, DbStringService.toDbString(pet.getPetName()));
            ps.setInt(2, pet.getLevel());
            ps.setInt(3, pet.getNeedLevel());
            ps.setInt(4, pet.getAiType());
            ps.setInt(5, pet.getPetType());
            ps.setInt(6, pet.getLife());
            ps.setInt(7, pet.getGenera());
            ps.setInt(8, pet.getEnjoy());
            ps.setInt(9, pet.getSavvy());
            ps.setInt(10, pet.getGengu());
            ps.setInt(11, pet.getGrowRate());
            ps.setInt(12, pet.getRepoint());
            ps.setLong(13, pet.getExp());
            ps.setInt(14, pet.getStr());
            ps.setInt(15, pet.getSpr());
            ps.setInt(16, pet.getCon());
            ps.setInt(17, pet.getIpr());
            ps.setInt(18, pet.getDex());
            ps.setInt(19, pet.getStrApt());
            ps.setInt(20, pet.getSprApt());
            ps.setInt(21, pet.getConApt());
            ps.setInt(22, pet.getIprApt());
            ps.setInt(23, pet.getDexApt());
            ps.setLong(24, pet.getId());
            ps.executeUpdate();
        }
    }

    public void deletePet(long id) throws SQLException {
        db.switchToGameDb();
        Connection conn = db.getConnection();
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM t_pet WHERE aid=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    // ---- Items ----

    public List<ItemLog> loadItems(long charGuid, int posMin, int posMax) throws SQLException {
        db.switchToGameDb();
        Connection conn = db.getConnection();
        String sql =
            "SELECT aid, charguid, guid, world, server, itemtype, pos, creator, " +
            "isvalid, dbversion, fixattr, var, visualid, maxgemid " +
            "FROM t_iteminfo WHERE charguid=? AND pos BETWEEN ? AND ?";
        List<ItemLog> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, charGuid);
            ps.setInt(2, posMin);
            ps.setInt(3, posMax);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapItem(rs));
                }
            }
        }
        return result;
    }

    // ---- Private mappers ----

    private Role mapRole(ResultSet rs) throws SQLException {
        Role r = new Role();
        r.setCharGuid(rs.getLong("charguid"));
        r.setAccName(DbStringService.toDisplayString(rs.getString("accname")));
        r.setCharName(DbStringService.toDisplayString(rs.getString("charname")));
        r.setTitle(DbStringService.toDisplayString(rs.getString("title")));
        r.setMenpai(rs.getInt("menpai"));
        r.setLevel(rs.getInt("level"));
        r.setScene(rs.getInt("scene"));
        r.setXPos(rs.getInt("xpos"));
        r.setZPos(rs.getInt("zpos"));
        r.setHp(rs.getInt("hp"));
        r.setMp(rs.getInt("mp"));
        r.setStr(rs.getInt("str"));
        r.setSpr(rs.getInt("spr"));
        r.setCon(rs.getInt("con"));
        r.setIpr(rs.getInt("ipr"));
        r.setDex(rs.getInt("dex"));
        r.setPoints(rs.getInt("points"));
        r.setEnegry(rs.getInt("enegry"));
        r.setEnergyMax(rs.getInt("energymax"));
        r.setVigor(rs.getInt("vigor"));
        r.setMaxVigor(rs.getInt("maxvigor"));
        r.setExp(rs.getLong("exp"));
        r.setPkValue(rs.getInt("pkvalue"));
        r.setVMoney(rs.getLong("vmoney"));
        r.setBankMoney(rs.getLong("bankmoney"));
        r.setYuanBao(rs.getInt("yuanbao"));
        r.setMenpaiPoint(rs.getInt("menpaipoint"));
        r.setZengDian(rs.getInt("zengdian"));
        return r;
    }

    private PetLog mapPet(ResultSet rs) throws SQLException {
        PetLog p = new PetLog();
        p.setId(rs.getLong("aid"));
        p.setCharGuid(rs.getLong("charguid"));
        p.setPetName(DbStringService.toDisplayString(rs.getString("petname")));
        p.setLevel(rs.getInt("level"));
        p.setNeedLevel(rs.getInt("needlevel"));
        p.setAiType(rs.getInt("aitype"));
        p.setPetType(rs.getInt("pettype"));
        p.setLife(rs.getInt("life"));
        p.setGenera(rs.getInt("genera"));
        p.setEnjoy(rs.getInt("enjoy"));
        p.setSavvy(rs.getInt("savvy"));
        p.setGengu(rs.getInt("gengu"));
        p.setGrowRate(rs.getInt("growrate"));
        p.setRepoint(rs.getInt("repoint"));
        p.setExp(rs.getLong("exp"));
        p.setStr(rs.getInt("str"));
        p.setSpr(rs.getInt("spr"));
        p.setCon(rs.getInt("con"));
        p.setIpr(rs.getInt("ipr"));
        p.setDex(rs.getInt("dex"));
        p.setStrApt(getIntSafe(rs, "strper"));
        p.setSprApt(getIntSafe(rs, "sprper"));
        p.setConApt(getIntSafe(rs, "conper"));
        p.setIprApt(getIntSafe(rs, "iprper"));
        p.setDexApt(getIntSafe(rs, "dexper"));
        return p;
    }

    private ItemLog mapItem(ResultSet rs) throws SQLException {
        ItemLog item = new ItemLog();
        item.setId(rs.getLong("aid"));
        item.setCharGuid(rs.getLong("charguid"));
        item.setGuid(rs.getLong("guid"));
        item.setWorld(rs.getInt("world"));
        item.setServer(rs.getInt("server"));
        item.setItemBaseId(rs.getInt("itemtype"));
        item.setPos(rs.getInt("pos"));
        // TODO: handle pData from an int array
        byte[] pdata = new byte[0];
        if (pdata != null) item.setPData(pdata);
        item.setCreator(DbStringService.toDisplayString(rs.getString("creator")));
        item.setIsValid(rs.getInt("isvalid"));
        item.setDbVersion(rs.getInt("dbversion"));
        item.setFixAttr(getIntSafe(rs, "fixattr"));
        item.setTVar(getIntSafe(rs, "var"));
        item.setVisualId(getIntSafe(rs, "visualid"));
        item.setMaxGemId(getIntSafe(rs, "maxgemid"));
        item.setItemName("Item #" + item.getItemBaseId()); // Phase 2: lookup from SharedData
        return item;
    }

    private int getIntSafe(ResultSet rs, String col) {
        try { return rs.getInt(col); } catch (SQLException e) { return 0; }
    }
}
