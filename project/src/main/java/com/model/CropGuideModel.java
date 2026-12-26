package com.model;

public class CropGuideModel {

    private String id;
    private String cropName;
    private String variety;
    private String district;
    private String season;
    private String sowingWindow;
    private String temperatureRange;
    private String growingConditions;
    private String source;
    private boolean verified;

    public CropGuideModel() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCropName() { return cropName; }
    public void setCropName(String cropName) { this.cropName = cropName; }
    public String getVariety() { return variety; }
    public void setVariety(String variety) { this.variety = variety; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getSeason() { return season; }
    public void setSeason(String season) { this.season = season; }
    public String getSowingWindow() { return sowingWindow; }
    public void setSowingWindow(String sowingWindow) { this.sowingWindow = sowingWindow; }
    public String getTemperatureRange() { return temperatureRange; }
    public void setTemperatureRange(String temperatureRange) { this.temperatureRange = temperatureRange; }
    public String getGrowingConditions() { return growingConditions; }
    public void setGrowingConditions(String growingConditions) { this.growingConditions = growingConditions; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }

    @Override
    public String toString() {
        String area = district == null || district.isBlank() ? "Any district" : district;
        String cultivar = variety == null || variety.isBlank() ? "" : " - " + variety;
        return cropName + cultivar + " (" + area + ")";
    }
}
