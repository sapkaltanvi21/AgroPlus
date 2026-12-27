package com.controller;

import java.util.Map;
import java.util.List;

import com.dao.UserDao;
import com.google.cloud.Timestamp;
import com.model.NotificationModel;
import com.model.UserModel;

/** Bridges user distribution requests from the UI to the user DAO. */
public class UserController {
    private final UserDao userDao;

    public UserController() {
        this(new UserDao());
    }

    UserController(UserDao userDao) {
        this.userDao = userDao;
    }

    public Map<String, Long> getUserCountsByRole() {
        return userDao.getUserCountsByRole();
    }

    public List<UserModel> getAllUsers() {
        return userDao.getAllUsers();
    }

    public List<UserModel> getFarmers() {
        return userDao.getFarmers();
    }

    public List<UserModel> getNurseries() {
        return userDao.getNurseries();
    }

    /** Saves the account decision in users/{uid} and then creates its durable Admin notification. */
    public void updateAccountStatusAndNotify(UserModel account, String newStatus, String adminIdentifier) {
        if (account == null) throw new IllegalArgumentException("Account is required.");
        if (!"Approved".equalsIgnoreCase(newStatus) && !"Rejected".equalsIgnoreCase(newStatus)) {
            throw new IllegalArgumentException("The account can only be Approved or Rejected.");
        }

        Timestamp statusUpdatedAt = userDao.updateAccountStatus(
                account.getUid(), newStatus, adminIdentifier);
        String savedStatus = "Approved".equalsIgnoreCase(newStatus) ? "Approved" : "Rejected";
        String role = displayRole(account.getRole());
        String name = account.getName() == null || account.getName().isBlank()
                ? "User" : account.getName().trim();

        NotificationModel notification = new NotificationModel();
        notification.setTitle("Account " + savedStatus);
        notification.setMessage(name + " (" + role + ") was " + savedStatus
                + ". Account status: " + savedStatus + ". Date and time: "
                + statusUpdatedAt.toDate().toInstant().toString());
        notification.setType("ACCOUNT_STATUS_" + savedStatus.toUpperCase(java.util.Locale.ROOT));
        notification.setRelatedUserId(account.getUid());
        notification.setRead(false);
        notification.setTargetPage("Account Verification");
        new NotificationController().saveAccountStatusNotification(notification, statusUpdatedAt);
    }

    private static String displayRole(String role) {
        if ("farmer".equalsIgnoreCase(role)) return "Farmer";
        if ("nursery".equalsIgnoreCase(role)) return "Nursery";
        if ("delivery".equalsIgnoreCase(role)
                || "delivery partner".equalsIgnoreCase(role)
                || "delivery_partner".equalsIgnoreCase(role)) return "Delivery Partner";
        return role == null || role.isBlank() ? "User" : role.trim();
    }
}
