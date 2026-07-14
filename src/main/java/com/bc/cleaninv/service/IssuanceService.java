package com.bc.cleaninv.service;

import com.bc.cleaninv.dao.CleanerDAO;
import com.bc.cleaninv.dao.IssuanceDAO;
import com.bc.cleaninv.dao.MaterialDAO;
import com.bc.cleaninv.model.Issuance;
import com.bc.cleaninv.model.Material;
import com.bc.cleaninv.util.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Owner: Tshifhiwa Muade (Cleaners & Stock Issuance Developer)
 *
 * This is the core business-logic class for the whole module.
 * issueStock() is the transactional method: it checks stock, deducts
 * it, and records the issuance, all inside one JDBC transaction so
 * a failure at any step rolls back everything.
 */
public class IssuanceService {

    private final MaterialDAO materialDAO = new MaterialDAO();
    private final CleanerDAO cleanerDAO = new CleanerDAO();
    private final IssuanceDAO issuanceDAO = new IssuanceDAO();

    public List<Issuance> getHistory() throws SQLException {
        return issuanceDAO.findAll();
    }

    public List<Issuance> filterHistory(Integer cleanerId, Integer materialId,
                                         String fromDate, String toDate) throws SQLException {
        return issuanceDAO.filter(cleanerId, materialId, fromDate, toDate);
    }

    public List<Issuance> getRecent(int limit) throws SQLException {
        return issuanceDAO.findRecent(limit);
    }

    public List<Object[]> getMaterialUsageSummary() throws SQLException {
        return issuanceDAO.materialUsageSummary();
    }

    /**
     * @return null if the request is valid, otherwise a human-readable
     * error message. Checked BEFORE issueStock() so the servlet can show
     * a friendly message without needing to catch a business exception.
     */
    public String validate(int materialId, int cleanerId, int quantity) throws SQLException {
        if (quantity <= 0) {
            return "Quantity issued must be greater than zero.";
        }
        Material material = materialDAO.findById(materialId);
        if (material == null) {
            return "Selected material does not exist.";
        }
        if (!cleanerDAO.exists(cleanerId)) {
            return "Selected cleaner does not exist.";
        }
        if (quantity > material.getQuantity()) {
            return "Cannot issue " + quantity + " " + material.getUnit()
                    + " — only " + material.getQuantity() + " in stock.";
        }
        return null;
    }

    /**
     * Transactionally records an issuance and deducts stock.
     * Call validate() first in the servlet for a friendly error message;
     * this method still re-checks stock itself inside the transaction as
     * a safety net against race conditions (e.g. two people issuing the
     * same material at the same time).
     */
    public void issueStock(int materialId, int cleanerId, int quantity, Integer issuedByUserId)
            throws SQLException {

        Connection conn = DBConnection.getConnection();
        try {
            conn.setAutoCommit(false);

            Material material = materialDAO.findById(materialId);
            if (material == null) {
                throw new IllegalStateException("Selected material does not exist.");
            }
            if (quantity > material.getQuantity()) {
                throw new IllegalStateException(
                        "Cannot issue " + quantity + " " + material.getUnit()
                                + " — only " + material.getQuantity() + " in stock.");
            }

            Issuance issuance = new Issuance();
            issuance.setMaterialId(materialId);
            issuance.setCleanerId(cleanerId);
            issuance.setQuantityIssued(quantity);
            issuance.setIssuedBy(issuedByUserId);

            issuanceDAO.insert(issuance, conn);
            materialDAO.deductStock(materialId, quantity, conn);

            conn.commit();

        } catch (SQLException | IllegalStateException e) {
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            if (e instanceof SQLException se) {
                throw se;
            }
            // wrap the business-rule failure so the servlet can catch one type
            throw new SQLException(e.getMessage(), e);

        } finally {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException closeEx) {
                closeEx.printStackTrace();
            }
        }
    }
}