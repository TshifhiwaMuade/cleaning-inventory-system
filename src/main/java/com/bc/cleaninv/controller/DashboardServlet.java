package com.bc.cleaninv.controller;

import com.bc.cleaninv.dao.MaterialDAO;
import com.bc.cleaninv.dao.SupplierDAO;
import com.bc.cleaninv.service.CleanerService;
import com.bc.cleaninv.service.IssuanceService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Loads summary information for the dashboard:
 * material totals, low-stock count, supplier and cleaner counts,
 * plus the most recent issuances.
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    /** How many recent issuances to show on the dashboard. */
    private static final int RECENT_ISSUANCE_LIMIT = 5;

    private final MaterialDAO materialDAO = new MaterialDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final CleanerService cleanerService = new CleanerService();
    private final IssuanceService issuanceService = new IssuanceService();

    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws ServletException, IOException {

        try {
            req.setAttribute("totalMaterials", materialDAO.countAll());
            req.setAttribute("lowStockCount", materialDAO.findLowStock().size());
            req.setAttribute("totalSuppliers", supplierDAO.findAll().size());
            req.setAttribute("totalCleaners", cleanerService.countCleaners());
            req.setAttribute("recentIssuances",
                    issuanceService.getRecent(RECENT_ISSUANCE_LIMIT));

            req.getRequestDispatcher(
                    "/WEB-INF/views/dashboard.jsp"
            ).forward(req, resp);

        } catch (SQLException e) {
            e.printStackTrace();

            req.setAttribute(
                    "error",
                    "Could not load dashboard statistics."
            );

            req.getRequestDispatcher(
                    "/WEB-INF/views/dashboard.jsp"
            ).forward(req, resp);
        }
    }
}
