package com.example.prm.models;

import com.google.gson.annotations.SerializedName;

public class CreateBookingRequest {
    @SerializedName("customerId")
    private int customerId;
    
    @SerializedName("vehicleId")
    private int vehicleId;
    
    @SerializedName("centerId")
    private int centerId;
    
    @SerializedName("bookingDate")
    private String bookingDate; // Format: YYYY-MM-DD
    
    @SerializedName("slotId")
    private int slotId;
    
    @SerializedName("serviceId")
    private Integer serviceId; // Nullable
    
    @SerializedName("specialRequests")
    private String specialRequests;
    
    @SerializedName("packageCode")
    private String packageCode; // Nullable, XOR với serviceId

    public CreateBookingRequest() {
        this.specialRequests = "";
    }

    public CreateBookingRequest(int customerId, int vehicleId, int centerId, 
                               String bookingDate, int slotId, 
                               Integer serviceId, String specialRequests) {
        this.customerId = customerId;
        this.vehicleId = vehicleId;
        this.centerId = centerId;
        this.bookingDate = bookingDate;
        this.slotId = slotId;
        this.serviceId = serviceId;
        this.specialRequests = specialRequests;
        this.packageCode = null;
    }

    // Getters and Setters
    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public int getCenterId() {
        return centerId;
    }

    public void setCenterId(int centerId) {
        this.centerId = centerId;
    }

    public String getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(String bookingDate) {
        this.bookingDate = bookingDate;
    }

    public int getSlotId() {
        return slotId;
    }

    public void setSlotId(int slotId) {
        this.slotId = slotId;
    }

    public Integer getServiceId() {
        return serviceId;
    }

    public void setServiceId(Integer serviceId) {
        this.serviceId = serviceId;
    }

    public String getSpecialRequests() {
        return specialRequests;
    }

    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
    }

    public String getPackageCode() {
        return packageCode;
    }

    public void setPackageCode(String packageCode) {
        this.packageCode = packageCode;
    }

    @Override
    public String toString() {
        return "CreateBookingRequest{" +
                "customerId=" + customerId +
                ", vehicleId=" + vehicleId +
                ", centerId=" + centerId +
                ", bookingDate='" + bookingDate + '\'' +
                ", slotId=" + slotId +
                ", serviceId=" + serviceId +
                ", specialRequests='" + specialRequests + '\'' +
                ", packageCode='" + packageCode + '\'' +
                '}';
    }
}
