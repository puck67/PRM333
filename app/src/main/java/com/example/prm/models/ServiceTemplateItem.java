package com.example.prm.models;

import com.google.gson.annotations.SerializedName;

public class ServiceTemplateItem {
    @SerializedName(value = "itemId", alternate = {"ItemID", "itemID"})
    private int itemId;
    
    @SerializedName(value = "partId", alternate = {"PartID", "partID"})
    private int partId;
    
    @SerializedName("partName")
    private String partName;
    
    @SerializedName("partNumber")
    private String partNumber;
    
    @SerializedName("brand")
    private String brand;
    
    @SerializedName("price")
    private double price;
    
    @SerializedName("createdAt")
    private String createdAt;
    
    // Getters and Setters
    public int getItemId() {
        return itemId;
    }
    
    public void setItemId(int itemId) {
        this.itemId = itemId;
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
    
    public double getPrice() {
        return price;
    }
    
    public void setPrice(double price) {
        this.price = price;
    }
    
    public String getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
