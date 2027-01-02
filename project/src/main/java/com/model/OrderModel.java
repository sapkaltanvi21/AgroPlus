package com.model;

import java.util.LinkedHashMap;
import java.util.Map;

/** Snapshot and delivery information for one farmer order. */
public class OrderModel {
    private String documentId;
    private String orderId;
    private String productId;
    private String nurseryId;
    private String nurseryName;
    private String farmerId;
    private String cropName;
    private String cropImageUrl;
    private double cropPrice;
    private int quantity = 1;
    private String cropVariety;
    private String growingDuration;
    private String buyerName;
    private String mobileNumber;
    private String deliveryAddress;
    private String city;
    private String paymentMethod;
    private String paymentStatus = "Pending";
    private String razorpayPaymentId;
    private String razorpayOrderId;
    private String orderStatus = "Pending";

    public OrderModel() { }

    public Map<String, Object> toFirestoreMap() {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("orderId", orderId);
        values.put("productId", productId);
        values.put("nurseryId", nurseryId);
        values.put("nurseryName", nurseryName);
        values.put("farmerId", farmerId);
        values.put("cropName", cropName);
        values.put("cropImageUrl", cropImageUrl);
        values.put("cropPrice", cropPrice);
        values.put("quantity", quantity);
        values.put("cropVariety", cropVariety);
        values.put("growingDuration", growingDuration);
        values.put("buyerName", buyerName);
        values.put("mobileNumber", mobileNumber);
        values.put("deliveryAddress", deliveryAddress);
        values.put("city", city);
        values.put("paymentMethod", paymentMethod);
        values.put("paymentStatus", paymentStatus);
        values.put("razorpayPaymentId", razorpayPaymentId);
        values.put("razorpayOrderId", razorpayOrderId);
        values.put("orderStatus", orderStatus);
        return values;
    }

    public String getOrderId() { return orderId; }
    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public String getNurseryId() { return nurseryId; }
    public void setNurseryId(String nurseryId) { this.nurseryId = nurseryId; }
    public String getNurseryName() { return nurseryName; }
    public void setNurseryName(String nurseryName) { this.nurseryName = nurseryName; }
    public String getFarmerId() { return farmerId; }
    public void setFarmerId(String farmerId) { this.farmerId = farmerId; }
    public String getCropName() { return cropName; }
    public void setCropName(String cropName) { this.cropName = cropName; }
    public String getCropImageUrl() { return cropImageUrl; }
    public void setCropImageUrl(String cropImageUrl) { this.cropImageUrl = cropImageUrl; }
    public double getCropPrice() { return cropPrice; }
    public void setCropPrice(double cropPrice) { this.cropPrice = cropPrice; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public String getCropVariety() { return cropVariety; }
    public void setCropVariety(String cropVariety) { this.cropVariety = cropVariety; }
    public String getGrowingDuration() { return growingDuration; }
    public void setGrowingDuration(String growingDuration) { this.growingDuration = growingDuration; }
    public String getBuyerName() { return buyerName; }
    public void setBuyerName(String buyerName) { this.buyerName = buyerName; }
    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getRazorpayPaymentId() { return razorpayPaymentId; }
    public void setRazorpayPaymentId(String razorpayPaymentId) { this.razorpayPaymentId = razorpayPaymentId; }
    public String getRazorpayOrderId() { return razorpayOrderId; }
    public void setRazorpayOrderId(String razorpayOrderId) { this.razorpayOrderId = razorpayOrderId; }
    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
}
