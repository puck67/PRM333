package com.example.prm.models;

import com.google.gson.annotations.SerializedName;

public class VehicleModel {
    @SerializedName("modelId")
    private int modelId;

    @SerializedName("modelName")
    private String modelName;

    @SerializedName("modelCode")
    private String modelCode;

    @SerializedName("description")
    private String description;

    @SerializedName("isActive")
    private boolean isActive;

    // Getters
    public int getModelId() {
        return modelId;
    }

    public String getModelName() {
        return modelName;
    }

    public String getModelCode() {
        return modelCode;
    }

    public String getDescription() {
        return description;
    }

    public boolean isActive() {
        return isActive;
    }

    // Setters
    public void setModelId(int modelId) {
        this.modelId = modelId;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public void setModelCode(String modelCode) {
        this.modelCode = modelCode;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    @Override
    public String toString() {
        return modelName; // Hiển thị tên model trong dropdown
    }
}
