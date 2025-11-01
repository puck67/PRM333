package com.example.prm.models.admin;

import java.io.Serializable;
import java.util.Date;

public class FeedbackDetail implements Serializable {
    private int feedbackId;
    private String customerName;
    private String serviceName;
    private int rating;
    private String comment;
    private Date feedbackDate;
    private boolean isResponded;
    
    public FeedbackDetail() {}
    
    public FeedbackDetail(int feedbackId, String customerName, String serviceName,
                         int rating, String comment, Date feedbackDate, boolean isResponded) {
        this.feedbackId = feedbackId;
        this.customerName = customerName;
        this.serviceName = serviceName;
        this.rating = rating;
        this.comment = comment;
        this.feedbackDate = feedbackDate;
        this.isResponded = isResponded;
    }
    
    public int getFeedbackId() { return feedbackId; }
    public String getCustomerName() { return customerName; }
    public String getServiceName() { return serviceName; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public Date getFeedbackDate() { return feedbackDate; }
    public boolean isResponded() { return isResponded; }
}
