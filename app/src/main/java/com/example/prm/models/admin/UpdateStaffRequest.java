package com.example.prm.models.admin;

public class UpdateStaffRequest {
    private String position;
    private String employmentStatus;
    
    public UpdateStaffRequest(String position, String employmentStatus) {
        this.position = position;
        this.employmentStatus = employmentStatus;
    }
    
    public String getPosition() { return position; }
    public String getEmploymentStatus() { return employmentStatus; }
}
