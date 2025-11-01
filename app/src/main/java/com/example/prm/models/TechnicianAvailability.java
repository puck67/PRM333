package com.example.prm.models;

import com.google.gson.annotations.SerializedName;

public class TechnicianAvailability {
    @SerializedName("technicianSlotId")
    private int technicianSlotId;
    
    @SerializedName("technicianId")
    private int technicianId;
    
    @SerializedName("technicianName")
    private String technicianName;
    
    @SerializedName("isAvailable")
    private boolean isAvailable;
    
    @SerializedName("status")
    private String status;

    public TechnicianAvailability() {}

    public TechnicianAvailability(int technicianId, String technicianName, boolean isAvailable, String status) {
        this.technicianId = technicianId;
        this.technicianName = technicianName;
        this.isAvailable = isAvailable;
        this.status = status;
    }

    // Getters and Setters
    public int getTechnicianSlotId() {
        return technicianSlotId;
    }

    public void setTechnicianSlotId(int technicianSlotId) {
        this.technicianSlotId = technicianSlotId;
    }

    public int getTechnicianId() {
        return technicianId;
    }

    public void setTechnicianId(int technicianId) {
        this.technicianId = technicianId;
    }

    public String getTechnicianName() {
        return technicianName;
    }

    public void setTechnicianName(String technicianName) {
        this.technicianName = technicianName;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "TechnicianAvailability{" +
                "technicianId=" + technicianId +
                ", technicianName='" + technicianName + '\'' +
                ", isAvailable=" + isAvailable +
                ", status='" + status + '\'' +
                '}';
    }
}
