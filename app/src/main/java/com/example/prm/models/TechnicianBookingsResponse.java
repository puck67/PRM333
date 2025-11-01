package com.example.prm.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class TechnicianBookingsResponse {
    @SerializedName("technicianId")
    private int technicianId;
    
    @SerializedName("date")
    private String date;
    
    @SerializedName("bookings")
    private List<TechnicianBooking> bookings;

    // Getters and Setters
    public int getTechnicianId() {
        return technicianId;
    }

    public void setTechnicianId(int technicianId) {
        this.technicianId = technicianId;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public List<TechnicianBooking> getBookings() {
        return bookings;
    }

    public void setBookings(List<TechnicianBooking> bookings) {
        this.bookings = bookings;
    }
}
