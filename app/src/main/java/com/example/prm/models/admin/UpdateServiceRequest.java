package com.example.prm.models.admin;

public class UpdateServiceRequest {
    private String serviceName;
    private int categoryId;
    private double basePrice;
    private int estimatedDuration;
    private String description;
    
    public UpdateServiceRequest(String serviceName, int categoryId, double basePrice, int estimatedDuration, String description) {
        this.serviceName = serviceName;
        this.categoryId = categoryId;
        this.basePrice = basePrice;
        this.estimatedDuration = estimatedDuration;
        this.description = description;
    }
}
