package com.example.prm.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class PartsResponse {
    @SerializedName("success")
    private boolean success;
    
    @SerializedName("data")
    private List<Part> data;
    
    @SerializedName("message")
    private String message;
    
    // Constructor
    public PartsResponse() {
    }
    
    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public List<Part> getData() {
        return data;
    }
    
    public void setData(List<Part> data) {
        this.data = data;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
}
