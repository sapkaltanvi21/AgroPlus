package com.model;

/** Read-only crop progress row assembled from farmer-owned Firestore data. */
public final class AdminCropRecordModel {
    private final String farmerUid;
    private final String farmerName;
    private final String cropId;
    private final String cropName;
    private final String stage;
    private final String landArea;
    private final double progress;
    private final String health;
    private final String updatedAt;

    public AdminCropRecordModel(String farmerUid, String farmerName, String cropId,
            String cropName, String stage, String landArea, double progress,
            String health, String updatedAt) {
        this.farmerUid = farmerUid;
        this.farmerName = farmerName;
        this.cropId = cropId;
        this.cropName = cropName;
        this.stage = stage;
        this.landArea = landArea;
        this.progress = progress;
        this.health = health;
        this.updatedAt = updatedAt;
    }

    public String getFarmerUid() { return farmerUid; }
    public String getFarmerName() { return farmerName; }
    public String getCropId() { return cropId; }
    public String getCropName() { return cropName; }
    public String getStage() { return stage; }
    public String getLandArea() { return landArea; }
    public double getProgress() { return progress; }
    public String getHealth() { return health; }
    public String getUpdatedAt() { return updatedAt; }
}
