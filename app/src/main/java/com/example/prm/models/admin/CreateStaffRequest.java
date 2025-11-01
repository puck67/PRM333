package com.example.prm.models.admin;

public class CreateStaffRequest {
    private int userId;
    private int centerId;
    private String position;
    private String employmentStatus;
    
    public CreateStaffRequest(int userId, int centerId, String position, String employmentStatus) {
        this.userId = userId;
        this.centerId = centerId;
        this.position = position;
        this.employmentStatus = employmentStatus;
    }
    
    public int getUserId() { return userId; }
    public int getCenterId() { return centerId; }
    public String getPosition() { return position; }
    public String getEmploymentStatus() { return employmentStatus; }
}
