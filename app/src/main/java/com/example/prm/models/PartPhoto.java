package com.example.prm.models;

import com.google.gson.annotations.SerializedName;

public class PartPhoto {
    @SerializedName("partId")
    private int partId;
    
    @SerializedName("bookingId")
    private int bookingId;
    
    @SerializedName("beforePhotoPath")
    private String beforePhotoPath;
    
    @SerializedName("afterPhotoPath")
    private String afterPhotoPath;
    
    @SerializedName("beforePhotoBase64")
    private String beforePhotoBase64;
    
    @SerializedName("afterPhotoBase64")
    private String afterPhotoBase64;
    
    @SerializedName("timestamp")
    private long timestamp;
    
    public PartPhoto() {
        this.timestamp = System.currentTimeMillis();
    }
    
    public PartPhoto(int partId, int bookingId) {
        this.partId = partId;
        this.bookingId = bookingId;
        this.timestamp = System.currentTimeMillis();
    }
    
    // Getters and Setters
    public int getPartId() {
        return partId;
    }
    
    public void setPartId(int partId) {
        this.partId = partId;
    }
    
    public int getBookingId() {
        return bookingId;
    }
    
    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }
    
    public String getBeforePhotoPath() {
        return beforePhotoPath;
    }
    
    public void setBeforePhotoPath(String beforePhotoPath) {
        this.beforePhotoPath = beforePhotoPath;
    }
    
    public String getAfterPhotoPath() {
        return afterPhotoPath;
    }
    
    public void setAfterPhotoPath(String afterPhotoPath) {
        this.afterPhotoPath = afterPhotoPath;
    }
    
    public String getBeforePhotoBase64() {
        return beforePhotoBase64;
    }
    
    public void setBeforePhotoBase64(String beforePhotoBase64) {
        this.beforePhotoBase64 = beforePhotoBase64;
    }
    
    public String getAfterPhotoBase64() {
        return afterPhotoBase64;
    }
    
    public void setAfterPhotoBase64(String afterPhotoBase64) {
        this.afterPhotoBase64 = afterPhotoBase64;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    public boolean hasBeforePhoto() {
        return beforePhotoPath != null && !beforePhotoPath.isEmpty();
    }
    
    public boolean hasAfterPhoto() {
        return afterPhotoPath != null && !afterPhotoPath.isEmpty();
    }
}
