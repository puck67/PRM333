package com.example.prm.models;

import com.google.gson.annotations.SerializedName;

public class BookingResponse {
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("message")
    private String message;
    
    @SerializedName("data")
    private BookingData data;

    public BookingResponse() {}

    public BookingResponse(boolean success, String message, BookingData data) {
        this.success = success;
        this.message = message;
        this.data = data;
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

    public BookingData getData() {
        return data;
    }

    public void setData(BookingData data) {
        this.data = data;
    }

    public static class BookingData {
        @SerializedName("bookingId")
        private int bookingId;
        
        @SerializedName("centerId")
        private int centerId;
        
        @SerializedName("centerName")
        private String centerName;
        
        @SerializedName("vehicleId")
        private int vehicleId;
        
        @SerializedName("licensePlate")
        private String licensePlate;
        
        @SerializedName("serviceId")
        private int serviceId;
        
        @SerializedName("serviceName")
        private String serviceName;
        
        @SerializedName("bookingDate")
        private String bookingDate;
        
        @SerializedName("slotTime")
        private String slotTime;
        
        @SerializedName("slotEndTime")
        private String slotEndTime;
        
        @SerializedName("status")
        private String status; // PENDING, CONFIRMED, CANCELLED, COMPLETED
        
        @SerializedName("totalPrice")
        private double totalPrice;
        
        @SerializedName("notes")
        private String notes;
        
        @SerializedName("createdAt")
        private String createdAt;

        public BookingData() {}

        // Getters and Setters
        public int getBookingId() {
            return bookingId;
        }

        public void setBookingId(int bookingId) {
            this.bookingId = bookingId;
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

        public int getVehicleId() {
            return vehicleId;
        }

        public void setVehicleId(int vehicleId) {
            this.vehicleId = vehicleId;
        }

        public String getLicensePlate() {
            return licensePlate;
        }

        public void setLicensePlate(String licensePlate) {
            this.licensePlate = licensePlate;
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

        public String getBookingDate() {
            return bookingDate;
        }

        public void setBookingDate(String bookingDate) {
            this.bookingDate = bookingDate;
        }

        public String getSlotTime() {
            return slotTime;
        }

        public void setSlotTime(String slotTime) {
            this.slotTime = slotTime;
        }

        public String getSlotEndTime() {
            return slotEndTime;
        }

        public void setSlotEndTime(String slotEndTime) {
            this.slotEndTime = slotEndTime;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public double getTotalPrice() {
            return totalPrice;
        }

        public void setTotalPrice(double totalPrice) {
            this.totalPrice = totalPrice;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }

        public String getDisplayTimeSlot() {
            return slotTime + " - " + slotEndTime;
        }
    }
}
