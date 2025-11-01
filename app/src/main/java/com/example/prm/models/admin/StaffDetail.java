package com.example.prm.models.admin;

import java.io.Serializable;

public class StaffDetail implements Serializable {
    private int staffId;
    private int userId;
    private int centerId;
    private String position;
    private String employmentStatus;
    private boolean isActive;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String centerName;
    private double salary;
    private String hiredDate;
    
    public int getStaffId() { return staffId; }
    public int getUserId() { return userId; }
    public int getCenterId() { return centerId; }
    public String getPosition() { return position; }
    public String getEmploymentStatus() { return employmentStatus; }
    public boolean isActive() { return isActive; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getCenterName() { return centerName; }
    public double getSalary() { return salary; }
    public String getHiredDate() { return hiredDate; }
}
