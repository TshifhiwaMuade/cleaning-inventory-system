package com.bc.cleaninv.model;

import java.sql.Timestamp;

public class Issuance {

    private int issuanceId;
    private int materialId;
    private int cleanerId;
    private int quantityIssued;
    private Integer issuedBy;       // nullable FK to users
    private Timestamp issuedAt;

    // display-only fields populated by joins, not stored directly
    private String materialName;
    private String cleanerName;
    private String issuedByUsername;

    public Issuance() {
    }

    public Issuance(int issuanceId, int materialId, int cleanerId, int quantityIssued,
                     Integer issuedBy, Timestamp issuedAt) {
        this.issuanceId = issuanceId;
        this.materialId = materialId;
        this.cleanerId = cleanerId;
        this.quantityIssued = quantityIssued;
        this.issuedBy = issuedBy;
        this.issuedAt = issuedAt;
    }

    public int getIssuanceId() { return issuanceId; }
    public void setIssuanceId(int issuanceId) { this.issuanceId = issuanceId; }

    public int getMaterialId() { return materialId; }
    public void setMaterialId(int materialId) { this.materialId = materialId; }

    public int getCleanerId() { return cleanerId; }
    public void setCleanerId(int cleanerId) { this.cleanerId = cleanerId; }

    public int getQuantityIssued() { return quantityIssued; }
    public void setQuantityIssued(int quantityIssued) { this.quantityIssued = quantityIssued; }

    public Integer getIssuedBy() { return issuedBy; }
    public void setIssuedBy(Integer issuedBy) { this.issuedBy = issuedBy; }

    public Timestamp getIssuedAt() { return issuedAt; }
    public void setIssuedAt(Timestamp issuedAt) { this.issuedAt = issuedAt; }

    public String getMaterialName() { return materialName; }
    public void setMaterialName(String materialName) { this.materialName = materialName; }

    public String getCleanerName() { return cleanerName; }
    public void setCleanerName(String cleanerName) { this.cleanerName = cleanerName; }

    public String getIssuedByUsername() { return issuedByUsername; }
    public void setIssuedByUsername(String issuedByUsername) { this.issuedByUsername = issuedByUsername; }
}