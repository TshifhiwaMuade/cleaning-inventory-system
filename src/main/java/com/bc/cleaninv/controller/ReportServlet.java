package com.bc.cleaninv.controller;

import com.bc.cleaninv.model.Material;
import com.bc.cleaninv.model.Issuance;
import com.bc.cleaninv.service.ReportService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Owner: Member 5 (Reports & UI/UX Developer)
 *
 * TODO: build the 4 required reports, each as its own case in doGet
 * (or split into 4 servlets if you prefer — either is fine):
 *   ?type=inventory        -> full stock list (reuse MaterialDAO.findAll())
 *   ?type=low-stock        -> reuse MaterialDAO.findLowStock()
 *   ?type=issuance-history -> needs IssuanceDAO.findAll() with joins to
 *                              material name + cleaner name (once M4 builds it)
 *   ?type=material-usage   -> aggregate SUM(quantity_issued) GROUP BY material
 *                              from the issuances table
 *
 * Route convention:
 *   GET /reports?type=inventory
 */
@WebServlet("/reports")
public class ReportServlet extends HttpServlet {

    private final ReportService reportService = new ReportService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String type = req.getParameter("type");
        
        try {
            // If no type specified, show report dashboard
            if (type == null || type.isEmpty()) {
                req.setAttribute("totalMaterials", reportService.getTotalMaterials());
                req.setAttribute("totalIssuances", reportService.getTotalIssuances());
                req.setAttribute("generatedAt", reportService.getGeneratedTimestamp());
                req.getRequestDispatcher("/WEB-INF/views/reports/dashboard.jsp").forward(req, resp);
                return;
            }

            // Handle specific report types
            switch (type) {
                case "inventory":
                    List<Material> inventory = reportService.getInventoryReport();
                    req.setAttribute("reportTitle", "Inventory Report");
                    req.setAttribute("data", inventory);
                    req.setAttribute("columns", new String[]{"Name", "Supplier", "Unit", "Quantity", "Reorder Level", "Status"});
                    req.setAttribute("generatedAt", reportService.getGeneratedTimestamp());
                    req.getRequestDispatcher("/WEB-INF/views/reports/inventory.jsp").forward(req, resp);
                    break;

                case "low-stock":
                    List<Material> lowStock = reportService.getLowStockReport();
                    req.setAttribute("reportTitle", "Low Stock Report");
                    req.setAttribute("data", lowStock);
                    req.setAttribute("columns", new String[]{"Name", "Supplier", "Unit", "Current Stock", "Reorder Level", "Shortage"});
                    req.setAttribute("generatedAt", reportService.getGeneratedTimestamp());
                    req.getRequestDispatcher("/WEB-INF/views/reports/low-stock.jsp").forward(req, resp);
                    break;

                case "issuance-history":
                    List<Issuance> issuances = reportService.getIssuanceHistoryReport();
                    req.setAttribute("reportTitle", "Issuance History Report");
                    req.setAttribute("data", issuances);
                    req.setAttribute("columns", new String[]{"Date", "Material", "Quantity", "Cleaner", "Issued By"});
                    req.setAttribute("generatedAt", reportService.getGeneratedTimestamp());
                    req.getRequestDispatcher("/WEB-INF/views/reports/issuance-history.jsp").forward(req, resp);
                    break;

                case "material-usage":
                    List<Object[]> usage = reportService.getMaterialUsageReport();
                    req.setAttribute("reportTitle", "Material Usage Report");
                    req.setAttribute("data", usage);
                    req.setAttribute("columns", new String[]{"Material", "Unit", "Total Issued", "Times Issued", "Current Stock"});
                    req.setAttribute("generatedAt", reportService.getGeneratedTimestamp());
                    req.getRequestDispatcher("/WEB-INF/views/reports/material-usage.jsp").forward(req, resp);
                    break;

                default:
                    req.setAttribute("error", "Unknown report type: " + type);
                    req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
                    break;
            }

        } catch (SQLException e) {
            req.setAttribute("error", "Database error: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
        }
    }
}
