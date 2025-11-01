package com.example.prm.models.admin;

public class CreateCenterRequest {
    private String centerName;
    private String address;
    private String city;
    private String phoneNumber;
    private String email;
    private String openingTime;
    private String closingTime;
    
    public CreateCenterRequest(String centerName, String address, String city, String phoneNumber, String email, String openingTime, String closingTime) {
        this.centerName = centerName;
        this.address = address;
        this.city = city;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.openingTime = openingTime;
        this.closingTime = closingTime;
    }
}
