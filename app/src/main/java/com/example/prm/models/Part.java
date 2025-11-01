package com.example.prm.models;

import com.google.gson.annotations.SerializedName;

public class Part {
    @SerializedName("partId")
    private int partId;
    
    @SerializedName("partName")
    private String partName;
    
    @SerializedName("partNumber")
    private String partNumber;
    
    @SerializedName("brand")
    private String brand;
    
    @SerializedName("unitPrice")
    private double price;
    
    @SerializedName("imageUrl")
    private String imageUrl;
    
    @SerializedName("rating")
    private Double rating;
    
    @SerializedName("isActive")
    private boolean isActive;
    
    @SerializedName("totalStock")
    private Integer totalStock;
    
    // Constructor
    public Part() {
    }
    
    // Getters and Setters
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
    
    public double getPrice() {
        return price;
    }
    
    public void setPrice(double price) {
        this.price = price;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public Double getRating() {
        return rating;
    }
    
    public void setRating(Double rating) {
        this.rating = rating;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    public Integer getTotalStock() {
        return totalStock;
    }
    
    public void setTotalStock(Integer totalStock) {
        this.totalStock = totalStock;
    }
    
    public boolean isInStock() {
        return totalStock != null && totalStock > 0;
    }
}
