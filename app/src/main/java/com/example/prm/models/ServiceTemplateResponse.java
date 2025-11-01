package com.example.prm.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ServiceTemplateResponse {
    @SerializedName("items")
    private List<ServiceTemplate> items;
    
    @SerializedName("total")
    private int total;
    
    // Getters and Setters
    public List<ServiceTemplate> getItems() {
        return items;
    }
    
    public void setItems(List<ServiceTemplate> items) {
        this.items = items;
    }
    
    public int getTotal() {
        return total;
    }
    
    public void setTotal(int total) {
        this.total = total;
    }
}
