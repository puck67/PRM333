package com.example.prm.models.admin;

import java.util.List;

public class TopPartsResponse {
    private List<PartData> data;
    
    public List<PartData> getData() { return data; }
    
    public static class PartData {
        private int partId;
        private String partName;
        private int quantity;
        private double revenue;
        
        public int getPartId() { return partId; }
        public String getPartName() { return partName; }
        public int getQuantity() { return quantity; }
        public double getRevenue() { return revenue; }
    }
}
