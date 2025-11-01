package com.example.prm.models.admin;

import java.util.List;

public class RevenueResponse {
    private double total;
    private int count;
    private List<ByMethod> byMethod;
    
    public double getTotal() { return total; }
    public int getCount() { return count; }
    public List<ByMethod> getByMethod() { return byMethod; }
    
    public static class ByMethod {
        private String method;
        private double total;
        private int count;
        
        public String getMethod() { return method; }
        public double getTotal() { return total; }
        public int getCount() { return count; }
    }
}
