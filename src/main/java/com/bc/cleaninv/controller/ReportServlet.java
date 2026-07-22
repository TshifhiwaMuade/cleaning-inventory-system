package com.bc.cleaninv.controller;

import com.bc.cleaninv.service.CleanerService;
import com.bc.cleaninv.service.IssuanceService;
import com.bc.cleaninv.service.MaterialService;
import com.bc.cleaninv.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Owner: Member 5 (Reports & UI/UX Developer)
 *
 * The 4 required reports, each a case in doGet:
 *   ?type=inventory        -> full stock list
 *   ?type=low-stock        -> items at or below reorder level
 *   ?type=issuance-history -> issuances, optionally filtered by cleaner/
 *                             material/date range
 *   ?type=material-usage   -> total quantity issued per material
 *
 * With no ?type it renders the report index.
 */
@WebServlet("/reports")
public class ReportServlet extends HttpServlet {

    private final IssuanceService issuanceService = new IssuanceService();
    private final MaterialService materialService = new MaterialService();
    private final CleanerService cleanerService = new CleanerService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String type = req.getParameter("type");

        try {
            if (ValidationUtil.isBlank(type)) {
                req.setAttribute("reportType", "index");
                forward(req, resp);
                return;
            }

            switch (type) {
                case "inventory" -> {
                    req.setAttribute("reportTitle", "Full Inventory Report");
                    req.setAttribute("materials", materialService.getAll());
                }
                case "low-stock" -> {
                    req.setAttribute("reportTitle", "Low Stock Report");
                    req.setAttribute("materials", materialService.getLowStock());
                }
                case "issuance-history" -> {
                    req.setAttribute("reportTitle", "Stock Issuance History");
                    loadIssuanceHistory(req);
                }
                case "material-usage" -> {
                    req.setAttribute("reportTitle", "Material Usage Summary");
                    req.setAttribute("usage", issuanceService.getMaterialUsageSummary());
                }
                default -> {
                    req.setAttribute("reportType", "index");
                    req.setAttribute("error", "Unknown report type: " + type);
                    forward(req, resp);
                    return;
                }
            }

            req.setAttribute("reportType", type);
            forward(req, resp);

        } catch (SQLException e) {
            req.setAttribute("reportType", "index");
            req.setAttribute("error", "A database error occurred while building the report.");
            forward(req, resp);
        }
    }

    /**
     * Issuance history supports optional filters. Blank values mean
     * "don't filter on this field", so they are passed through as null.
     */
    private void loadIssuanceHistory(HttpServletRequest req) throws SQLException {
        Integer cleanerId  = parseOptionalInt(req.getParameter("cleanerId"));
        Integer materialId = parseOptionalInt(req.getParameter("materialId"));
        String fromDate    = req.getParameter("fromDate");
        String toDate      = req.getParameter("toDate");

        boolean filtered = cleanerId != null || materialId != null
                || !ValidationUtil.isBlank(fromDate)
                || !ValidationUtil.isBlank(toDate);

        req.setAttribute("issuances", filtered
                ? issuanceService.filterHistory(cleanerId, materialId, fromDate, toDate)
                : issuanceService.getHistory());

        // dropdown data for the filter form
        req.setAttribute("materials", materialService.getAll());
        req.setAttribute("cleaners", cleanerService.getAllCleaners());
        req.setAttribute("selectedCleanerId", cleanerId);
        req.setAttribute("selectedMaterialId", materialId);
        req.setAttribute("fromDate", fromDate);
        req.setAttribute("toDate", toDate);
    }

    private Integer parseOptionalInt(String value) {
        if (ValidationUtil.isBlank(value)) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void forward(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/reports.jsp").forward(req, resp);
    }
}
