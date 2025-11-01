package com.example.prm.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class BookingHistoryListResponse {
    @SerializedName("bookings")
    private List<BookingHistorySummary> bookings;

    @SerializedName("pagination")
    private PaginationInfo pagination;

    @SerializedName("filters")
    private FilterInfo filters;

    public List<BookingHistorySummary> getBookings() {
        return bookings;
    }

    public PaginationInfo getPagination() {
        return pagination;
    }

    public FilterInfo getFilters() {
        return filters;
    }

    public static class BookingHistorySummary {
        @SerializedName("bookingId")
        private int bookingId;

        @SerializedName("bookingCode")
        private String bookingCode;

        @SerializedName("bookingDate")
        private String bookingDate;

        @SerializedName("status")
        private String status;

        @SerializedName("centerName")
        private String centerName;

        @SerializedName("vehicleInfo")
        private VehicleSummary vehicleInfo;

        @SerializedName("serviceName")
        private String serviceName;

        @SerializedName("technicianName")
        private String technicianName;

        @SerializedName("timeSlotInfo")
        private TimeSlotSummary timeSlotInfo;

        @SerializedName("createdAt")
        private String createdAt;

        public int getBookingId() { return bookingId; }
        public String getBookingCode() { return bookingCode; }
        public String getBookingDate() { return bookingDate; }
        public String getStatus() { return status; }
        public String getCenterName() { return centerName; }
        public VehicleSummary getVehicleInfo() { return vehicleInfo; }
        public String getServiceName() { return serviceName; }
        public String getTechnicianName() { return technicianName; }
        public TimeSlotSummary getTimeSlotInfo() { return timeSlotInfo; }
        public String getCreatedAt() { return createdAt; }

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
                case "PENDING": return 0xFFFFA726;
                case "CONFIRMED": return 0xFF42A5F5;
                case "IN_PROGRESS": return 0xFF9C27B0;
                case "COMPLETED": return 0xFF4CAF50;
                case "CANCELLED": return 0xFFEF5350;
                default: return 0xFF757575;
            }
        }
    }

    public static class VehicleSummary {
        @SerializedName("licensePlate")
        private String licensePlate;

        @SerializedName("modelName")
        private String modelName;

        public String getLicensePlate() { return licensePlate; }
        public String getModelName() { return modelName; }

        public String getDisplayName() {
            return (modelName != null ? modelName : "Xe") + " - " + licensePlate;
        }
    }

    public static class TimeSlotSummary {
        @SerializedName("slotId")
        private int slotId;

        @SerializedName("startTime")
        private String startTime;

        @SerializedName("endTime")
        private String endTime;

        public int getSlotId() { return slotId; }
        public String getStartTime() { return startTime; }
        public String getEndTime() { return endTime; }

        public String getTimeRange() {
            return startTime + " - " + endTime;
        }
    }

    public static class PaginationInfo {
        @SerializedName("currentPage")
        private int currentPage;

        @SerializedName("pageSize")
        private int pageSize;

        @SerializedName("totalItems")
        private int totalItems;

        @SerializedName("totalPages")
        private int totalPages;

        @SerializedName("hasNextPage")
        private boolean hasNextPage;

        @SerializedName("hasPreviousPage")
        private boolean hasPreviousPage;

        public int getCurrentPage() { return currentPage; }
        public int getPageSize() { return pageSize; }
        public int getTotalItems() { return totalItems; }
        public int getTotalPages() { return totalPages; }
        public boolean hasNextPage() { return hasNextPage; }
        public boolean hasPreviousPage() { return hasPreviousPage; }
    }

    public static class FilterInfo {
        @SerializedName("status")
        private String status;

        @SerializedName("fromDate")
        private String fromDate;

        @SerializedName("toDate")
        private String toDate;

        @SerializedName("sortBy")
        private String sortBy;

        @SerializedName("sortOrder")
        private String sortOrder;

        public String getStatus() { return status; }
        public String getFromDate() { return fromDate; }
        public String getToDate() { return toDate; }
        public String getSortBy() { return sortBy; }
        public String getSortOrder() { return sortOrder; }
    }
}
