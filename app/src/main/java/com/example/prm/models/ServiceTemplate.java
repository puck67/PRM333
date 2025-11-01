package com.example.prm.models;

import com.google.gson.annotations.SerializedName;

public class ServiceTemplate {
    @SerializedName(value = "templateId", alternate = {"TemplateID", "templateID"})
    private int templateId;
    
    @SerializedName(value = "serviceId", alternate = {"ServiceID", "serviceID"})
    private int serviceId;
    
    @SerializedName("templateName")
    private String templateName;
    
    @SerializedName("description")
    private String description;
    
    @SerializedName("isActive")
    private boolean isActive;
    
    // Getters and Setters
    public int getTemplateId() {
        return templateId;
    }
    
    public void setTemplateId(int templateId) {
        this.templateId = templateId;
    }
    
    public int getServiceId() {
        return serviceId;
    }
    
    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }
    
    public String getTemplateName() {
        return templateName;
    }
    
    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
}
