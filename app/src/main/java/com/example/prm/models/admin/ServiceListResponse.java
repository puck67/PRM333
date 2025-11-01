package com.example.prm.models.admin;

import java.util.List;

public class ServiceListResponse {
    private boolean success;
    private String message;
    private DataWrapper data;
    
    public boolean isSuccess() { return success; }
    public DataWrapper getData() { return data; }
    
    public static class DataWrapper {
        private List<ServiceDetail> services;
        private int totalCount;
        
        public List<ServiceDetail> getServices() { return services; }
        public int getTotalCount() { return totalCount; }
    }
}
