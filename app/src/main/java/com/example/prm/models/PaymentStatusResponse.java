package com.example.prm.models;

import com.google.gson.annotations.SerializedName;

public class PaymentStatusResponse {
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("bookingId")
    private int bookingId;
    
    @SerializedName("invoiceId")
    private Integer invoiceId;
    
    @SerializedName("isPaid")
    private boolean isPaid;
    
    @SerializedName("status")
    private String status;
    
    @SerializedName("totalAmount")
    private Double totalAmount;
    
    @SerializedName("totalPaid")
    private Double totalPaid;
    
    @SerializedName("message")
    private String message;
    
    // Getters
    public boolean isSuccess() { return success; }
    public int getBookingId() { return bookingId; }
    public Integer getInvoiceId() { return invoiceId; }
    public boolean isPaid() { return isPaid; }
    public String getStatus() { return status; }
    public Double getTotalAmount() { return totalAmount; }
    public Double getTotalPaid() { return totalPaid; }
    public String getMessage() { return message; }
}
