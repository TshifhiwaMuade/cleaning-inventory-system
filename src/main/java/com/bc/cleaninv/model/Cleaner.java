package com.bc.cleaninv.model;

/**
 * A cleaner is a staff member who receives issued materials.
 * Maps to the {@code cleaners} table.
 */
public class Cleaner {

    private int cleanerId;
    private String fullName;
    private String employeeNo;
    private String department;
    private String phone;

    public Cleaner() {
    }

    public Cleaner(int cleanerId, String fullName, String employeeNo,
                   String department, String phone) {
        this.cleanerId = cleanerId;
        this.fullName = fullName;
        this.employeeNo = employeeNo;
        this.department = department;
        this.phone = phone;
    }

    public int getCleanerId() { return cleanerId; }
    public void setCleanerId(int cleanerId) { this.cleanerId = cleanerId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmployeeNo() { return employeeNo; }
    public void setEmployeeNo(String employeeNo) { this.employeeNo = employeeNo; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
