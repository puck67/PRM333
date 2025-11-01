package com.example.prm.models.admin;

import java.util.List;

public class StaffListResponse {
    private boolean success;
    private String message;
    private DataWrapper data;
    
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public DataWrapper getData() { return data; }
    
    public static class DataWrapper {
        private List<StaffDetail> staff;
        private int totalCount;
        private int pageNumber;
        private int pageSize;
        
        public List<StaffDetail> getStaff() { return staff; }
        public int getTotalCount() { return totalCount; }
        public int getPageNumber() { return pageNumber; }
        public int getPageSize() { return pageSize; }
    }
}
