package com.example.prm.models;

import com.google.gson.annotations.SerializedName;

public class InvoiceResponse {
    @SerializedName(value = "invoiceId", alternate = {"InvoiceId", "invoiceID"})
    private int invoiceId;
    
    @SerializedName(value = "bookingId", alternate = {"BookingId", "bookingID"})
    private int bookingId;
    
    @SerializedName("totalAmount")
    private double totalAmount;
    
    @SerializedName("serviceFee")
    private double serviceFee;
    
    @SerializedName("partsCost")
    private double partsCost;
    
    @SerializedName("discount")
    private double discount;
    
    @SerializedName("tax")
    private double tax;
    
    @SerializedName("status")
    private String status; // "PENDING", "PAID"
    
    @SerializedName("createdAt")
    private String createdAt;
    
    @SerializedName("paymentMethod")
    private String paymentMethod;
    
    @SerializedName("notes")
    private String notes;
    
    // Constructor
    public InvoiceResponse() {
    }
    
    // Getters and Setters
    public int getInvoiceId() {
        return invoiceId;
    }
    
    public void setInvoiceId(int invoiceId) {
        this.invoiceId = invoiceId;
    }
    
    public int getBookingId() {
        return bookingId;
    }
    
    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }
    
    public double getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public double getServiceFee() {
        return serviceFee;
    }
    
    public void setServiceFee(double serviceFee) {
        this.serviceFee = serviceFee;
    }
    
    public double getPartsCost() {
        return partsCost;
    }
    
    public void setPartsCost(double partsCost) {
        this.partsCost = partsCost;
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
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    // Helper methods
    public boolean isPaid() {
        return "PAID".equalsIgnoreCase(status);
    }
    
    public boolean isPending() {
        return "PENDING".equalsIgnoreCase(status);
    }
    
    public double getSubtotal() {
        return serviceFee + partsCost;
    }
    
    public double getFinalAmount() {
        return getSubtotal() - discount + tax;
    }
}
