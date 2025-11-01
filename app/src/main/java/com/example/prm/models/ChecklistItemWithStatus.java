package com.example.prm.models;

/**
 * Model that combines ServiceTemplateItem with evaluation result
 * Used for displaying checklist items with their current status
 */
public class ChecklistItemWithStatus {
    private ServiceTemplateItem templateItem;
    private ChecklistResultItem resultItem;
    
    public ChecklistItemWithStatus(ServiceTemplateItem templateItem) {
        this.templateItem = templateItem;
        this.resultItem = null;
    }
    
    public ChecklistItemWithStatus(ServiceTemplateItem templateItem, ChecklistResultItem resultItem) {
        this.templateItem = templateItem;
        this.resultItem = resultItem;
    }
    
    // Getters
    public ServiceTemplateItem getTemplateItem() {
        return templateItem;
    }
    
    public ChecklistResultItem getResultItem() {
        return resultItem;
    }
    
    // Delegate methods for easy access
    public int getPartId() {
        return templateItem != null ? templateItem.getPartId() : 0;
    }
    
    public String getPartName() {
        return templateItem != null ? templateItem.getPartName() : "";
    }
    
    public String getPartNumber() {
        return templateItem != null ? templateItem.getPartNumber() : "";
    }
    
    public String getBrand() {
        return templateItem != null ? templateItem.getBrand() : "";
    }
    
    public double getPrice() {
        return templateItem != null ? templateItem.getPrice() : 0;
    }
    
    // Status methods
    public boolean hasResult() {
        return resultItem != null;
    }
    
    public String getResult() {
        return resultItem != null ? resultItem.getResult() : null;
    }
    
    public boolean isPassed() {
        return resultItem != null && resultItem.isPassed();
    }
    
    public boolean isFailed() {
        return resultItem != null && resultItem.isFailed();
    }
    
    public boolean isPending() {
        return resultItem == null || resultItem.isPending();
    }
    
    public String getDescription() {
        return resultItem != null ? resultItem.getDescription() : "";
    }
}
