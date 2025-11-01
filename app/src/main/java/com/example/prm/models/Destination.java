package com.example.prm.models;

public class Destination {
    private String country;
    private String city;
    private String imageUrl;
    private double rating;
    private int reviews;
    private boolean isFavorite;
    private Integer vehicleId; // null for mock data, set for real vehicles

    // Constructor with vehicle data mapping
    public Destination(Vehicle vehicle) {
        // Map vehicle data to destination for UI display
        this.country = "Vietnam";
        this.city = vehicle.getLicensePlate() != null ? vehicle.getLicensePlate() : "Unknown";
        this.imageUrl = "";
        this.rating = 5.0;
        this.reviews = vehicle.getCurrentMileage() > 0 ? vehicle.getCurrentMileage() / 100 : 143;
        this.isFavorite = false;
        this.vehicleId = vehicle.getVehicleId();
    }

    // Default constructor for mock data
    public Destination(String country, String city, String imageUrl, double rating, int reviews) {
        this.country = country;
        this.city = city;
        this.imageUrl = imageUrl;
        this.rating = rating;
        this.reviews = reviews;
        this.isFavorite = false;
        this.vehicleId = null; // Mock data has no vehicle
    }

    // Getters and Setters
    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public int getReviews() {
        return reviews;
    }

    public void setReviews(int reviews) {
        this.reviews = reviews;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }
    
    public Integer getVehicleId() {
        return vehicleId;
    }
    
    public void setVehicleId(Integer vehicleId) {
        this.vehicleId = vehicleId;
    }
}
