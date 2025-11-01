package com.example.prm.models;

import com.google.gson.annotations.SerializedName;

public class UpdateVehicleRequest {
    
    @SerializedName("color")
    private String color;
    
    @SerializedName("currentMileage")
    private int currentMileage;
    
    @SerializedName("lastServiceDate")
    private String lastServiceDate; // Format: YYYY-MM-DD
    
    public UpdateVehicleRequest(String color, int currentMileage, String lastServiceDate) {
        this.color = color;
        this.currentMileage = currentMileage;
        this.lastServiceDate = lastServiceDate;
    }
    
    // Getters and setters
    public String getColor() {
        return color;
    }
    
    public void setColor(String color) {
        this.color = color;
    }
    
    public int getCurrentMileage() {
        return currentMileage;
    }
    
    public void setCurrentMileage(int currentMileage) {
        this.currentMileage = currentMileage;
    }
    
    public String getLastServiceDate() {
        return lastServiceDate;
    }
    
    public void setLastServiceDate(String lastServiceDate) {
        this.lastServiceDate = lastServiceDate;
    }
}
