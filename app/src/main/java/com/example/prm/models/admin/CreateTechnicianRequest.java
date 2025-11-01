package com.example.prm.models.admin;

public class CreateTechnicianRequest {
    private int userId;
    private int centerId;
    private String specialization;
    private String position;
    private int yearsOfExperience;
    
    public CreateTechnicianRequest(int userId, int centerId, String specialization, String position, int yearsOfExperience) {
        this.userId = userId;
        this.centerId = centerId;
        this.specialization = specialization;
        this.position = position;
        this.yearsOfExperience = yearsOfExperience;
    }
}
