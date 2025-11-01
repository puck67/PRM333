package com.example.prm.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ServiceTemplateItemsResponse {
    @SerializedName("templateId")
    private int templateId;
    
    @SerializedName("templateName")
    private String templateName;
    
    @SerializedName("items")
    private List<ServiceTemplateItem> items;
    
    // Getters and Setters
    public int getTemplateId() {
        return templateId;
    }
    
    public void setTemplateId(int templateId) {
        this.templateId = templateId;
    }
    
    public String getTemplateName() {
        return templateName;
    }
    
    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }
    
    public List<ServiceTemplateItem> getItems() {
        return items;
    }
    
    public void setItems(List<ServiceTemplateItem> items) {
        this.items = items;
    }
}
