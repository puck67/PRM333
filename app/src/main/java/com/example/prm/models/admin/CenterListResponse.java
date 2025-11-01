package com.example.prm.models.admin;

import java.util.List;

public class CenterListResponse {
    private boolean success;
    private String message;
    private DataWrapper data;
    
    public boolean isSuccess() { return success; }
    public DataWrapper getData() { return data; }
    
    public static class DataWrapper {
        private List<CenterDetail> centers;
        private int totalCount;
        
        public List<CenterDetail> getCenters() { return centers; }
        public int getTotalCount() { return totalCount; }
    }
}
