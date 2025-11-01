package com.example.prm.models.admin;

public class UpdateTechnicianRequest {
    private String specialization;
    private String position;
    private int yearsOfExperience;
    
    public UpdateTechnicianRequest(String specialization, String position, int yearsOfExperience) {
        this.specialization = specialization;
        this.position = position;
        this.yearsOfExperience = yearsOfExperience;
    }
}
