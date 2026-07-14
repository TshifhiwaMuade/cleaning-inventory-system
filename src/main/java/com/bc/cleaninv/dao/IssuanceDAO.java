package com.bc.cleaninv.dao;

import com.bc.cleaninv.model.Issuance;
import com.bc.cleaninv.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Owner: Tshifhiwa Muade (Cleaners & Stock Issuance Developer)
 *
 * IMPORTANT: insert() takes an existing Connection instead of opening
 * its own, because it must run inside the same transaction as
 * MaterialDAO.deductStock() — see IssuanceService.issueStock().
 * Every other method here is read-only and opens its own connection
 * as normal.
 */
public class IssuanceDAO {

    private static final String BASE_SELECT =
            "SELECT i.*, m.name AS material_name, c.full_name AS cleaner_name, u.username AS issued_by_username " +
            "FROM issuances i " +
            "JOIN materials m ON i.material_id = m.material_id " +
            "JOIN cleaners c ON i.cleaner_id = c.cleaner_id " +
            "LEFT JOIN users u ON i.issued_by = u.user_id";

    /** Called from within IssuanceService's transaction — reuses the passed-in Connection. */
    public void insert(Issuance issuance, Connection conn) throws SQLException {
        String sql = "INSERT INTO issuances (material_id, cleaner_id, quantity_issued, issued_by) " +
                "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, issuance.getMaterialId());
            ps.setInt(2, issuance.getCleanerId());
            ps.setInt(3, issuance.getQuantityIssued());
            if (issuance.getIssuedBy() != null) {
                ps.setInt(4, issuance.getIssuedBy());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            ps.executeUpdate();
        }
    }

    /** Full issuance history, most recent first. */
    public List<Issuance> findAll() throws SQLException {
        List<Issuance> list = new ArrayList<>();
        String sql = BASE_SELECT + " ORDER BY i.issued_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Filter history by cleaner, material, or date range — pass null to skip a filter. */
    public List<Issuance> filter(Integer cleanerId, Integer materialId,
                                  String fromDate, String toDate) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (cleanerId != null) {
            sql.append(" AND i.cleaner_id = ?");
            params.add(cleanerId);
        }
        if (materialId != null) {
            sql.append(" AND i.material_id = ?");
            params.add(materialId);
        }
        if (fromDate != null && !fromDate.isBlank()) {
            sql.append(" AND i.issued_at >= ?");
            params.add(fromDate);
        }
        if (toDate != null && !toDate.isBlank()) {
            sql.append(" AND i.issued_at <= ?");
            params.add(toDate + " 23:59:59");
        }
        sql.append(" ORDER BY i.issued_at DESC");

        List<Issuance> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /** Used by the Dashboard: most recent N issuances. */
    public List<Issuance> findRecent(int limit) throws SQLException {
        List<Issuance> list = new ArrayList<>();
        String sql = BASE_SELECT + " ORDER BY i.issued_at DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /** Used by the Material Usage report: total quantity issued per material. */
    public List<Object[]> materialUsageSummary() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT m.name, SUM(i.quantity_issued) AS total_issued " +
                "FROM issuances i JOIN materials m ON i.material_id = m.material_id " +
                "GROUP BY m.name ORDER BY total_issued DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{ rs.getString("name"), rs.getInt("total_issued") });
            }
        }
        return list;
    }

    private Issuance mapRow(ResultSet rs) throws SQLException {
        Issuance issuance = new Issuance(
                rs.getInt("issuance_id"),
                rs.getInt("material_id"),
                rs.getInt("cleaner_id"),
                rs.getInt("quantity_issued"),
                (Integer) rs.getObject("issued_by"),
                rs.getTimestamp("issued_at")
        );
        issuance.setMaterialName(rs.getString("material_name"));
        issuance.setCleanerName(rs.getString("cleaner_name"));
        issuance.setIssuedByUsername(rs.getString("issued_by_username"));
        return issuance;
    }
}