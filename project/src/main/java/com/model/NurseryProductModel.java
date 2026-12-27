package com.model;

public class NurseryProductModel {

    private String emoji;
    private String name;
    private String variety;
    private int quantity;
    private double price;
    private String imageUrl;
    private String guideId;
    private String guideDistrict;
    private String suitableSeason;
    private String sowingWindow;
    private String temperatureRange;
    private String growingConditions;
    private String guideSource;
    private boolean guideVerified;
    private String nurseryUid;

    public NurseryProductModel() {
    }

    public NurseryProductModel(
            String emoji,
            String name,
            String variety,
            int quantity,
            double price
    ) {
        this.emoji = emoji;
        this.name = name;
        this.variety = variety;
        this.quantity = quantity;
        this.price = price;
    }

    public NurseryProductModel(
            String emoji,
            String name,
            String variety,
            int quantity,
            double price,
            String imageUrl
    ) {
        this(emoji, name, variety, quantity, price);
        this.imageUrl = imageUrl;
    }

    public NurseryProductModel(
            String emoji,
            String name,
            String variety,
            int quantity,
            double price,
            String imageUrl,
            String guideId,
            String guideDistrict,
            String suitableSeason,
            String sowingWindow,
            String temperatureRange,
            String growingConditions,
            String guideSource,
            boolean guideVerified
    ) {
        this(emoji, name, variety, quantity, price, imageUrl);
        this.guideId = guideId;
        this.guideDistrict = guideDistrict;
        this.suitableSeason = suitableSeason;
        this.sowingWindow = sowingWindow;
        this.temperatureRange = temperatureRange;
        this.growingConditions = growingConditions;
        this.guideSource = guideSource;
        this.guideVerified = guideVerified;
    }

    public String getEmoji() {
        return emoji;
    }

    public void setEmoji(String emoji) {
        this.emoji = emoji;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVariety() {
        return variety;
    }

    public void setVariety(String variety) {
        this.variety = variety;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getGuideId() { return guideId; }
    public void setGuideId(String guideId) { this.guideId = guideId; }
    public String getGuideDistrict() { return guideDistrict; }
    public void setGuideDistrict(String guideDistrict) { this.guideDistrict = guideDistrict; }
    public String getSuitableSeason() { return suitableSeason; }
    public void setSuitableSeason(String suitableSeason) { this.suitableSeason = suitableSeason; }
    public String getSowingWindow() { return sowingWindow; }
    public void setSowingWindow(String sowingWindow) { this.sowingWindow = sowingWindow; }
    public String getTemperatureRange() { return temperatureRange; }
    public void setTemperatureRange(String temperatureRange) { this.temperatureRange = temperatureRange; }
    public String getGrowingConditions() { return growingConditions; }
    public void setGrowingConditions(String growingConditions) { this.growingConditions = growingConditions; }
    public String getGuideSource() { return guideSource; }
    public void setGuideSource(String guideSource) { this.guideSource = guideSource; }
    public boolean isGuideVerified() { return guideVerified; }
    public void setGuideVerified(boolean guideVerified) { this.guideVerified = guideVerified; }
    public String getNurseryUid() { return nurseryUid; }
    public void setNurseryUid(String nurseryUid) { this.nurseryUid = nurseryUid; }
}
