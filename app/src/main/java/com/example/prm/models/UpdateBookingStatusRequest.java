package com.example.prm.models;

import com.google.gson.annotations.SerializedName;

public class UpdateBookingStatusRequest {
    @SerializedName("status")
    private String status;
    
    public UpdateBookingStatusRequest(String status) {
        this.status = status;
    }
    
    // Getters and Setters
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
}
