package com.model;

/** User profile fields stored in the Firestore users collection. */
public class UserModel {
    private String uid;
    private String name;
    private String email;
    private String mobile;
    private String role;
    private String nurseryName;
    private String location;
    private String totalLand;
    private String mainCrop;
    private String accountStatus;
    private String registrationDate;

    public UserModel() {
    }

    public UserModel(String uid, String name, String email, String mobile,
            String role, String nurseryName) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.mobile = mobile;
        this.role = role;
        this.nurseryName = nurseryName;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getNurseryName() { return nurseryName; }
    public void setNurseryName(String nurseryName) { this.nurseryName = nurseryName; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getTotalLand() { return totalLand; }
    public void setTotalLand(String totalLand) { this.totalLand = totalLand; }
    public String getMainCrop() { return mainCrop; }
    public void setMainCrop(String mainCrop) { this.mainCrop = mainCrop; }
    public String getAccountStatus() { return accountStatus; }
    public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }
    public String getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(String registrationDate) { this.registrationDate = registrationDate; }
}
