package com.bc.cleaninv.dao;

import com.bc.cleaninv.model.Material;
import com.bc.cleaninv.model.Issuance;
import com.bc.cleaninv.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    private final MaterialDAO materialDAO = new MaterialDAO();
    private final IssuanceDAO issuanceDAO = new IssuanceDAO();

    // 1. Inventory Report - reuse MaterialDAO
    public List<Material> getInventoryReport() throws SQLException {
        return materialDAO.findAll();
    }

    // 2. Low Stock Report - reuse MaterialDAO
    public List<Material> getLowStockReport() throws SQLException {
        return materialDAO.findLowStock();
    }

    // 3. Issuance History Report - reuse IssuanceDAO
    public List<Issuance> getIssuanceHistoryReport() throws SQLException {
        return issuanceDAO.findAll();
    }

    // 4. Material Usage Summary
    public List<Object[]> getMaterialUsageReport() throws SQLException {
        String sql = """
            SELECT 
                m.name AS material_name,
                m.unit,
                SUM(i.quantity_issued) AS total_issued,
                COUNT(i.issuance_id) AS times_issued,
                m.quantity AS current_stock
            FROM issuances i
            JOIN materials m ON i.material_id = m.material_id
            GROUP BY m.material_id, m.name, m.unit, m.quantity
            ORDER BY total_issued DESC
        """;
        
        List<Object[]> results = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(new Object[]{
                    rs.getString("material_name"),
                    rs.getString("unit"),
                    rs.getInt("total_issued"),
                    rs.getInt("times_issued"),
                    rs.getInt("current_stock")
                });
            }
        }
        return results;
    }

    // Summary counts for report dashboard
    public int getTotalMaterials() throws SQLException {
        return materialDAO.countAll();
    }

    public int getTotalIssuances() throws SQLException {
        String sql = "SELECT COUNT(*) FROM issuances";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}