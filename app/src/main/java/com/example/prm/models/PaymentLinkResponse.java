package com.example.prm.models;

import com.google.gson.annotations.SerializedName;

public class PaymentLinkResponse {
    @SerializedName(value = "paymentLink", alternate = {"checkoutUrl"})
    private String paymentLink;
    
    @SerializedName("paymentCode")
    private String paymentCode;
    
    @SerializedName(value = "invoiceId", alternate = {"InvoiceId", "invoiceID"})
    private int invoiceId;
    
    @SerializedName("amount")
    private double amount;
    
    @SerializedName("expiresAt")
    private String expiresAt;
    
    @SerializedName("qrCode")
    private String qrCode;
    
    @SerializedName("orderCode")
    private long orderCode;
    
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("message")
    private String message;
    
    // Constructor
    public PaymentLinkResponse() {
    }
    
    // Getters and Setters
    public String getPaymentLink() {
        return paymentLink;
    }
    
    public void setPaymentLink(String paymentLink) {
        this.paymentLink = paymentLink;
    }
    
    public String getPaymentCode() {
        return paymentCode;
    }
    
    public void setPaymentCode(String paymentCode) {
        this.paymentCode = paymentCode;
    }
    
    public int getInvoiceId() {
        return invoiceId;
    }
    
    public void setInvoiceId(int invoiceId) {
        this.invoiceId = invoiceId;
    }
    
    public double getAmount() {
        return amount;
    }
    
    public void setAmount(double amount) {
        this.amount = amount;
    }
    
    public String getExpiresAt() {
        return expiresAt;
    }
    
    public void setExpiresAt(String expiresAt) {
        this.expiresAt = expiresAt;
    }
    
    public String getQrCode() {
        return qrCode;
    }
    
    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }
    
    public long getOrderCode() {
        return orderCode;
    }
    
    public void setOrderCode(long orderCode) {
        this.orderCode = orderCode;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
}
