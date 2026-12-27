package com.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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

    /** Read-only assignment listener for dashboards that need every delivery. */
    public ListenerRegistration listenToAllAssignments(
            Consumer<List<DeliveryAssignmentModel>> onData,
            Consumer<Throwable> onFailure) {
        java.util.concurrent.atomic.AtomicBoolean active =
                new java.util.concurrent.atomic.AtomicBoolean(true);
        ListenerRegistration registration = db.collection(ASSIGNMENTS)
                .addSnapshotListener((snapshot, error) -> {
                    if (!active.get()) return;
                    if (error != null) {
                        onFailure.accept(error);
                        return;
                    }
                    if (snapshot == null) return;
                    try {
                        List<DeliveryAssignmentModel> assignments = new ArrayList<>();
                        for (DocumentSnapshot document : snapshot.getDocuments()) {
                            assignments.add(readAssignment(document));
                        }
                        onData.accept(assignments);
                    } catch (RuntimeException mappingError) {
                        onFailure.accept(mappingError);
                    }
                });
        return () -> {
            active.set(false);
            registration.remove();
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
            String dutyStatus = text(user.get("dutyStatus"));
            if ("Off Duty".equalsIgnoreCase(dutyStatus)) {
                throw new IllegalStateException("Turn On Duty before accepting an assignment.");
            }
            String partnerName = user.exists() ? text(user.get("name")) : "";

            Map<String, Object> updates = new HashMap<>();
            updates.put("deliveryPartnerId", partnerId);
            if (!partnerName.isBlank()) updates.put("deliveryPartnerName", partnerName);
            updates.put("assignmentStatus", "Accepted");
            updates.put("deliveryStatus", "Accepted");
            updates.put("acceptedAt", FieldValue.serverTimestamp());
            updates.put("partnerAssignedAt", FieldValue.serverTimestamp());
            addTransitionMetadata(updates, assignment, partnerId,
                    text(assignment.get("deliveryStatus")), "Accepted");
            transaction.update(assignmentRef, updates);
            return Boolean.TRUE;
        });
        complete(future, callback);
    }

    public void rejectAssignment(String documentId, String partnerId, String reason,
            BiConsumer<Boolean, Throwable> callback) {
        DocumentReference ref = db.collection(ASSIGNMENTS).document(documentId);
        ApiFuture<Boolean> future = db.runTransaction(transaction -> {
            DocumentSnapshot assignment = transaction.get(ref).get();
            if (!assignment.exists()) throw new IllegalStateException("This assignment no longer exists.");
            String ownerId = text(assignment.get("deliveryPartnerId"));
            String current = defaultText(assignment.get("deliveryStatus"), "Pending");
            if (!ownerId.isBlank() || !"Pending".equalsIgnoreCase(current)
                    || !"Pending".equalsIgnoreCase(text(assignment.get("assignmentStatus")))) {
                throw new IllegalStateException("Only an unassigned pending delivery can be rejected.");
            }
            Map<String, Object> updates = new HashMap<>();
            updates.put("assignmentId", ref.getId());
            updates.put("orderId", firstText(assignment, "orderId", "id", assignment.getId()));
            updates.put("deliveryPartnerId", partnerId);
            updates.put("lastActionPartnerId", partnerId);
            updates.put("assignmentStatus", "Rejected");
            updates.put("deliveryStatus", "Rejected");
            updates.put("rejectedAt", FieldValue.serverTimestamp());
            addTransitionMetadata(updates, assignment, partnerId, current, "Rejected");
            if (reason != null && !reason.isBlank()) updates.put("rejectionReason", reason.trim());
            transaction.update(ref, updates);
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
            updates.put("assignmentId", ref.getId());
            updates.put("orderId", firstText(assignment, "orderId", "id", assignment.getId()));
            updates.put("deliveryPartnerId", partnerId);
            updates.put(timestampField, FieldValue.serverTimestamp());
            if ("Delivered".equals(nextStatus)) updates.put("assignmentStatus", "Completed");
            addTransitionMetadata(updates, assignment, partnerId,
                    text(assignment.get("deliveryStatus")), nextStatus);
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
            Map<String, Object> updates = new HashMap<>();
            updates.put("farmerNotifiedAt", FieldValue.serverTimestamp());
            updates.put("assignmentId", ref.getId());
            updates.put("orderId", firstText(assignment, "orderId", "id", assignment.getId()));
            updates.put("deliveryPartnerId", partnerId);
            updates.put("lastActionPartnerId", partnerId);
            addTransitionMetadata(updates, assignment, partnerId, "Delivered", "Farmer Notified");
            transaction.update(ref, updates);
            return Boolean.TRUE;
        });
        complete(future, callback);
    }

    private static void addTransitionMetadata(Map<String, Object> updates,
            DocumentSnapshot assignment, String partnerId, String previous, String current) {
        updates.put("assignmentId", assignment.getId());
        updates.put("orderId", firstText(assignment, "orderId", "id", assignment.getId()));
        updates.put("previousStatus", previous == null || previous.isBlank() ? "Unknown" : previous);
        updates.put("currentStatus", current);
        updates.put("statusUpdatedAt", FieldValue.serverTimestamp());
        updates.put("updatedAt", FieldValue.serverTimestamp());
        updates.put("lastActionPartnerId", partnerId);
    }

    public ListenerRegistration listenToPartnerProfile(String partnerId,
            Consumer<Map<String, Object>> onProfile, Consumer<Throwable> onFailure) {
        if (partnerId == null || partnerId.isBlank()) {
            onFailure.accept(new IllegalStateException("The delivery partner ID is unavailable."));
            return () -> { };
        }
        return db.collection("users").document(partnerId).addSnapshotListener((snapshot, error) -> {
            if (error != null) {
                onFailure.accept(error);
            } else if (snapshot == null) {
                onFailure.accept(new IllegalStateException("Firestore returned no partner profile snapshot."));
            } else {
                onProfile.accept(snapshot.exists() && snapshot.getData() != null
                        ? new HashMap<>(snapshot.getData()) : Map.of());
            }
        });
    }

    public void updateDutyStatus(String partnerId, boolean onDuty,
            BiConsumer<Boolean, Throwable> callback) {
        if (partnerId == null || partnerId.isBlank()) {
            callback.accept(Boolean.FALSE, new IllegalStateException("The delivery partner ID is unavailable."));
            return;
        }
        Map<String, Object> updates = new HashMap<>();
        updates.put("dutyStatus", onDuty ? "On Duty" : "Off Duty");
        updates.put("dutyStatusUpdatedAt", FieldValue.serverTimestamp());
        ApiFuture<WriteResult> future = db.collection("users").document(partnerId)
                .set(updates, com.google.cloud.firestore.SetOptions.merge());
        future.addListener(() -> {
            try {
                future.get();
                callback.accept(Boolean.TRUE, null);
            } catch (Exception error) {
                callback.accept(Boolean.FALSE, unwrap(error));
            }
        }, CALLBACK_EXECUTOR);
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
        assignment.setFarmerPhone(firstText(document, "farmerPhone", "buyerPhone", "customerPhone", "mobileNumber"));
        assignment.setNurseryId(text(document.get("nurseryId")));
        assignment.setNurseryName(text(document.get("nurseryName")));
        assignment.setNurseryPhone(firstText(document, "nurseryPhone", "nurseryMobile"));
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
        assignment.setPreviousStatus(text(document.get("previousStatus")));
        assignment.setCurrentStatus(text(document.get("currentStatus")));
        assignment.setPaymentStatus(text(document.get("paymentStatus")));
        Object assignedAt = document.get("assignedAt");
        if (assignedAt instanceof Timestamp) assignment.setAssignedAt((Timestamp) assignedAt);
        Object acceptedAt = document.get("acceptedAt");
        if (acceptedAt instanceof Timestamp) assignment.setAcceptedAt((Timestamp) acceptedAt);
        Object pickedUpAt = document.get("pickedUpAt");
        if (pickedUpAt instanceof Timestamp) assignment.setPickedUpAt((Timestamp) pickedUpAt);
        Object inTransitAt = document.get("inTransitAt");
        if (inTransitAt instanceof Timestamp) assignment.setInTransitAt((Timestamp) inTransitAt);
        Object deliveredAt = document.get("deliveredAt");
        if (deliveredAt instanceof Timestamp) assignment.setDeliveredAt((Timestamp) deliveredAt);
        Object rejectedAt = document.get("rejectedAt");
        if (rejectedAt instanceof Timestamp) assignment.setRejectedAt((Timestamp) rejectedAt);
        Object statusUpdatedAt = document.get("statusUpdatedAt");
        if (statusUpdatedAt instanceof Timestamp) assignment.setStatusUpdatedAt((Timestamp) statusUpdatedAt);
        Object updatedAt = document.get("updatedAt");
        if (updatedAt instanceof Timestamp) assignment.setUpdatedAt((Timestamp) updatedAt);
        Object paymentUpdatedAt = document.get("paymentUpdatedAt");
        if (paymentUpdatedAt instanceof Timestamp) assignment.setPaymentUpdatedAt((Timestamp) paymentUpdatedAt);
        Object farmerNotifiedAt = document.get("farmerNotifiedAt");
        if (farmerNotifiedAt instanceof Timestamp) assignment.setFarmerNotifiedAt((Timestamp) farmerNotifiedAt);
        assignment.setRejectionReason(text(document.get("rejectionReason")));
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
        int totalEarnings = 0;
        Set<String> counted = new HashSet<>();
        for (DeliveryAssignmentModel assignment : assignments) {
            String assignmentId = assignment.getDocumentId();
            if (assignmentId == null || !counted.add(assignmentId)) continue;
            String assignedPartner = assignment.getDeliveryPartnerId();
            boolean owned = partnerId != null && partnerId.equals(assignedPartner);
            boolean open = assignedPartner == null || assignedPartner.isBlank();
            String status = text(assignment.getDeliveryStatus());
            boolean cancelled = "Rejected".equalsIgnoreCase(status)
                    || "Cancelled".equalsIgnoreCase(status) || "Canceled".equalsIgnoreCase(status);
            Timestamp deliveredAt = assignment.getDeliveredAt();
            if (owned && !cancelled && "Delivered".equalsIgnoreCase(status) && deliveredAt != null
                    && deliveredAt.toDate().toInstant()
                        .atZone(ZoneId.systemDefault()).toLocalDate().equals(today)) {
                todayCount++;
            }
            if ((open || owned) && "Pending".equalsIgnoreCase(assignment.getAssignmentStatus())) {
                pendingCount++;
            }
            if (owned && "Delivered".equalsIgnoreCase(status)) {
                completedCount++;
                totalEarnings += Math.max(0, assignment.getDeliveryCharge());
            }
        }
        return new DeliveryDashboardStats(todayCount, pendingCount, completedCount, totalEarnings);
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
