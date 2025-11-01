package com.example.prm.models;

import com.google.gson.annotations.SerializedName;

public class TechnicianBooking {
    @SerializedName("bookingId")
    private int bookingId;
    
    @SerializedName("bookingCode")
    private String bookingCode;
    
    @SerializedName("status")
    private String status;
    
    @SerializedName("serviceId")
    private int serviceId;
    
    @SerializedName("serviceName")
    private String serviceName;
    
    @SerializedName("centerId")
    private int centerId;
    
    @SerializedName("centerName")
    private String centerName;
    
    @SerializedName("slotId")
    private int slotId;
    
    @SerializedName("slotTime")
    private String slotTime;
    
    @SerializedName("customerName")
    private String customerName;
    
    @SerializedName("customerPhone")
    private String customerPhone;
    
    @SerializedName("vehiclePlate")
    private String vehiclePlate;
    
    @SerializedName("workOrderId")
    private Integer workOrderId;
    
    @SerializedName("workOrderStatus")
    private String workOrderStatus;
    
    @SerializedName("workStartTime")
    private String workStartTime;
    
    @SerializedName("workEndTime")
    private String workEndTime;

    // Getters and Setters
    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public String getBookingCode() {
        return bookingCode;
    }

    public void setBookingCode(String bookingCode) {
        this.bookingCode = bookingCode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getServiceId() {
        return serviceId;
    }

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public int getCenterId() {
        return centerId;
    }

    public void setCenterId(int centerId) {
        this.centerId = centerId;
    }

    public String getCenterName() {
        return centerName;
    }

    public void setCenterName(String centerName) {
        this.centerName = centerName;
    }

    public int getSlotId() {
        return slotId;
    }

    public void setSlotId(int slotId) {
        this.slotId = slotId;
    }

    public String getSlotTime() {
        return slotTime;
    }

    public void setSlotTime(String slotTime) {
        this.slotTime = slotTime;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getVehiclePlate() {
        return vehiclePlate;
    }

    public void setVehiclePlate(String vehiclePlate) {
        this.vehiclePlate = vehiclePlate;
    }

    public Integer getWorkOrderId() {
        return workOrderId;
    }

    public void setWorkOrderId(Integer workOrderId) {
        this.workOrderId = workOrderId;
    }

    public String getWorkOrderStatus() {
        return workOrderStatus;
    }

    public void setWorkOrderStatus(String workOrderStatus) {
        this.workOrderStatus = workOrderStatus;
    }

    public String getWorkStartTime() {
        return workStartTime;
    }

    public void setWorkStartTime(String workStartTime) {
        this.workStartTime = workStartTime;
    }

    public String getWorkEndTime() {
        return workEndTime;
    }

    public void setWorkEndTime(String workEndTime) {
        this.workEndTime = workEndTime;
    }

    // Helper method to get status color
    public int getStatusColor() {
        if (status == null) return android.graphics.Color.GRAY;
        
        switch (status.toUpperCase()) {
            case "PENDING":
                return android.graphics.Color.parseColor("#FFA500"); // Orange
            case "CONFIRMED":
                return android.graphics.Color.parseColor("#4CAF50"); // Green
            case "IN_PROGRESS":
                return android.graphics.Color.parseColor("#2196F3"); // Blue
            case "COMPLETED":
                return android.graphics.Color.parseColor("#8BC34A"); // Light Green
            case "CANCELLED":
                return android.graphics.Color.parseColor("#F44336"); // Red
            default:
                return android.graphics.Color.GRAY;
        }
    }

    // Helper method to get Vietnamese status
    public String getStatusVietnamese() {
        if (status == null) return "Không xác định";
        
        switch (status.toUpperCase()) {
            case "PENDING":
                return "Chờ xử lý";
            case "CONFIRMED":
                return "Đã xác nhận";
            case "IN_PROGRESS":
                return "Đang thực hiện";
            case "COMPLETED":
                return "Hoàn thành";
            case "CANCELLED":
                return "Đã hủy";
            default:
                return status;
        }
    }
}
