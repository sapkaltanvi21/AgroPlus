package com.controller;

import java.util.List;

import com.dao.NotificationDao;
import com.google.cloud.Timestamp;
import com.model.NotificationModel;
import com.model.OrderModel;
import com.model.DeliveryAssignmentModel;

/** Coordinates notification operations between the UI/registration flow and Firestore. */
public class NotificationController {
    private final NotificationDao notificationDao;

    public NotificationController() {
        this(new NotificationDao());
    }

    NotificationController(NotificationDao notificationDao) {
        this.notificationDao = notificationDao;
    }

    public void saveNotification(NotificationModel notification) {
        notificationDao.saveNotification(notification);
    }

    public boolean saveRegistrationNotification(NotificationModel notification) {
        return notificationDao.saveRegistrationNotification(notification);
    }

    public boolean saveAccountStatusNotification(NotificationModel notification, Timestamp statusUpdatedAt) {
        return notificationDao.saveAccountStatusNotification(notification, statusUpdatedAt);
    }

    public boolean saveOrderCreatedNotification(OrderModel order) {
        return notificationDao.saveOrderCreatedNotification(order);
    }

    public boolean saveOrderStatusNotification(OrderModel order, String status) {
        return notificationDao.saveOrderStatusNotification(order, status);
    }

    public boolean savePaymentStatusNotification(OrderModel order, String paymentStatus, String transactionId) {
        return notificationDao.savePaymentStatusNotification(order, paymentStatus, transactionId);
    }

    public boolean saveDeliveryStatusNotification(DeliveryAssignmentModel assignment,
            String previousStatus, String newStatus) {
        return notificationDao.saveDeliveryStatusNotification(assignment, previousStatus, newStatus);
    }

    public List<NotificationModel> getAllNotifications() {
        return notificationDao.getAllNotifications();
    }

    public void markAsRead(String notificationId) {
        notificationDao.markAsRead(notificationId);
    }

    public void markAllAsRead() {
        notificationDao.markAllAsRead();
    }

    public void deleteNotification(String notificationId) {
        notificationDao.deleteNotification(notificationId);
    }

    public void deleteAllReadNotifications() {
        notificationDao.deleteAllReadNotifications();
    }
}
