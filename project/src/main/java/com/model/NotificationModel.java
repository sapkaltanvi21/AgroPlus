package com.model;

import com.google.cloud.Timestamp;

/** A persistent notification stored in the Firestore notifications collection. */
public class NotificationModel {
    private String notificationId;
    private String title;
    private String message;
    private String type;
    private String relatedUserId;
    private String relatedOrderId;
    private String productName;
    private String orderStatus;
    private Double orderAmount;
    private String transactionId;
    private Double paymentAmount;
    private String paymentMethod;
    private String paymentStatus;
    private String deliveryPartnerId;
    private String deliveryPartnerName;
    private String previousDeliveryStatus;
    private String deliveryStatus;
    private Timestamp deliveryUpdatedAt;
    private boolean isRead;
    private Timestamp createdAt;
    private Timestamp orderCreatedAt;
    private String targetPage;

    public NotificationModel() { }

    public String getNotificationId() { return notificationId; }
    public void setNotificationId(String notificationId) { this.notificationId = notificationId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getRelatedUserId() { return relatedUserId; }
    public void setRelatedUserId(String relatedUserId) { this.relatedUserId = relatedUserId; }
    public String getRelatedOrderId() { return relatedOrderId; }
    public void setRelatedOrderId(String relatedOrderId) { this.relatedOrderId = relatedOrderId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
    public Double getOrderAmount() { return orderAmount; }
    public void setOrderAmount(Double orderAmount) { this.orderAmount = orderAmount; }
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public Double getPaymentAmount() { return paymentAmount; }
    public void setPaymentAmount(Double paymentAmount) { this.paymentAmount = paymentAmount; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getDeliveryPartnerId() { return deliveryPartnerId; }
    public void setDeliveryPartnerId(String deliveryPartnerId) { this.deliveryPartnerId = deliveryPartnerId; }
    public String getDeliveryPartnerName() { return deliveryPartnerName; }
    public void setDeliveryPartnerName(String deliveryPartnerName) { this.deliveryPartnerName = deliveryPartnerName; }
    public String getPreviousDeliveryStatus() { return previousDeliveryStatus; }
    public void setPreviousDeliveryStatus(String previousDeliveryStatus) { this.previousDeliveryStatus = previousDeliveryStatus; }
    public String getDeliveryStatus() { return deliveryStatus; }
    public void setDeliveryStatus(String deliveryStatus) { this.deliveryStatus = deliveryStatus; }
    public Timestamp getDeliveryUpdatedAt() { return deliveryUpdatedAt; }
    public void setDeliveryUpdatedAt(Timestamp deliveryUpdatedAt) { this.deliveryUpdatedAt = deliveryUpdatedAt; }
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public Timestamp getOrderCreatedAt() { return orderCreatedAt; }
    public void setOrderCreatedAt(Timestamp orderCreatedAt) { this.orderCreatedAt = orderCreatedAt; }
    public String getTargetPage() { return targetPage; }
    public void setTargetPage(String targetPage) { this.targetPage = targetPage; }
}
