package com.example.prm.models;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

public class ChecklistResponse {
    @SerializedName(value = "checklistId", alternate = {"ChecklistID", "checklistID"})
    private int checklistId;
    
    @SerializedName("bookingId")
    private int bookingId;
    
    @SerializedName("status")
    private String status; // "PENDING", "IN_PROGRESS", "COMPLETED"
    
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("items")
    private List<ChecklistResultItem> items;
    
    @SerializedName("notes")
    private String notes;
    
    // Constructor
    public ChecklistResponse() {
        this.items = new ArrayList<>();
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
    
    public List<ChecklistResultItem> getItems() {
        return items;
    }
    
    public void setItems(List<ChecklistResultItem> items) {
        this.items = items != null ? items : new ArrayList<>();
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    // Helper methods
    public boolean isCompleted() {
        return "COMPLETED".equalsIgnoreCase(status);
    }
    
    public boolean isInProgress() {
        return "IN_PROGRESS".equalsIgnoreCase(status);
    }
    
    public boolean isPending() {
        return "PENDING".equalsIgnoreCase(status);
    }
    
    public int getTotalItems() {
        return items != null ? items.size() : 0;
    }
    
    public int getCheckedItemsCount() {
        if (items == null) return 0;
        int count = 0;
        for (ChecklistResultItem item : items) {
            if (item.isChecked()) count++;
        }
        return count;
    }
    
    public int getPassedItemsCount() {
        if (items == null) return 0;
        int count = 0;
        for (ChecklistResultItem item : items) {
            if (item.isPassed()) count++;
        }
        return count;
    }
    
    public int getFailedItemsCount() {
        if (items == null) return 0;
        int count = 0;
        for (ChecklistResultItem item : items) {
            if (item.isFailed()) count++;
        }
        return count;
    }
    
    public boolean canComplete() {
        // All items must be checked to complete
        if (items == null || items.isEmpty()) return false;
        
        for (ChecklistResultItem item : items) {
            if (item.isPending()) {
                return false;
            }
        }
        return true;
    }
}
