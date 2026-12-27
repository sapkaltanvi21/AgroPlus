package com.dao;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import com.config.FirebaseConfig;
import com.google.api.core.ApiFuture;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.FieldValue;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.Transaction;
import com.google.cloud.firestore.WriteBatch;
import com.model.NotificationModel;
import com.model.OrderModel;
import com.model.DeliveryAssignmentModel;

/** Persistence operations for durable Admin notifications. Call from a background task. */
public class NotificationDao {
    private static final String COLLECTION = "notifications";
    private static final int MAX_BATCH_WRITES = 500;
    private final Firestore db;

    public NotificationDao() {
        this(FirebaseConfig.getFirestore());
    }

    NotificationDao(Firestore db) {
        this.db = db;
    }

    /** Saves a general notification with a newly generated Firestore document ID. */
    public void saveNotification(NotificationModel notification) {
        validate(notification);
        DocumentReference ref = db.collection(COLLECTION).document();
        notification.setNotificationId(ref.getId());
        await(ref.create(toDocument(notification)), "save notification");
    }

    /**
     * Saves a Farmer or Nursery registration notification at a stable ID. A transaction
     * makes duplicate registration callbacks a no-op, including concurrent retries.
     */
    public boolean saveRegistrationNotification(NotificationModel notification) {
        validate(notification);
        String roleKey = registrationRoleKey(notification.getType());
        String userId = required(notification.getRelatedUserId(), "relatedUserId");
        String notificationId = "registration_" + roleKey + "_" + userId;
        DocumentReference ref = db.collection(COLLECTION).document(notificationId);
        notification.setNotificationId(notificationId);

        ApiFuture<Boolean> future = db.runTransaction(transaction -> {
            DocumentSnapshot existing = transaction.get(ref).get();
            if (existing.exists()) return false;
            transaction.create(ref, toDocument(notification));
            return true;
        });
        return await(future, "save registration notification");
    }

    /**
     * Saves one notification per account status transition. The timestamp comes from the
     * users document's statusUpdatedAt field, so retrying the same review cannot duplicate it.
     */
    public boolean saveAccountStatusNotification(NotificationModel notification, Timestamp statusUpdatedAt) {
        validate(notification);
        String userId = required(notification.getRelatedUserId(), "relatedUserId");
        if (statusUpdatedAt == null) throw new IllegalArgumentException("statusUpdatedAt is required.");
        String action = clean(notification.getType()).toLowerCase(java.util.Locale.ROOT);
        if (!"account_status_approved".equals(action) && !"account_status_rejected".equals(action)) {
            throw new IllegalArgumentException("Notification type must represent an account approval or rejection.");
        }
        String notificationId = "account_status_" + userId + "_" + action.substring("account_status_".length())
                + "_" + statusUpdatedAt.getSeconds() + "_" + statusUpdatedAt.getNanos();
        DocumentReference ref = db.collection(COLLECTION).document(notificationId);
        notification.setNotificationId(notificationId);

        ApiFuture<Boolean> future = db.runTransaction(transaction -> {
            DocumentSnapshot existing = transaction.get(ref).get();
            if (existing.exists()) return false;
            transaction.create(ref, toDocument(notification));
            return true;
        });
        return await(future, "save account status notification");
    }

    /** Saves one Admin notification for the confirmed Firestore order creation. */
    public boolean saveOrderCreatedNotification(OrderModel order) {
        requireOrder(order);
        String orderId = required(order.getOrderId(), "orderId");
        NotificationModel notification = new NotificationModel();
        notification.setTitle("New Order Received");
        notification.setMessage("Order " + orderId + " from " + userName(order)
                + " for " + display(order.getCropName(), "Product not provided")
                + " is " + amount(order) + ". Order status: "
                + display(order.getOrderStatus(), "Pending") + ". Order date/time: "
                + formatTimestamp(order.getCreatedAt()) + ".");
        notification.setType("ORDER_CREATED");
        notification.setRelatedOrderId(orderId);
        notification.setProductName(order.getCropName());
        notification.setOrderStatus(display(order.getOrderStatus(), "Pending"));
        notification.setOrderAmount(order.getCropPrice() * Math.max(order.getQuantity(), 1));
        notification.setOrderCreatedAt(order.getCreatedAt());
        notification.setRead(false);
        notification.setTargetPage("Orders & Payments");
        return saveDeterministic(notification, "order_created_" + safeId(orderId));
    }

    /** Saves an Admin notification after an order status transition has been committed. */
    public boolean saveOrderStatusNotification(OrderModel order, String status) {
        requireOrder(order);
        String normalizedStatus = required(status, "orderStatus");
        String orderId = required(order.getOrderId(), "orderId");
        NotificationModel notification = new NotificationModel();
        notification.setTitle("Order " + normalizedStatus);
        notification.setMessage("Order " + orderId + " for "
                + display(order.getCropName(), "Product not provided") + " is now "
                + normalizedStatus + ". Customer: " + userName(order) + ". Amount: " + amount(order) + ".");
        notification.setType("ORDER_STATUS_" + safeId(normalizedStatus).toUpperCase(java.util.Locale.ROOT));
        notification.setRelatedOrderId(orderId);
        notification.setProductName(order.getCropName());
        notification.setOrderStatus(normalizedStatus);
        notification.setOrderAmount(order.getCropPrice() * Math.max(order.getQuantity(), 1));
        notification.setRead(false);
        notification.setTargetPage("Orders & Payments");
        return saveDeterministic(notification,
                "order_status_" + safeId(orderId) + "_" + safeId(normalizedStatus).toLowerCase(java.util.Locale.ROOT));
    }

    /** Saves a payment notice only when a caller supplies an observed Firestore payment result. */
    public boolean savePaymentStatusNotification(OrderModel order, String paymentStatus, String transactionId) {
        requireOrder(order);
        String normalizedStatus = normalizePaymentStatus(paymentStatus);
        String orderId = required(order.getOrderId(), "orderId");
        String title = "Paid".equals(normalizedStatus) ? "Payment Successful"
                : "Failed".equals(normalizedStatus) ? "Payment Failed" : "Payment Pending";
        String transaction = transactionId == null || transactionId.isBlank()
                ? "Not provided" : transactionId.trim();
        NotificationModel notification = new NotificationModel();
        notification.setTitle(title);
        notification.setMessage("Order " + orderId + " payment: " + normalizedStatus
                + ". Transaction ID: " + transaction + ". Amount: " + amount(order)
                + ". Method: " + display(order.getPaymentMethod(), "Not provided") + ".");
        notification.setType("PAYMENT_" + ("Paid".equals(normalizedStatus) ? "SUCCESSFUL" : normalizedStatus.toUpperCase(java.util.Locale.ROOT)));
        notification.setRelatedOrderId(orderId);
        notification.setTransactionId(transactionId);
        notification.setPaymentAmount(order.getCropPrice() * Math.max(order.getQuantity(), 1));
        notification.setPaymentMethod(order.getPaymentMethod());
        notification.setPaymentStatus(normalizedStatus);
        notification.setRead(false);
        notification.setTargetPage("Orders & Payments");
        String transactionKey = transactionId == null || transactionId.isBlank()
                ? "no_transaction" : safeId(transactionId.trim());
        return saveDeterministic(notification, "payment_" + safeId(orderId) + "_"
                + normalizedStatus.toLowerCase(java.util.Locale.ROOT) + "_" + transactionKey);
    }

    /** Saves one Admin delivery notification for an already committed assignment/status event. */
    public boolean saveDeliveryStatusNotification(DeliveryAssignmentModel assignment,
            String previousStatus, String newStatus) {
        if (assignment == null) throw new IllegalArgumentException("Delivery assignment is required.");
        String assignmentId = required(assignment.getDocumentId(), "assignment document ID");
        String orderId = display(assignment.getOrderId(), assignmentId);
        String partnerId = required(assignment.getDeliveryPartnerId(), "deliveryPartnerId");
        String status = required(newStatus, "deliveryStatus");
        String partnerName = display(assignment.getDeliveryPartnerName(), "Delivery Partner");
        String farmerName = display(assignment.getFarmerName(), "Farmer/Buyer not provided");
        Timestamp eventTime = assignment.getStatusUpdatedAt() != null ? assignment.getStatusUpdatedAt()
                : assignment.getAcceptedAt() != null ? assignment.getAcceptedAt() : assignment.getAssignedAt();

        NotificationModel notification = new NotificationModel();
        notification.setTitle("Delivery " + status);
        notification.setMessage("Order " + orderId + " assigned/updated for " + farmerName
                + ". Delivery Partner: " + partnerName + " (UID " + partnerId + "). Previous status: "
                + display(previousStatus, "Not provided") + ". New delivery status: " + status
                + ". Updated: " + formatTimestamp(eventTime) + ".");
        notification.setType("DELIVERY_STATUS_" + safeId(status).toUpperCase(java.util.Locale.ROOT));
        notification.setRelatedOrderId(orderId);
        notification.setRelatedUserId(partnerId);
        notification.setDeliveryPartnerId(partnerId);
        notification.setDeliveryPartnerName(partnerName);
        notification.setPreviousDeliveryStatus(previousStatus);
        notification.setDeliveryStatus(status);
        notification.setDeliveryUpdatedAt(eventTime);
        notification.setRead(false);
        notification.setTargetPage("Orders & Payments");
        return saveDeterministic(notification, "delivery_" + safeId(assignmentId) + "_"
                + safeId(status).toLowerCase(java.util.Locale.ROOT));
    }

    private boolean saveDeterministic(NotificationModel notification, String notificationId) {
        validate(notification);
        DocumentReference ref = db.collection(COLLECTION).document(notificationId);
        notification.setNotificationId(notificationId);
        ApiFuture<Boolean> future = db.runTransaction(transaction -> {
            DocumentSnapshot existing = transaction.get(ref).get();
            if (existing.exists()) return false;
            transaction.create(ref, toDocument(notification));
            return true;
        });
        return await(future, "save notification");
    }

    private static void requireOrder(OrderModel order) {
        if (order == null) throw new IllegalArgumentException("Order is required.");
    }

    private static String normalizePaymentStatus(String status) {
        if ("Pending".equalsIgnoreCase(status)) return "Pending";
        if ("Paid".equalsIgnoreCase(status) || "Successful".equalsIgnoreCase(status)) return "Paid";
        if ("Failed".equalsIgnoreCase(status)) return "Failed";
        throw new IllegalArgumentException("Payment status must be Pending, Paid/Successful, or Failed.");
    }

    private static String userName(OrderModel order) {
        return display(order.getBuyerName(), display(order.getFarmerId(), "Farmer/Buyer not provided"));
    }

    private static String amount(OrderModel order) {
        return String.format(java.util.Locale.ROOT, "%.2f", order.getCropPrice() * Math.max(order.getQuantity(), 1));
    }

    private static String display(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    private static String safeId(String value) {
        return value == null ? "unknown" : value.replaceAll("[^A-Za-z0-9_-]", "_");
    }

    private static String formatTimestamp(Timestamp timestamp) {
        return timestamp == null ? "recorded at Firestore server time"
                : java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")
                        .withZone(java.time.ZoneId.systemDefault())
                        .format(timestamp.toDate().toInstant());
    }

    public List<NotificationModel> getAllNotifications() {
        QuerySnapshot snapshot = await(db.collection(COLLECTION).get(), "load notifications");
        List<NotificationModel> result = new ArrayList<>();
        for (DocumentSnapshot document : snapshot.getDocuments()) {
            result.add(fromDocument(document));
        }
        result.sort(Comparator.comparing(
                notification -> notification.getCreatedAt() == null
                        ? java.time.Instant.MIN
                        : notification.getCreatedAt().toDate().toInstant(),
                Comparator.reverseOrder()));
        return result;
    }

    public void markAsRead(String notificationId) {
        DocumentReference ref = db.collection(COLLECTION).document(required(notificationId, "notificationId"));
        await(ref.update("isRead", true), "mark notification as read");
    }

    public void markAllAsRead() {
        QuerySnapshot snapshot = await(db.collection(COLLECTION).get(), "load notifications");
        List<DocumentReference> unread = new ArrayList<>();
        for (DocumentSnapshot document : snapshot.getDocuments()) {
            if (!Boolean.TRUE.equals(document.get("isRead"))) unread.add(document.getReference());
        }
        runBatches(unread, (batch, ref) -> batch.update(ref, "isRead", true), "mark all notifications as read");
    }

    public void deleteNotification(String notificationId) {
        DocumentReference ref = db.collection(COLLECTION).document(required(notificationId, "notificationId"));
        await(ref.delete(), "delete notification");
    }

    public void deleteAllReadNotifications() {
        QuerySnapshot snapshot = await(db.collection(COLLECTION).get(), "load notifications");
        List<DocumentReference> read = new ArrayList<>();
        for (DocumentSnapshot document : snapshot.getDocuments()) {
            if (Boolean.TRUE.equals(document.get("isRead"))) read.add(document.getReference());
        }
        runBatches(read, WriteBatch::delete, "delete read notifications");
    }

    private void runBatches(List<DocumentReference> documents, BatchOperation operation, String action) {
        for (int start = 0; start < documents.size(); start += MAX_BATCH_WRITES) {
            WriteBatch batch = db.batch();
            int end = Math.min(start + MAX_BATCH_WRITES, documents.size());
            for (int i = start; i < end; i++) operation.add(batch, documents.get(i));
            await(batch.commit(), action);
        }
    }

    private static Map<String, Object> toDocument(NotificationModel notification) {
        Map<String, Object> values = new HashMap<>();
        values.put("notificationId", notification.getNotificationId());
        values.put("title", clean(notification.getTitle()));
        values.put("message", clean(notification.getMessage()));
        values.put("type", clean(notification.getType()));
        values.put("isRead", notification.isRead());
        values.put("createdAt", FieldValue.serverTimestamp());
        if (notification.getOrderCreatedAt() != null) values.put("orderCreatedAt", notification.getOrderCreatedAt());
        putOptional(values, "relatedUserId", notification.getRelatedUserId());
        putOptional(values, "relatedOrderId", notification.getRelatedOrderId());
        putOptional(values, "targetPage", notification.getTargetPage());
        putOptional(values, "productName", notification.getProductName());
        putOptional(values, "orderStatus", notification.getOrderStatus());
        if (notification.getOrderAmount() != null) values.put("orderAmount", notification.getOrderAmount());
        putOptional(values, "transactionId", notification.getTransactionId());
        if (notification.getPaymentAmount() != null) values.put("paymentAmount", notification.getPaymentAmount());
        putOptional(values, "paymentMethod", notification.getPaymentMethod());
        putOptional(values, "paymentStatus", notification.getPaymentStatus());
        putOptional(values, "deliveryPartnerId", notification.getDeliveryPartnerId());
        putOptional(values, "deliveryPartnerName", notification.getDeliveryPartnerName());
        putOptional(values, "previousDeliveryStatus", notification.getPreviousDeliveryStatus());
        putOptional(values, "deliveryStatus", notification.getDeliveryStatus());
        if (notification.getDeliveryUpdatedAt() != null) values.put("deliveryUpdatedAt", notification.getDeliveryUpdatedAt());
        return values;
    }

    private static NotificationModel fromDocument(DocumentSnapshot document) {
        NotificationModel notification = new NotificationModel();
        notification.setNotificationId(text(document.get("notificationId"), document.getId()));
        notification.setTitle(text(document.get("title"), "Notification"));
        notification.setMessage(text(document.get("message"), ""));
        notification.setType(text(document.get("type"), "GENERAL"));
        notification.setRelatedUserId(text(document.get("relatedUserId"), null));
        notification.setRelatedOrderId(text(document.get("relatedOrderId"), null));
        notification.setRead(Boolean.TRUE.equals(document.get("isRead")));
        Object createdAt = document.get("createdAt");
        if (createdAt instanceof Timestamp) notification.setCreatedAt((Timestamp) createdAt);
        Object orderCreatedAt = document.get("orderCreatedAt");
        if (orderCreatedAt instanceof Timestamp) notification.setOrderCreatedAt((Timestamp) orderCreatedAt);
        notification.setTargetPage(text(document.get("targetPage"), null));
        notification.setProductName(text(document.get("productName"), null));
        notification.setOrderStatus(text(document.get("orderStatus"), null));
        Object orderAmount = document.get("orderAmount");
        if (orderAmount instanceof Number) notification.setOrderAmount(((Number) orderAmount).doubleValue());
        notification.setTransactionId(text(document.get("transactionId"), null));
        Object paymentAmount = document.get("paymentAmount");
        if (paymentAmount instanceof Number) notification.setPaymentAmount(((Number) paymentAmount).doubleValue());
        notification.setPaymentMethod(text(document.get("paymentMethod"), null));
        notification.setPaymentStatus(text(document.get("paymentStatus"), null));
        notification.setDeliveryPartnerId(text(document.get("deliveryPartnerId"), null));
        notification.setDeliveryPartnerName(text(document.get("deliveryPartnerName"), null));
        notification.setPreviousDeliveryStatus(text(document.get("previousDeliveryStatus"), null));
        notification.setDeliveryStatus(text(document.get("deliveryStatus"), null));
        Object deliveryUpdatedAt = document.get("deliveryUpdatedAt");
        if (deliveryUpdatedAt instanceof Timestamp) notification.setDeliveryUpdatedAt((Timestamp) deliveryUpdatedAt);
        return notification;
    }

    private static void validate(NotificationModel notification) {
        if (notification == null) throw new IllegalArgumentException("Notification is required.");
        required(notification.getTitle(), "title");
        required(notification.getMessage(), "message");
        required(notification.getType(), "type");
    }

    private static String registrationRoleKey(String type) {
        if ("REGISTRATION_FARMER".equalsIgnoreCase(clean(type))) return "farmer";
        if ("REGISTRATION_NURSERY".equalsIgnoreCase(clean(type))) return "nursery";
        if ("REGISTRATION_DELIVERY".equalsIgnoreCase(clean(type))) return "delivery";
        throw new IllegalArgumentException("Registration notification type must be Farmer, Nursery, or Delivery Partner.");
    }

    private static void putOptional(Map<String, Object> values, String key, String value) {
        if (value != null && !value.isBlank()) values.put(key, value.trim());
    }

    private static String text(Object value, String fallback) {
        return value instanceof String && !((String) value).isBlank()
                ? ((String) value).trim() : fallback;
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required.");
        return value.trim();
    }

    private static <T> T await(ApiFuture<T> future, String action) {
        try {
            return future.get();
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while attempting to " + action + ".", error);
        } catch (ExecutionException error) {
            Throwable cause = error.getCause() == null ? error : error.getCause();
            throw new IllegalStateException("Could not " + action + " in Firestore.", cause);
        }
    }

    @FunctionalInterface
    private interface BatchOperation {
        void add(WriteBatch batch, DocumentReference ref);
    }
}
