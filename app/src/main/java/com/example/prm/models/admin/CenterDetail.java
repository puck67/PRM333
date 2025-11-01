package com.example.prm.models.admin;

import java.io.Serializable;

public class CenterDetail implements Serializable {
    private int centerId;
    private String centerName;
    private String address;
    private String city;
    private String phoneNumber;
    private String email;
    private String openingTime;
    private String closingTime;
    private boolean isActive;
    private String managerName;
    
    public int getCenterId() { return centerId; }
    public String getCenterName() { return centerName; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getEmail() { return email; }
    public String getOpeningTime() { return openingTime; }
    public String getClosingTime() { return closingTime; }
    public boolean isActive() { return isActive; }
    public String getManagerName() { return managerName; }
}
