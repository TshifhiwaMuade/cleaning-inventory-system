package com.bc.cleaninv.service;

import com.bc.cleaninv.dao.ReportDAO;
import com.bc.cleaninv.model.Material;
import com.bc.cleaninv.model.Issuance;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReportService {

    private final ReportDAO reportDAO = new ReportDAO();

    public List<Material> getInventoryReport() throws SQLException {
        return reportDAO.getInventoryReport();
    }

    public List<Material> getLowStockReport() throws SQLException {
        return reportDAO.getLowStockReport();
    }

    public List<Issuance> getIssuanceHistoryReport() throws SQLException {
        return reportDAO.getIssuanceHistoryReport();
    }

    public List<Object[]> getMaterialUsageReport() throws SQLException {
        return reportDAO.getMaterialUsageReport();
    }

    public int getTotalMaterials() throws SQLException {
        return reportDAO.getTotalMaterials();
    }

    public int getTotalIssuances() throws SQLException {
        return reportDAO.getTotalIssuances();
    }

    public String getGeneratedTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}