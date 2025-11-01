package com.example.prm.models.admin;

import java.io.Serializable;
import java.util.Date;

public class PromotionDetail implements Serializable {
    private String code;
    private String name;
    private String description;
    private double discountValue;
    private String discountType;
    private Date startDate;
    private Date endDate;
    private boolean isActive;
    
    public PromotionDetail() {}
    
    public PromotionDetail(String code, String name, String description,
                          double discountValue, String discountType,
                          Date startDate, Date endDate, boolean isActive) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.discountValue = discountValue;
        this.discountType = discountType;
        this.startDate = startDate;
        this.endDate = endDate;
        this.isActive = isActive;
    }
    
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getDiscountValue() { return discountValue; }
    public String getDiscountType() { return discountType; }
    public Date getStartDate() { return startDate; }
    public Date getEndDate() { return endDate; }
    public boolean isActive() { return isActive; }
    
    public boolean isExpired() {
        return new Date().after(endDate);
    }
}
