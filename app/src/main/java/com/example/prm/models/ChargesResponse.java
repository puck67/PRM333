package com.example.prm.models;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

public class ChargesResponse {
    @SerializedName(value = "bookingId", alternate = {"BookingId", "bookingID"})
    private int bookingId;
    
    @SerializedName("subtotalParts")
    private double subtotalParts;
    
    @SerializedName("serviceFee")
    private double serviceFee;
    
    @SerializedName("discount")
    private double discount;
    
    @SerializedName("tax")
    private double tax;
    
    @SerializedName("total")
    private double total;
    
    @SerializedName("items")
    private List<ChargeItem> items;
    
    // Constructor
    public ChargesResponse() {
        this.items = new ArrayList<>();
    }
    
    // Inner class for charge items
    public static class ChargeItem {
        @SerializedName(value = "partId", alternate = {"PartID", "partID"})
        private int partId;
        
        @SerializedName("partName")
        private String partName;
        
        @SerializedName("partNumber")
        private String partNumber;
        
        @SerializedName("quantity")
        private int quantity;
        
        @SerializedName("unitPrice")
        private double unitPrice;
        
        @SerializedName("subtotal")
        private double subtotal;
        
        @SerializedName("notes")
        private String notes;
        
        // Constructor
        public ChargeItem() {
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
        
        public int getQuantity() {
            return quantity;
        }
        
        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }
        
        public double getUnitPrice() {
            return unitPrice;
        }
        
        public void setUnitPrice(double unitPrice) {
            this.unitPrice = unitPrice;
        }
        
        public double getSubtotal() {
            return subtotal;
        }
        
        public void setSubtotal(double subtotal) {
            this.subtotal = subtotal;
        }
        
        public String getNotes() {
            return notes;
        }
        
        public void setNotes(String notes) {
            this.notes = notes;
        }
    }
    
    // Getters and Setters
    public int getBookingId() {
        return bookingId;
    }
    
    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }
    
    public double getSubtotalParts() {
        return subtotalParts;
    }
    
    public void setSubtotalParts(double subtotalParts) {
        this.subtotalParts = subtotalParts;
    }
    
    public double getServiceFee() {
        return serviceFee;
    }
    
    public void setServiceFee(double serviceFee) {
        this.serviceFee = serviceFee;
    }
    
    public double getDiscount() {
        return discount;
    }
    
    public void setDiscount(double discount) {
        this.discount = discount;
    }
    
    public double getTax() {
        return tax;
    }
    
    public void setTax(double tax) {
        this.tax = tax;
    }
    
    public double getTotal() {
        return total;
    }
    
    public void setTotal(double total) {
        this.total = total;
    }
    
    public List<ChargeItem> getItems() {
        return items;
    }
    
    public void setItems(List<ChargeItem> items) {
        this.items = items != null ? items : new ArrayList<>();
    }
    
    // Helper methods
    public int getTotalItemsCount() {
        return items != null ? items.size() : 0;
    }
    
    public double calculateTotal() {
        return subtotalParts + serviceFee - discount + tax;
    }
    
    public boolean hasDiscount() {
        return discount > 0;
    }
    
    public boolean hasTax() {
        return tax > 0;
    }
}
