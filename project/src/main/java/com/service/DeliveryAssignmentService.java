package com.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import com.config.FirebaseConfig;
import com.google.api.core.ApiFuture;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.FieldValue;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.ListenerRegistration;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.WriteResult;
import com.model.DeliveryAssignmentModel;

/** Firestore operations and live statistics for delivery assignments. */
public class DeliveryAssignmentService {
    private static final String ASSIGNMENTS = "delivery_assignments";
    private static final String CONFIRMED_ORDERS = "confirmed_orders";
    private static final int FIXED_DELIVERY_CHARGE = 30;
    private static final Executor CALLBACK_EXECUTOR = Runnable::run;
    private final Firestore db = FirebaseConfig.getFirestore();

    public ListenerRegistration listenToAssignments(String partnerId,
            BiConsumer<List<DeliveryAssignmentModel>, DeliveryDashboardStats> onData,
            Consumer<Throwable> onFailure) {
        ListenerRegistration[] listeners = new ListenerRegistration[2];
        java.util.concurrent.atomic.AtomicBoolean active =
            new java.util.concurrent.atomic.AtomicBoolean(true);

        listeners[0] = db.collection(ASSIGNMENTS).addSnapshotListener((snapshot, error) -> {
            if (!active.get()) return;
            if (error != null) {
                onFailure.accept(error);
                return;
            }
            if (snapshot == null) return;
            List<DeliveryAssignmentModel> assignments = new ArrayList<>();
            for (DocumentSnapshot document : snapshot.getDocuments()) {
                assignments.add(readAssignment(document));
            }
            onData.accept(assignments, calculateStats(assignments, partnerId));
        });

        try {
            listeners[1] = db.collection(CONFIRMED_ORDERS).addSnapshotListener((snapshot, error) -> {
                if (!active.get()) return;
                if (error != null) {
                    onFailure.accept(error);
                    return;
                }
                if (snapshot == null) return;
                for (DocumentSnapshot order : snapshot.getDocuments()) {
                    if ("Confirmed".equalsIgnoreCase(text(order.get("orderStatus")))) {
                        ensureAssignment(order, onFailure);
                    }
                }
            });
        } catch (RuntimeException error) {
            active.set(false);
            listeners[0].remove();
            throw error;
        }

        return () -> {
            active.set(false);
            if (listeners[0] != null) listeners[0].remove();
            if (listeners[1] != null) listeners[1].remove();
        };
    }

    private void ensureAssignment(DocumentSnapshot order, Consumer<Throwable> onFailure) {
        DocumentReference assignmentRef = db.collection(ASSIGNMENTS).document(order.getId());
        ApiFuture<Boolean> future = db.runTransaction(transaction -> {
            DocumentSnapshot existing = transaction.get(assignmentRef).get();
            if (existing.exists()) return Boolean.FALSE;

            Map<String, Object> data = new HashMap<>(order.getData());
            data.putIfAbsent("orderId", order.getId());
            data.put("assignmentStatus", "Pending");
            data.put("deliveryStatus", "Pending");
            data.put("assignedAt", FieldValue.serverTimestamp());
            data.put("deliveryCharge", FIXED_DELIVERY_CHARGE);
            transaction.create(assignmentRef, data);
            return Boolean.TRUE;
        });
        future.addListener(() -> {
            try {
                future.get();
            } catch (Exception error) {
                onFailure.accept(unwrap(error));
            }
        }, CALLBACK_EXECUTOR);
    }

    public void acceptAssignment(String documentId, String partnerId,
            BiConsumer<Boolean, Throwable> callback) {
        DocumentReference assignmentRef = db.collection(ASSIGNMENTS).document(documentId);
        DocumentReference userRef = db.collection("users").document(partnerId);
        ApiFuture<Boolean> future = db.runTransaction(transaction -> {
            DocumentSnapshot assignment = transaction.get(assignmentRef).get();
            if (!assignment.exists()) throw new IllegalStateException("This delivery assignment no longer exists.");
            String currentPartner = text(assignment.get("deliveryPartnerId"));
            if (!currentPartner.isBlank() && !currentPartner.equals(partnerId)) {
                throw new IllegalStateException("This assignment has already been accepted by another partner.");
            }
            if (!"Pending".equalsIgnoreCase(text(assignment.get("assignmentStatus")))) {
                throw new IllegalStateException("This assignment is no longer pending.");
            }
            DocumentSnapshot user = transaction.get(userRef).get();
            String partnerName = user.exists() ? text(user.get("name")) : "";

            Map<String, Object> updates = new HashMap<>();
            updates.put("deliveryPartnerId", partnerId);
            if (!partnerName.isBlank()) updates.put("deliveryPartnerName", partnerName);
            updates.put("assignmentStatus", "Accepted");
            updates.put("deliveryStatus", "Accepted");
            updates.put("acceptedAt", FieldValue.serverTimestamp());
            updates.put("statusUpdatedAt", FieldValue.serverTimestamp());
            transaction.update(assignmentRef, updates);
            return Boolean.TRUE;
        });
        complete(future, callback);
    }

    public void advanceDelivery(String documentId, String partnerId, String nextStatus,
            BiConsumer<Boolean, Throwable> callback) {
        String expectedStatus;
        String timestampField;
        switch (nextStatus) {
            case "Picked Up" -> { expectedStatus = "Accepted"; timestampField = "pickedUpAt"; }
            case "In Transit" -> { expectedStatus = "Picked Up"; timestampField = "inTransitAt"; }
            case "Delivered" -> { expectedStatus = "In Transit"; timestampField = "deliveredAt"; }
            default -> {
                callback.accept(Boolean.FALSE, new IllegalArgumentException("Unsupported delivery status."));
                return;
            }
        }

        DocumentReference ref = db.collection(ASSIGNMENTS).document(documentId);
        ApiFuture<Boolean> future = db.runTransaction(transaction -> {
            DocumentSnapshot assignment = transaction.get(ref).get();
            if (!assignment.exists()) throw new IllegalStateException("This delivery assignment no longer exists.");
            if (!partnerId.equals(text(assignment.get("deliveryPartnerId")))) {
                throw new IllegalStateException("This assignment belongs to another delivery partner.");
            }
            if (!expectedStatus.equalsIgnoreCase(text(assignment.get("deliveryStatus")))) {
                throw new IllegalStateException("Delivery status changed. Refresh the assignment and try again.");
            }
            Map<String, Object> updates = new HashMap<>();
            updates.put("deliveryStatus", nextStatus);
            updates.put(timestampField, FieldValue.serverTimestamp());
            updates.put("statusUpdatedAt", FieldValue.serverTimestamp());
            if ("Delivered".equals(nextStatus)) updates.put("assignmentStatus", "Completed");
            transaction.update(ref, updates);
            return Boolean.TRUE;
        });
        complete(future, callback);
    }

    public void markFarmerNotified(String documentId, String partnerId,
            BiConsumer<Boolean, Throwable> callback) {
        DocumentReference ref = db.collection(ASSIGNMENTS).document(documentId);
        ApiFuture<Boolean> future = db.runTransaction(transaction -> {
            DocumentSnapshot assignment = transaction.get(ref).get();
            if (!assignment.exists()) throw new IllegalStateException("This delivery assignment no longer exists.");
            if (!partnerId.equals(text(assignment.get("deliveryPartnerId")))) {
                throw new IllegalStateException("This assignment belongs to another delivery partner.");
            }
            if (!"Delivered".equalsIgnoreCase(text(assignment.get("deliveryStatus")))) {
                throw new IllegalStateException("The order must be marked Delivered first.");
            }
            if (assignment.get("farmerNotifiedAt") != null) {
                throw new IllegalStateException("The farmer was already notified for this delivery.");
            }
            transaction.update(ref, "farmerNotifiedAt", FieldValue.serverTimestamp());
            return Boolean.TRUE;
        });
        complete(future, callback);
    }

    /** Reloads an assignment after a successful state write for notification details. */
    public DeliveryAssignmentModel getAssignmentByDocumentId(String documentId) {
        if (documentId == null || documentId.isBlank()) {
            throw new IllegalArgumentException("Assignment document ID is required.");
        }
        try {
            DocumentSnapshot document = db.collection(ASSIGNMENTS).document(documentId.trim()).get().get();
            if (!document.exists()) throw new IllegalStateException("This delivery assignment no longer exists.");
            return readAssignment(document);
        } catch (Exception error) {
            throw new IllegalStateException("Could not reload the saved delivery assignment.", error);
        }
    }

    private static void complete(ApiFuture<Boolean> future,
            BiConsumer<Boolean, Throwable> callback) {
        future.addListener(() -> {
            try {
                callback.accept(future.get(), null);
            } catch (Exception error) {
                callback.accept(Boolean.FALSE, unwrap(error));
            }
        }, CALLBACK_EXECUTOR);
    }

    private static Throwable unwrap(Exception error) {
        return error.getCause() == null ? error : error.getCause();
    }

    private static DeliveryAssignmentModel readAssignment(DocumentSnapshot document) {
        DeliveryAssignmentModel assignment = new DeliveryAssignmentModel();
        assignment.setDocumentId(document.getId());
        assignment.setOrderId(firstText(document, "orderId", "id", document.getId()));
        assignment.setFarmerId(firstText(document, "farmerId", "customerId", ""));
        assignment.setFarmerName(firstText(document, "farmerName", "buyerName", "customerName"));
        assignment.setNurseryId(text(document.get("nurseryId")));
        assignment.setNurseryName(text(document.get("nurseryName")));
        assignment.setDeliveryPartnerId(text(document.get("deliveryPartnerId")));
        assignment.setDeliveryPartnerName(text(document.get("deliveryPartnerName")));
        assignment.setProductId(firstText(document, "productId", "cropId", ""));
        assignment.setProductName(firstText(document, "productName", "cropName", "plantName"));
        Object quantity = document.get("quantity");
        if (quantity instanceof Number) assignment.setQuantity(((Number) quantity).intValue());
        Number amount = firstNumber(document, "totalAmount", "orderAmount", "cropPrice", "amount");
        if (amount != null && Double.isFinite(amount.doubleValue()) && amount.doubleValue() >= 0) {
            assignment.setOrderAmount(amount.doubleValue());
        }
        String pickup = firstText(document, "pickupLocation", "nurseryAddress", "pickupAddress");
        assignment.setPickupLocation(pickup.isBlank() ? "Pickup location not provided" : pickup);
        String delivery = firstText(document, "deliveryLocation", "deliveryAddress");
        String city = text(document.get("city"));
        if (!city.isBlank() && !delivery.toLowerCase().contains(city.toLowerCase())) {
            delivery = delivery.isBlank() ? city : delivery + ", " + city;
        }
        assignment.setDeliveryLocation(delivery.isBlank() ? "Delivery location not provided" : delivery);
        assignment.setAssignmentStatus(defaultText(document.get("assignmentStatus"), "Pending"));
        assignment.setDeliveryStatus(defaultText(document.get("deliveryStatus"), "Pending"));
        Object assignedAt = document.get("assignedAt");
        if (assignedAt instanceof Timestamp) assignment.setAssignedAt((Timestamp) assignedAt);
        Object acceptedAt = document.get("acceptedAt");
        if (acceptedAt instanceof Timestamp) assignment.setAcceptedAt((Timestamp) acceptedAt);
        Object statusUpdatedAt = document.get("statusUpdatedAt");
        if (statusUpdatedAt instanceof Timestamp) assignment.setStatusUpdatedAt((Timestamp) statusUpdatedAt);
        Object deliveredAt = document.get("deliveredAt");
        if (deliveredAt instanceof Timestamp) assignment.setDeliveredAt((Timestamp) deliveredAt);
        Object charge = document.get("deliveryCharge");
        assignment.setDeliveryCharge(charge instanceof Number
            ? ((Number) charge).intValue() : FIXED_DELIVERY_CHARGE);
        assignment.setFarmerNotified(document.get("farmerNotifiedAt") != null);
        return assignment;
    }

    private static DeliveryDashboardStats calculateStats(
            List<DeliveryAssignmentModel> assignments, String partnerId) {
        LocalDate today = LocalDate.now(ZoneId.systemDefault());
        int todayCount = 0;
        int pendingCount = 0;
        int completedCount = 0;
        for (DeliveryAssignmentModel assignment : assignments) {
            String assignedPartner = assignment.getDeliveryPartnerId();
            boolean owned = partnerId != null && partnerId.equals(assignedPartner);
            boolean open = assignedPartner == null || assignedPartner.isBlank();
            boolean availableToPartner = owned || open;
            if (availableToPartner && assignment.getAssignedAt() != null
                    && assignment.getAssignedAt().toDate().toInstant()
                        .atZone(ZoneId.systemDefault()).toLocalDate().equals(today)) {
                todayCount++;
            }
            if (availableToPartner && "Pending".equalsIgnoreCase(assignment.getAssignmentStatus())) {
                pendingCount++;
            }
            if (owned && "Delivered".equalsIgnoreCase(assignment.getDeliveryStatus())) {
                completedCount++;
            }
        }
        return new DeliveryDashboardStats(todayCount, pendingCount, completedCount,
            completedCount * FIXED_DELIVERY_CHARGE);
    }

    private static Number firstNumber(DocumentSnapshot document, String... names) {
        for (String name : names) {
            Object value = document.get(name);
            if (value instanceof Number) return (Number) value;
        }
        return null;
    }

    private static String firstText(DocumentSnapshot document, String... names) {
        for (String name : names) {
            String value = text(document.get(name));
            if (!value.isBlank()) return value;
        }
        return "";
    }

    private static String defaultText(Object value, String fallback) {
        String text = text(value);
        return text.isBlank() ? fallback : text;
    }

    private static String text(Object value) {
        return value instanceof String ? ((String) value).trim() : "";
    }

    public static final class DeliveryDashboardStats {
        private final int todayDeliveries;
        private final int pendingAssignments;
        private final int completedDeliveries;
        private final int totalEarnings;

        public DeliveryDashboardStats(int todayDeliveries, int pendingAssignments,
                int completedDeliveries, int totalEarnings) {
            this.todayDeliveries = todayDeliveries;
            this.pendingAssignments = pendingAssignments;
            this.completedDeliveries = completedDeliveries;
            this.totalEarnings = totalEarnings;
        }
        public int getTodayDeliveries() { return todayDeliveries; }
        public int getPendingAssignments() { return pendingAssignments; }
        public int getCompletedDeliveries() { return completedDeliveries; }
        public int getTotalEarnings() { return totalEarnings; }
    }
}
