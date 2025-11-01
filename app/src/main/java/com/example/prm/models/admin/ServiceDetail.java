package com.example.prm.models.admin;

import java.io.Serializable;

public class ServiceDetail implements Serializable {
    private int serviceId;
    private String serviceName;
    private int categoryId;
    private String categoryName;
    private double basePrice;
    private int estimatedDuration;
    private String description;
    private boolean isActive;
    
    public int getServiceId() { return serviceId; }
    public String getServiceName() { return serviceName; }
    public int getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public double getBasePrice() { return basePrice; }
    public int getEstimatedDuration() { return estimatedDuration; }
    public String getDescription() { return description; }
    public boolean isActive() { return isActive; }
}
