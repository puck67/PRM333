package com.example.prm.models.admin;

import java.util.List;

public class RevenueAggregateResponse {
    private Summary summary;
    private List<Series> series;
    
    public Summary getSummary() { return summary; }
    public List<Series> getSeries() { return series; }
    
    public static class Summary {
        private double totalRevenue;
        private int count;
        
        public double getTotalRevenue() { return totalRevenue; }
        public int getCount() { return count; }
    }
    
    public static class Series {
        private String date;
        private Integer centerId;
        private double revenue;
        
        public String getDate() { return date; }
        public Integer getCenterId() { return centerId; }
        public double getRevenue() { return revenue; }
    }
}
