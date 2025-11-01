package com.example.prm.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TimeSlot {
    @SerializedName("slotId")
    private int slotId;
    
    @SerializedName("slotTime")
    private String slotTime; // "08:00"
    
    @SerializedName("slotLabel")
    private String slotLabel; // "Slot 1"
    
    @SerializedName("isAvailable")
    private boolean isAvailable;
    
    @SerializedName("availableTechniciansCount")
    private int availableTechniciansCount;
    
    @SerializedName("totalTechnicians")
    private int totalTechnicians;
    
    @SerializedName("availableTechnicians")
    private List<TechnicianAvailability> availableTechnicians;

    public TimeSlot() {}

    public TimeSlot(int slotId, String slotTime, String slotLabel, boolean isAvailable, 
                   List<TechnicianAvailability> availableTechnicians) {
        this.slotId = slotId;
        this.slotTime = slotTime;
        this.slotLabel = slotLabel;
        this.isAvailable = isAvailable;
        this.availableTechnicians = availableTechnicians;
    }

    // Getters and Setters
    public int getSlotId() {
        return slotId;
    }

    public void setSlotId(int slotId) {
        this.slotId = slotId;
    }

    public String getSlotTime() {
        return slotTime;
    }

    public void setSlotTime(String slotTime) {
        this.slotTime = slotTime;
    }

    public String getSlotLabel() {
        return slotLabel;
    }

    public void setSlotLabel(String slotLabel) {
        this.slotLabel = slotLabel;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public int getAvailableTechniciansCount() {
        return availableTechniciansCount;
    }

    public void setAvailableTechniciansCount(int availableTechniciansCount) {
        this.availableTechniciansCount = availableTechniciansCount;
    }

    public int getTotalTechnicians() {
        return totalTechnicians;
    }

    public void setTotalTechnicians(int totalTechnicians) {
        this.totalTechnicians = totalTechnicians;
    }

    public List<TechnicianAvailability> getAvailableTechnicians() {
        return availableTechnicians;
    }

    public void setAvailableTechnicians(List<TechnicianAvailability> availableTechnicians) {
        this.availableTechnicians = availableTechnicians;
    }

    public String getDisplayTime() {
        if (slotTime != null) {
            // Backend returns only slotTime (e.g. "08:00")
            // We can derive end time by adding 1 hour
            try {
                String[] parts = slotTime.split(":");
                int hour = Integer.parseInt(parts[0]);
                int minute = Integer.parseInt(parts[1]);
                int endHour = hour + 1;
                return String.format("%s - %02d:%02d", slotTime, endHour, minute);
            } catch (Exception e) {
                return slotTime;
            }
        }
        return "";
    }

    public String getAvailabilityDisplay() {
        return availableTechniciansCount + "/" + totalTechnicians;
    }

    @Override
    public String toString() {
        return "TimeSlot{" +
                "slotId=" + slotId +
                ", slotTime='" + slotTime + '\'' +
                ", slotLabel='" + slotLabel + '\'' +
                ", isAvailable=" + isAvailable +
                ", availableTechnicians=" + (availableTechnicians != null ? availableTechnicians.size() : 0) +
                '}';
    }
}
