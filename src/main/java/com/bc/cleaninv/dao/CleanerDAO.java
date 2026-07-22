package com.bc.cleaninv.dao;

import com.bc.cleaninv.model.Cleaner;
import com.bc.cleaninv.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Owner: Member 4 (Cleaners & Stock Issuance Developer)
 *
 * Follows the MaterialDAO reference pattern:
 * findAll / findById / insert / update / delete, each opening
 * and closing its own connection via try-with-resources.
 */
public class CleanerDAO {

    private static final String BASE_SELECT =
            "SELECT cleaner_id, full_name, employee_no, department, phone FROM cleaners";

    public List<Cleaner> findAll() throws SQLException {
        List<Cleaner> list = new ArrayList<>();
        String sql = BASE_SELECT + " ORDER BY full_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Search/filter by name or employee number (case-insensitive partial match). */
    public List<Cleaner> search(String keyword) throws SQLException {
        List<Cleaner> list = new ArrayList<>();
        String sql = BASE_SELECT +
                " WHERE LOWER(full_name) LIKE LOWER(?) OR LOWER(employee_no) LIKE LOWER(?)" +
                " ORDER BY full_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Cleaner findById(int id) throws SQLException {
        String sql = BASE_SELECT + " WHERE cleaner_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /** Cheap existence check used by IssuanceService.validate(). */
    public boolean exists(int id) throws SQLException {
        String sql = "SELECT 1 FROM cleaners WHERE cleaner_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void insert(Cleaner c) throws SQLException {
        String sql = "INSERT INTO cleaners (full_name, employee_no, department, phone) " +
                "VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getFullName());
            ps.setString(2, c.getEmployeeNo());
            ps.setString(3, c.getDepartment());
            ps.setString(4, c.getPhone());
            ps.executeUpdate();
        }
    }

    public void update(Cleaner c) throws SQLException {
        String sql = "UPDATE cleaners SET full_name = ?, employee_no = ?, " +
                "department = ?, phone = ? WHERE cleaner_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getFullName());
            ps.setString(2, c.getEmployeeNo());
            ps.setString(3, c.getDepartment());
            ps.setString(4, c.getPhone());
            ps.setInt(5, c.getCleanerId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM cleaners WHERE cleaner_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Count used by the Dashboard. */
    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM cleaners";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Cleaner mapRow(ResultSet rs) throws SQLException {
        return new Cleaner(
                rs.getInt("cleaner_id"),
                rs.getString("full_name"),
                rs.getString("employee_no"),
                rs.getString("department"),
                rs.getString("phone")
        );
    }
}
