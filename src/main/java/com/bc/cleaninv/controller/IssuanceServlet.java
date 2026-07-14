package com.bc.cleaninv.controller;

import com.bc.cleaninv.dao.CleanerDAO;
import com.bc.cleaninv.dao.MaterialDAO;
import com.bc.cleaninv.model.User;
import com.bc.cleaninv.service.IssuanceService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Owner: Tshifhiwa Muade (Cleaners & Stock Issuance Developer)
 *
 * GET  /issuances              -> history list
 * GET  /issuances?action=new   -> issue-stock form
 * POST /issuances               -> perform the issuance (transactional)
 */
@WebServlet("/issuances")
public class IssuanceServlet extends HttpServlet {

    private final IssuanceService issuanceService = new IssuanceService();
    private final MaterialDAO materialDAO = new MaterialDAO();
    private final CleanerDAO cleanerDAO = new CleanerDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            String action = req.getParameter("action");

            if ("new".equals(action)) {
                req.setAttribute("materials", materialDAO.findAll());
                req.setAttribute("cleaners", cleanerDAO.findAll());
                req.getRequestDispatcher("/WEB-INF/views/issuance-form.jsp").forward(req, resp);
                return;
            }

            req.setAttribute("issuances", issuanceService.getHistory());
            req.getRequestDispatcher("/WEB-INF/views/issuances.jsp").forward(req, resp);

        } catch (SQLException e) {
            req.setAttribute("error", "A database error occurred while loading stock issuance data.");
            req.getRequestDispatcher("/WEB-INF/views/issuances.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            int materialId = Integer.parseInt(req.getParameter("materialId"));
            int cleanerId = Integer.parseInt(req.getParameter("cleanerId"));
            int quantity = Integer.parseInt(req.getParameter("quantity"));

            String validationError = issuanceService.validate(materialId, cleanerId, quantity);
            if (validationError != null) {
                req.setAttribute("error", validationError);
                req.setAttribute("materials", materialDAO.findAll());
                req.setAttribute("cleaners", cleanerDAO.findAll());
                req.getRequestDispatcher("/WEB-INF/views/issuance-form.jsp").forward(req, resp);
                return;
            }

            HttpSession session = req.getSession(false);
            User user = (session != null) ? (User) session.getAttribute("user") : null;
            Integer issuedByUserId = (user != null) ? user.getUserId() : null;

            issuanceService.issueStock(materialId, cleanerId, quantity, issuedByUserId);

            req.setAttribute("success", "Stock issued successfully.");
            req.setAttribute("issuances", issuanceService.getHistory());
            req.getRequestDispatcher("/WEB-INF/views/issuances.jsp").forward(req, resp);

        } catch (NumberFormatException e) {
            req.setAttribute("error", "Please provide valid numeric values.");
            resp.sendRedirect(req.getContextPath() + "/issuances?action=new");
        } catch (SQLException e) {
            req.setAttribute("error", e.getMessage() != null ? e.getMessage() : "Could not issue stock.");
            try {
                req.setAttribute("materials", materialDAO.findAll());
                req.setAttribute("cleaners", cleanerDAO.findAll());
            } catch (SQLException ignored) {
            }
            req.getRequestDispatcher("/WEB-INF/views/issuance-form.jsp").forward(req, resp);
        }
    }
}