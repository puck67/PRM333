package com.example.prm.models.admin;

import java.util.List;

public class UserListResponse {
    private boolean success;
    private String message;
    private DataWrapper data;
    
    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public DataWrapper getData() { return data; }
    
    public static class DataWrapper {
        private List<UserDetail> users;
        private int totalCount;
        private int pageNumber;
        private int pageSize;
        
        public List<UserDetail> getUsers() { return users; }
        public int getTotalCount() { return totalCount; }
        public int getPageNumber() { return pageNumber; }
        public int getPageSize() { return pageSize; }
    }
}
