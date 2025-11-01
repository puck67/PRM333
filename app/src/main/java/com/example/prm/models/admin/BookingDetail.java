package com.example.prm.models.admin;

import java.io.Serializable;
import java.util.Date;

public class BookingDetail implements Serializable {
    private String bookingCode;
    private String customerName;
    private String vehicleName;
    private String serviceName;
    private String centerName;
    private Date bookingDate;
    private String status;
    
    public BookingDetail() {}
    
    public BookingDetail(String bookingCode, String customerName, String vehicleName,
                        String serviceName, String centerName, Date bookingDate, String status) {
        this.bookingCode = bookingCode;
        this.customerName = customerName;
        this.vehicleName = vehicleName;
        this.serviceName = serviceName;
        this.centerName = centerName;
        this.bookingDate = bookingDate;
        this.status = status;
    }
    
    public String getBookingCode() { return bookingCode; }
    public String getCustomerName() { return customerName; }
    public String getVehicleName() { return vehicleName; }
    public String getServiceName() { return serviceName; }
    public String getCenterName() { return centerName; }
    public Date getBookingDate() { return bookingDate; }
    public String getStatus() { return status; }
}
