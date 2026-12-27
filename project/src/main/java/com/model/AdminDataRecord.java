package com.model;

/** Safe summary row for administrator read-only collection browsing. */
public final class AdminDataRecord {
    private final String collection;
    private final String documentId;
    private final String farmerUid;
    private final String buyerUid;
    private final String deliveryPartnerId;
    private final String nurseryUid;
    private final String nurseryId;
    private final String name;
    private final String status;
    private final String details;

    public AdminDataRecord(String collection, String documentId, String farmerUid,
            String buyerUid, String deliveryPartnerId, String nurseryUid, String nurseryId,
            String name, String status, String details) {
        this.collection = collection;
        this.documentId = documentId;
        this.farmerUid = farmerUid;
        this.buyerUid = buyerUid;
        this.deliveryPartnerId = deliveryPartnerId;
        this.nurseryUid = nurseryUid;
        this.nurseryId = nurseryId;
        this.name = name;
        this.status = status;
        this.details = details;
    }

    public String getCollection() { return collection; }
    public String getDocumentId() { return documentId; }
    public String getFarmerUid() { return farmerUid; }
    public String getBuyerUid() { return buyerUid; }
    public String getDeliveryPartnerId() { return deliveryPartnerId; }
    public String getNurseryUid() { return nurseryUid; }
    public String getNurseryId() { return nurseryId; }
    public String getName() { return name; }
    public String getStatus() { return status; }
    public String getDetails() { return details; }
}
