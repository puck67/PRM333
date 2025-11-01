package com.example.prm.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class BookingHistory {
    @SerializedName("bookingId")
    private int bookingId;

    @SerializedName("bookingCode")
    private String bookingCode;

    @SerializedName("bookingDate")
    private String bookingDate;

    @SerializedName("status")
    private String status;

    @SerializedName("centerInfo")
    private CenterInfo centerInfo;

    @SerializedName("vehicleInfo")
    private VehicleInfo vehicleInfo;

    @SerializedName("serviceInfo")
    private BookingServiceInfo serviceInfo;

    @SerializedName("technicianInfo")
    private TechnicianInfo technicianInfo;

    @SerializedName("timeSlotInfo")
    private TimeSlotInfo timeSlotInfo;

    @SerializedName("costInfo")
    private CostInfo costInfo;

    @SerializedName("partsUsed")
    private List<PartUsedInfo> partsUsed;

    @SerializedName("workOrderInfo")
    private WorkOrderInfo workOrderInfo;

    @SerializedName("paymentInfo")
    private PaymentInfo paymentInfo;

    @SerializedName("timeline")
    private List<StatusTimelineInfo> timeline;

    @SerializedName("createdAt")
    private String createdAt;

    @SerializedName("updatedAt")
    private String updatedAt;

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

    public String getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(String bookingDate) {
        this.bookingDate = bookingDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public CenterInfo getCenterInfo() {
        return centerInfo;
    }

    public void setCenterInfo(CenterInfo centerInfo) {
        this.centerInfo = centerInfo;
    }

    public VehicleInfo getVehicleInfo() {
        return vehicleInfo;
    }

    public void setVehicleInfo(VehicleInfo vehicleInfo) {
        this.vehicleInfo = vehicleInfo;
    }

    public BookingServiceInfo getServiceInfo() {
        return serviceInfo;
    }

    public void setServiceInfo(BookingServiceInfo serviceInfo) {
        this.serviceInfo = serviceInfo;
    }

    public TechnicianInfo getTechnicianInfo() {
        return technicianInfo;
    }

    public void setTechnicianInfo(TechnicianInfo technicianInfo) {
        this.technicianInfo = technicianInfo;
    }

    public TimeSlotInfo getTimeSlotInfo() {
        return timeSlotInfo;
    }

    public void setTimeSlotInfo(TimeSlotInfo timeSlotInfo) {
        this.timeSlotInfo = timeSlotInfo;
    }

    public CostInfo getCostInfo() {
        return costInfo;
    }

    public void setCostInfo(CostInfo costInfo) {
        this.costInfo = costInfo;
    }

    public List<PartUsedInfo> getPartsUsed() {
        return partsUsed;
    }

    public void setPartsUsed(List<PartUsedInfo> partsUsed) {
        this.partsUsed = partsUsed;
    }

    public WorkOrderInfo getWorkOrderInfo() {
        return workOrderInfo;
    }

    public void setWorkOrderInfo(WorkOrderInfo workOrderInfo) {
        this.workOrderInfo = workOrderInfo;
    }

    public PaymentInfo getPaymentInfo() {
        return paymentInfo;
    }

    public void setPaymentInfo(PaymentInfo paymentInfo) {
        this.paymentInfo = paymentInfo;
    }

    public List<StatusTimelineInfo> getTimeline() {
        return timeline;
    }

    public void setTimeline(List<StatusTimelineInfo> timeline) {
        this.timeline = timeline;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Helper methods
    public String getStatusDisplay() {
        switch (status) {
            case "PENDING": return "Chờ xác nhận";
            case "CONFIRMED": return "Đã xác nhận";
            case "IN_PROGRESS": return "Đang thực hiện";
            case "COMPLETED": return "Hoàn thành";
            case "CANCELLED": return "Đã hủy";
            default: return status;
        }
    }

    public int getStatusColor() {
        switch (status) {
            case "PENDING": return 0xFFFFA726; // Orange
            case "CONFIRMED": return 0xFF42A5F5; // Blue
            case "IN_PROGRESS": return 0xFF9C27B0; // Purple
            case "COMPLETED": return 0xFF4CAF50; // Green
            case "CANCELLED": return 0xFFEF5350; // Red
            default: return 0xFF757575; // Gray
        }
    }

    // Nested classes
    public static class CenterInfo {
        @SerializedName("centerId")
        private int centerId;

        @SerializedName("centerName")
        private String centerName;

        @SerializedName("centerAddress")
        private String centerAddress;

        @SerializedName("phoneNumber")
        private String phoneNumber;

        public int getCenterId() {
            return centerId;
        }

        public String getCenterName() {
            return centerName;
        }

        public String getCenterAddress() {
            return centerAddress;
        }

        public String getPhoneNumber() {
            return phoneNumber;
        }
    }

    public static class VehicleInfo {
        @SerializedName("vehicleId")
        private int vehicleId;

        @SerializedName("licensePlate")
        private String licensePlate;

        @SerializedName("vin")
        private String vin;

        @SerializedName("modelName")
        private String modelName;

        @SerializedName("year")
        private Integer year;

        public int getVehicleId() {
            return vehicleId;
        }

        public String getLicensePlate() {
            return licensePlate;
        }

        public String getVin() {
            return vin;
        }

        public String getModelName() {
            return modelName;
        }

        public Integer getYear() {
            return year;
        }

        public String getDisplayName() {
            return (modelName != null ? modelName : "Xe") + " - " + licensePlate;
        }
    }

    public static class BookingServiceInfo {
        @SerializedName("serviceId")
        private int serviceId;

        @SerializedName("serviceName")
        private String serviceName;

        @SerializedName("description")
        private String description;

        @SerializedName("basePrice")
        private double basePrice;

        @SerializedName("estimatedDuration")
        private Integer estimatedDuration;

        public int getServiceId() {
            return serviceId;
        }

        public String getServiceName() {
            return serviceName;
        }

        public String getDescription() {
            return description;
        }

        public double getBasePrice() {
            return basePrice;
        }

        public Integer getEstimatedDuration() {
            return estimatedDuration;
        }
    }

    public static class TechnicianInfo {
        @SerializedName("technicianId")
        private int technicianId;

        @SerializedName("technicianName")
        private String technicianName;

        @SerializedName("phoneNumber")
        private String phoneNumber;

        @SerializedName("position")
        private String position;

        @SerializedName("rating")
        private Double rating;

        public int getTechnicianId() {
            return technicianId;
        }

        public String getTechnicianName() {
            return technicianName;
        }

        public String getPhoneNumber() {
            return phoneNumber;
        }

        public String getPosition() {
            return position;
        }

        public Double getRating() {
            return rating;
        }
    }

    public static class TimeSlotInfo {
        @SerializedName("slotId")
        private int slotId;

        @SerializedName("startTime")
        private String startTime;

        @SerializedName("endTime")
        private String endTime;

        public int getSlotId() {
            return slotId;
        }

        public String getStartTime() {
            return startTime;
        }

        public String getEndTime() {
            return endTime;
        }

        public String getTimeRange() {
            return startTime + " - " + endTime;
        }
    }

    public static class CostInfo {
        @SerializedName("serviceCost")
        private double serviceCost;

        @SerializedName("partsCost")
        private double partsCost;

        @SerializedName("totalCost")
        private double totalCost;

        @SerializedName("discount")
        private double discount;

        @SerializedName("finalCost")
        private double finalCost;

        public double getServiceCost() {
            return serviceCost;
        }

        public double getPartsCost() {
            return partsCost;
        }

        public double getTotalCost() {
            return totalCost;
        }

        public double getDiscount() {
            return discount;
        }

        public double getFinalCost() {
            return finalCost;
        }
    }

    public static class PartUsedInfo {
        @SerializedName("partId")
        private int partId;

        @SerializedName("partName")
        private String partName;

        @SerializedName("partNumber")
        private String partNumber;

        @SerializedName("quantity")
        private int quantity;

        @SerializedName("unitPrice")
        private double unitPrice;

        @SerializedName("totalPrice")
        private double totalPrice;

        public int getPartId() {
            return partId;
        }

        public String getPartName() {
            return partName;
        }

        public String getPartNumber() {
            return partNumber;
        }

        public int getQuantity() {
            return quantity;
        }

        public double getUnitPrice() {
            return unitPrice;
        }

        public double getTotalPrice() {
            return totalPrice;
        }
    }

    public static class WorkOrderInfo {
        @SerializedName("workOrderId")
        private int workOrderId;

        @SerializedName("workOrderNumber")
        private String workOrderNumber;

        @SerializedName("actualDuration")
        private Integer actualDuration;

        @SerializedName("workPerformed")
        private String workPerformed;

        @SerializedName("customerComplaints")
        private String customerComplaints;

        @SerializedName("initialMileage")
        private Integer initialMileage;

        @SerializedName("finalMileage")
        private Integer finalMileage;

        @SerializedName("startTime")
        private String startTime;

        @SerializedName("endTime")
        private String endTime;

        public int getWorkOrderId() {
            return workOrderId;
        }

        public String getWorkOrderNumber() {
            return workOrderNumber;
        }

        public Integer getActualDuration() {
            return actualDuration;
        }

        public String getWorkPerformed() {
            return workPerformed;
        }

        public String getCustomerComplaints() {
            return customerComplaints;
        }

        public Integer getInitialMileage() {
            return initialMileage;
        }

        public Integer getFinalMileage() {
            return finalMileage;
        }

        public String getStartTime() {
            return startTime;
        }

        public String getEndTime() {
            return endTime;
        }
    }

    public static class PaymentInfo {
        @SerializedName("paymentId")
        private int paymentId;

        @SerializedName("paymentStatus")
        private String paymentStatus;

        @SerializedName("paymentMethod")
        private String paymentMethod;

        @SerializedName("paidAt")
        private String paidAt;

        @SerializedName("amount")
        private double amount;

        public int getPaymentId() {
            return paymentId;
        }

        public String getPaymentStatus() {
            return paymentStatus;
        }

        public String getPaymentMethod() {
            return paymentMethod;
        }

        public String getPaidAt() {
            return paidAt;
        }

        public double getAmount() {
            return amount;
        }
    }

    public static class StatusTimelineInfo {
        @SerializedName("status")
        private String status;

        @SerializedName("timestamp")
        private String timestamp;

        @SerializedName("note")
        private String note;

        public String getStatus() {
            return status;
        }

        public String getTimestamp() {
            return timestamp;
        }

        public String getNote() {
            return note;
        }
    }
}
