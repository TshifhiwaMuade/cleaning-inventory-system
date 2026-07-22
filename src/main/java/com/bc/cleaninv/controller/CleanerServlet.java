package com.bc.cleaninv.controller;

import com.bc.cleaninv.model.Cleaner;
import com.bc.cleaninv.service.CleanerService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Owner: Member 4 (Cleaners & Stock Issuance Developer)
 *
 * Routes:
 *   GET  /cleaners
 *   GET  /cleaners?action=new
 *   GET  /cleaners?action=edit&id=5
 *   POST /cleaners
 *   GET  /cleaners/delete?id=5
 */
@WebServlet({"/cleaners", "/cleaners/delete"})
public class CleanerServlet extends HttpServlet {

    /** PostgreSQL SQLSTATE for foreign_key_violation. */
    private static final String FK_VIOLATION = "23503";
    /** PostgreSQL SQLSTATE for unique_violation. */
    private static final String UNIQUE_VIOLATION = "23505";

    private final CleanerService cleanerService = new CleanerService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getServletPath();

        try {
            if (path.endsWith("/delete")) {
                int cleanerId = Integer.parseInt(req.getParameter("id"));
                cleanerService.deleteCleaner(cleanerId);

                resp.sendRedirect(req.getContextPath() + "/cleaners");
                return;
            }

            String action = req.getParameter("action");

            if ("new".equals(action)) {
                req.getRequestDispatcher("/WEB-INF/views/cleaner-form.jsp")
                        .forward(req, resp);
                return;
            }

            if ("edit".equals(action)) {
                int cleanerId = Integer.parseInt(req.getParameter("id"));
                Cleaner cleaner = cleanerService.getCleanerById(cleanerId);

                if (cleaner == null) {
                    resp.sendRedirect(req.getContextPath() + "/cleaners");
                    return;
                }

                req.setAttribute("cleaner", cleaner);
                req.getRequestDispatcher("/WEB-INF/views/cleaner-form.jsp")
                        .forward(req, resp);
                return;
            }

            String keyword = req.getParameter("q");

            req.setAttribute("cleaners", cleanerService.searchCleaners(keyword));
            req.setAttribute("keyword", keyword);

            req.getRequestDispatcher("/WEB-INF/views/cleaners.jsp")
                    .forward(req, resp);

        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/cleaners");

        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            loadCleanerList(req, resp);

        } catch (SQLException e) {
            // A cleaner that already has stock issued to them cannot be
            // removed — the issuances FK is ON DELETE RESTRICT.
            if (FK_VIOLATION.equals(e.getSQLState())) {
                req.setAttribute("error",
                        "This cleaner has stock issuances recorded against them "
                                + "and cannot be deleted.");
            } else {
                req.setAttribute("error",
                        "A database error occurred while loading cleaners.");
            }
            loadCleanerList(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Cleaner cleaner = new Cleaner();

        cleaner.setFullName(req.getParameter("fullName"));
        cleaner.setEmployeeNo(req.getParameter("employeeNo"));
        cleaner.setDepartment(req.getParameter("department"));
        cleaner.setPhone(req.getParameter("phone"));

        String cleanerIdParameter = req.getParameter("cleanerId");

        try {
            if (cleanerIdParameter != null && !cleanerIdParameter.isBlank()) {
                cleaner.setCleanerId(Integer.parseInt(cleanerIdParameter));
                cleanerService.updateCleaner(cleaner);
            } else {
                cleanerService.createCleaner(cleaner);
            }

            resp.sendRedirect(req.getContextPath() + "/cleaners");

        } catch (NumberFormatException e) {
            forwardToForm(req, resp, cleaner, "Invalid cleaner ID.");

        } catch (IllegalArgumentException e) {
            forwardToForm(req, resp, cleaner, e.getMessage());

        } catch (SQLException e) {
            // employee_no is UNIQUE in the schema.
            String message = UNIQUE_VIOLATION.equals(e.getSQLState())
                    ? "Employee number '" + cleaner.getEmployeeNo()
                            + "' is already assigned to another cleaner."
                    : "A database error occurred while saving the cleaner.";
            forwardToForm(req, resp, cleaner, message);
        }
    }

    private void forwardToForm(HttpServletRequest req, HttpServletResponse resp,
                               Cleaner cleaner, String message)
            throws ServletException, IOException {

        req.setAttribute("error", message);
        req.setAttribute("cleaner", cleaner);

        req.getRequestDispatcher("/WEB-INF/views/cleaner-form.jsp")
                .forward(req, resp);
    }

    private void loadCleanerList(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            req.setAttribute("cleaners", cleanerService.getAllCleaners());
        } catch (SQLException secondaryException) {
            req.setAttribute("cleaners", List.of());
        }

        req.getRequestDispatcher("/WEB-INF/views/cleaners.jsp")
                .forward(req, resp);
    }
}
