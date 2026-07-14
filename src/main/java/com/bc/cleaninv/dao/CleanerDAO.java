package com.bc.cleaninv.dao;

import com.bc.cleaninv.model.Cleaner;
import com.bc.cleaninv.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Owner: Member 1 (Team Lead / Integration & Database Architect)
 *
 * Read-side interface contract only. The merged Issuance module
 * (IssuanceService / IssuanceServlet) already depends on findAll() and
 * exists(), so these live here to keep main compiling and the issuance
 * flow working. countAll() is provided for the Dashboard TODO.
 *
 * M4: the write side (insert / update / delete, plus search if needed)
 * is still yours — add it here following MaterialDAO's shape, per the
 * TODO in CleanerServlet.java.
 */
public class CleanerDAO {

    public List<Cleaner> findAll() throws SQLException {
        List<Cleaner> list = new ArrayList<>();
        String sql = "SELECT * FROM cleaners ORDER BY full_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Cleaner findById(int cleanerId) throws SQLException {
        String sql = "SELECT * FROM cleaners WHERE cleaner_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cleanerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** Used by IssuanceService.validate() before issuing stock. */
    public boolean exists(int cleanerId) throws SQLException {
        String sql = "SELECT 1 FROM cleaners WHERE cleaner_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cleanerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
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
        Cleaner c = new Cleaner();
        c.setCleanerId(rs.getInt("cleaner_id"));
        c.setFullName(rs.getString("full_name"));
        c.setEmployeeNo(rs.getString("employee_no"));
        c.setDepartment(rs.getString("department"));
        c.setPhone(rs.getString("phone"));
        return c;
    }
}
