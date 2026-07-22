package com.bc.cleaninv.model;

/**
 * Owner: Member 5 (Reports & UI/UX Developer)
 *
 * Envelope describing a generated report. The class name must match the
 * file name (Reports.java) or the module will not compile.
 */
public class Reports {

    private String reportType;
    private String generatedAt;
    private Object data;
    private int totalRecords;

    public Reports() {
    }

    public Reports(String reportType, String generatedAt, Object data, int totalRecords) {
        this.reportType = reportType;
        this.generatedAt = generatedAt;
        this.data = data;
        this.totalRecords = totalRecords;
    }

    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }

    public String getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(String generatedAt) { this.generatedAt = generatedAt; }

    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }

    public int getTotalRecords() { return totalRecords; }
    public void setTotalRecords(int totalRecords) { this.totalRecords = totalRecords; }
}
