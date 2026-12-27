package com.model;

import com.google.cloud.Timestamp;

/** Firestore-backed delivery assignment derived from a confirmed order. */
public class DeliveryAssignmentModel {
    private String documentId;
    private String orderId;
    private String farmerId;
    private String farmerName;
    private String nurseryId;
    private String nurseryName;
    private String deliveryPartnerId;
    private String deliveryPartnerName;
    private String productId;
    private String productName;
    private int quantity = 1;
    private double orderAmount;
    private String pickupLocation;
    private String deliveryLocation;
    private String assignmentStatus;
    private String deliveryStatus;
    private Timestamp assignedAt;
    private Timestamp acceptedAt;
    private Timestamp statusUpdatedAt;
    private Timestamp deliveredAt;
    private int deliveryCharge = 30;
    private boolean farmerNotified;

    public DeliveryAssignmentModel() { }

    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }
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
    public String getDeliveryPartnerId() { return deliveryPartnerId; }
    public void setDeliveryPartnerId(String deliveryPartnerId) { this.deliveryPartnerId = deliveryPartnerId; }
    public String getDeliveryPartnerName() { return deliveryPartnerName; }
    public void setDeliveryPartnerName(String deliveryPartnerName) { this.deliveryPartnerName = deliveryPartnerName; }
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getOrderAmount() { return orderAmount; }
    public void setOrderAmount(double orderAmount) { this.orderAmount = orderAmount; }
    public String getPickupLocation() { return pickupLocation; }
    public void setPickupLocation(String pickupLocation) { this.pickupLocation = pickupLocation; }
    public String getDeliveryLocation() { return deliveryLocation; }
    public void setDeliveryLocation(String deliveryLocation) { this.deliveryLocation = deliveryLocation; }
    public String getAssignmentStatus() { return assignmentStatus; }
    public void setAssignmentStatus(String assignmentStatus) { this.assignmentStatus = assignmentStatus; }
    public String getDeliveryStatus() { return deliveryStatus; }
    public void setDeliveryStatus(String deliveryStatus) { this.deliveryStatus = deliveryStatus; }
    public Timestamp getAssignedAt() { return assignedAt; }
    public void setAssignedAt(Timestamp assignedAt) { this.assignedAt = assignedAt; }
    public Timestamp getAcceptedAt() { return acceptedAt; }
    public void setAcceptedAt(Timestamp acceptedAt) { this.acceptedAt = acceptedAt; }
    public Timestamp getStatusUpdatedAt() { return statusUpdatedAt; }
    public void setStatusUpdatedAt(Timestamp statusUpdatedAt) { this.statusUpdatedAt = statusUpdatedAt; }
    public Timestamp getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(Timestamp deliveredAt) { this.deliveredAt = deliveredAt; }
    public int getDeliveryCharge() { return deliveryCharge; }
    public void setDeliveryCharge(int deliveryCharge) { this.deliveryCharge = deliveryCharge; }
    public boolean isFarmerNotified() { return farmerNotified; }
    public void setFarmerNotified(boolean farmerNotified) { this.farmerNotified = farmerNotified; }
}
