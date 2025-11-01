package com.example.prm.models.admin;

import java.util.List;

public class TechnicianListResponse {
    private boolean success;
    private String message;
    private DataWrapper data;
    
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public DataWrapper getData() { return data; }
    
    public static class DataWrapper {
        private List<TechnicianDetail> technicians;
        private int totalCount;
        
        public List<TechnicianDetail> getTechnicians() { return technicians; }
        public int getTotalCount() { return totalCount; }
    }
}
