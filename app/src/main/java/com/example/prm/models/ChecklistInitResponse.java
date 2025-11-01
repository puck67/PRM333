package com.example.prm.models;

import com.google.gson.annotations.SerializedName;

public class ChecklistInitResponse {
    @SerializedName("checklistId")
    private int checklistId;
    
    @SerializedName("bookingId")
    private int bookingId;
    
    @SerializedName("status")
    private String status;
    
    @SerializedName("success")
    private boolean success;
    
    // Constructor
    public ChecklistInitResponse() {
    }
    
    // Getters and Setters
    public int getChecklistId() {
        return checklistId;
    }
    
    public void setChecklistId(int checklistId) {
        this.checklistId = checklistId;
    }
    
    public int getBookingId() {
        return bookingId;
    }
    
    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
}
