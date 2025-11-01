package com.example.prm.models.admin;

import java.io.Serializable;
import java.util.Date;

public class OrderDetail implements Serializable {
    private String orderCode;
    private String customerName;
    private double totalAmount;
    private Date orderDate;
    private String status;
    private String items;
    
    public OrderDetail() {}
    
    public OrderDetail(String orderCode, String customerName, double totalAmount,
                      Date orderDate, String status, String items) {
        this.orderCode = orderCode;
        this.customerName = customerName;
        this.totalAmount = totalAmount;
        this.orderDate = orderDate;
        this.status = status;
        this.items = items;
    }
    
    public String getOrderCode() { return orderCode; }
    public String getCustomerName() { return customerName; }
    public double getTotalAmount() { return totalAmount; }
    public Date getOrderDate() { return orderDate; }
    public String getStatus() { return status; }
    public String getItems() { return items; }
}
