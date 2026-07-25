package com.bc.cleaninv.service;

import com.bc.cleaninv.dao.CleanerDAO;
import com.bc.cleaninv.model.Cleaner;
import com.bc.cleaninv.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

public class CleanerService {

    private final CleanerDAO cleanerDAO;

    public CleanerService() {
        this.cleanerDAO = new CleanerDAO();
    }

    public List<Cleaner> getAllCleaners() throws SQLException {
        return cleanerDAO.findAll();
    }

    public Cleaner getCleanerById(int cleanerId) throws SQLException {
        if (cleanerId <= 0) {
            throw new IllegalArgumentException("Invalid cleaner ID.");
        }

        return cleanerDAO.findById(cleanerId);
    }

    public List<Cleaner> searchCleaners(String searchTerm) throws SQLException {
        if (ValidationUtil.isBlank(searchTerm)) {
            return cleanerDAO.findAll();
        }

        return cleanerDAO.search(searchTerm);
    }

    public int countCleaners() throws SQLException {
        return cleanerDAO.countAll();
    }

    public void createCleaner(Cleaner cleaner) throws SQLException {
        validateCleaner(cleaner);
        cleanerDAO.insert(cleaner);
    }

    public void updateCleaner(Cleaner cleaner) throws SQLException {
        if (cleaner == null || cleaner.getCleanerId() <= 0) {
            throw new IllegalArgumentException("Invalid cleaner.");
        }

        validateCleaner(cleaner);
        cleanerDAO.update(cleaner);
    }

    public void deleteCleaner(int cleanerId) throws SQLException {
        if (cleanerId <= 0) {
            throw new IllegalArgumentException("Invalid cleaner ID.");
        }

        cleanerDAO.delete(cleanerId);
    }

    private void validateCleaner(Cleaner cleaner) {
        if (cleaner == null) {
            throw new IllegalArgumentException("Cleaner details are required.");
        }

        if (ValidationUtil.isBlank(cleaner.getFullName())) {
            throw new IllegalArgumentException("Cleaner full name is required.");
        }

        if (ValidationUtil.isBlank(cleaner.getEmployeeNo())) {
            throw new IllegalArgumentException("Employee number is required.");
        }

        cleaner.setFullName(cleaner.getFullName().trim());
        cleaner.setEmployeeNo(cleaner.getEmployeeNo().trim());

        if (cleaner.getDepartment() != null) {
            cleaner.setDepartment(cleaner.getDepartment().trim());
        }

        if (cleaner.getPhone() != null) {
            cleaner.setPhone(cleaner.getPhone().trim());
        }
    }
}
