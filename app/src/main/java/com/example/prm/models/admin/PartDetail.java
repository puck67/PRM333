package com.example.prm.models.admin;

import java.io.Serializable;

public class PartDetail implements Serializable {
    private int partId;
    private String partName;
    private String partCode;
    private double price;
    private int quantity;
    private int minQuantity;
    private String category;
    
    public PartDetail() {}
    
    public PartDetail(int partId, String partName, String partCode, double price, 
                     int quantity, int minQuantity, String category) {
        this.partId = partId;
        this.partName = partName;
        this.partCode = partCode;
        this.price = price;
        this.quantity = quantity;
        this.minQuantity = minQuantity;
        this.category = category;
    }
    
    public int getPartId() { return partId; }
    public String getPartName() { return partName; }
    public String getPartCode() { return partCode; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public int getMinQuantity() { return minQuantity; }
    public String getCategory() { return category; }
    
    public boolean isLowStock() {
        return quantity <= minQuantity;
    }
}
