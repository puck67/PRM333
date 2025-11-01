package com.example.prm.models;

import com.google.gson.annotations.SerializedName;

public class ChecklistResultItem {
    @SerializedName(value = "resultId", alternate = {"ResultID", "resultID"})
    private int resultId;
    
    @SerializedName(value = "partId", alternate = {"PartID", "partID"})
    private int partId;
    
    @SerializedName("partName")
    private String partName;
    
    @SerializedName("partNumber")
    private String partNumber;
    
    @SerializedName("brand")
    private String brand;
    
    @SerializedName("result")
    private String result; // "PASS", "FAIL", "PENDING", "NA"
    
    @SerializedName("status")
    private String status; // "CHECKED", "PENDING"
    
    @SerializedName("description")
    private String description;
    
    // Constructor
    public ChecklistResultItem() {
    }
    
    // Getters and Setters
    public int getResultId() {
        return resultId;
    }
    
    public void setResultId(int resultId) {
        this.resultId = resultId;
    }
    
    public int getPartId() {
        return partId;
    }
    
    public void setPartId(int partId) {
        this.partId = partId;
    }
    
    public String getPartName() {
        return partName;
    }
    
    public void setPartName(String partName) {
        this.partName = partName;
    }
    
    public String getPartNumber() {
        return partNumber;
    }
    
    public void setPartNumber(String partNumber) {
        this.partNumber = partNumber;
    }
    
    public String getBrand() {
        return brand;
    }
    
    public void setBrand(String brand) {
        this.brand = brand;
    }
    
    public String getResult() {
        return result;
    }
    
    public void setResult(String result) {
        this.result = result;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    // Helper methods
    public boolean isPassed() {
        return "PASS".equalsIgnoreCase(result);
    }
    
    public boolean isFailed() {
        return "FAIL".equalsIgnoreCase(result);
    }
    
    public boolean isPending() {
        return "PENDING".equalsIgnoreCase(result) || result == null || result.isEmpty();
    }
    
    public boolean isChecked() {
        return "CHECKED".equalsIgnoreCase(status);
    }
}
