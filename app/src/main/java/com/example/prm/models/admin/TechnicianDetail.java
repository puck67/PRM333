package com.example.prm.models.admin;

public class TechnicianDetail {
    private int technicianId;
    private int userId;
    private int centerId;
    private String specialization;
    private String position;
    private int yearsOfExperience;
    private boolean isActive;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String centerName;
    
    public int getTechnicianId() { return technicianId; }
    public int getUserId() { return userId; }
    public int getCenterId() { return centerId; }
    public String getSpecialization() { return specialization; }
    public String getPosition() { return position; }
    public int getYearsOfExperience() { return yearsOfExperience; }
    public boolean isActive() { return isActive; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getCenterName() { return centerName; }
}
