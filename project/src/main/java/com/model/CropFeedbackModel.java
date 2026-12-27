package com.model;

import com.google.cloud.Timestamp;

/** A farmer's review of the crop purchased in one delivered order. */
public class CropFeedbackModel {
    private String feedbackId;
    private String orderId;
    private String farmerId;
    private String farmerName;
    private String nurseryId;
    private String nurseryName;
    private String cropId;
    private String cropName;
    private String cropImageUrl;
    private int rating;
    private String feedback;
    private Timestamp createdAt;
    private String orderStatus;

    public CropFeedbackModel() { }

    public String getFeedbackId() { return feedbackId; }
    public void setFeedbackId(String feedbackId) { this.feedbackId = feedbackId; }
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public String getFarmerId() { return farmerId; }
    public void setFarmerId(String farmerId) { this.farmerId = farmerId; }
    public String getFarmerName() { return farmerName; }
    public void setFarmerName(String farmerName) { this.farmerName = farmerName; }
    public String getNurseryId() { return nurseryId; }
    public void setNurseryId(String nurseryId) { this.nurseryId = nurseryId; }
    public String getNurseryName() { return nurseryName; }
    public void setNurseryName(String nurseryName) { this.nurseryName = nurseryName; }
    public String getCropId() { return cropId; }
    public void setCropId(String cropId) { this.cropId = cropId; }
    public String getCropName() { return cropName; }
    public void setCropName(String cropName) { this.cropName = cropName; }
    public String getCropImageUrl() { return cropImageUrl; }
    public void setCropImageUrl(String cropImageUrl) { this.cropImageUrl = cropImageUrl; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }

    /** Nurseries can use this to show a real product owner and name. */
    public record NurseryIdentity(String nurseryId, String nurseryName) { }
}
