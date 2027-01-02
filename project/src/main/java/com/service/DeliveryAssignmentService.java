package com.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
                        ApiFuture<Boolean> assignmentFuture = ensureAssignment(order);
                        assignmentFuture.addListener(() -> {
                            try {
                                assignmentFuture.get();
                            } catch (Exception assignmentError) {
                                onFailure.accept(unwrap(assignmentError));
                            }
                        }, CALLBACK_EXECUTOR);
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

    public record DeliveryPartner(String id, String name, String mobile, String dutyStatus) { }

    public void listDeliveryPartners(
            BiConsumer<List<DeliveryPartner>, Throwable> callback) {
        ApiFuture<QuerySnapshot> future = db.collection("users")
                .whereEqualTo("role", "delivery").get();
        future.addListener(() -> {
            try {
                List<DeliveryPartner> partners = new ArrayList<>();
                for (DocumentSnapshot document : future.get().getDocuments()) {
                    String duty = defaultText(document.get("dutyStatus"), "On Duty");
                    if ("Off Duty".equalsIgnoreCase(duty)) continue;
                    partners.add(new DeliveryPartner(document.getId(),
                            firstText(document, "name", "fullName"),
                            firstText(document, "mobile", "phone", "mobileNumber"), duty));
                }
                callback.accept(partners, null);
            } catch (Exception error) {
                callback.accept(null, unwrap(error));
            }
        }, CALLBACK_EXECUTOR);
    }

    public void assignToPartnerByNursery(String assignmentId, String nurseryId,
            String partnerId, BiConsumer<Boolean, Throwable> callback) {
        DocumentReference assignmentRef = db.collection(ASSIGNMENTS).document(assignmentId);
        DocumentReference partnerRef = db.collection("users").document(partnerId);
        ApiFuture<Boolean> future = db.runTransaction(transaction -> {
            DocumentSnapshot assignment = transaction.get(assignmentRef).get();
            if (!assignment.exists()) throw new IllegalStateException("This delivery assignment no longer exists.");
            if (!nurseryId.equals(text(assignment.get("nurseryId")))) {
                throw new IllegalStateException("This delivery does not belong to your nursery.");
            }
            if (!"Pending".equalsIgnoreCase(text(assignment.get("assignmentStatus")))
                    || !"Pending".equalsIgnoreCase(text(assignment.get("deliveryStatus")))
                    || !text(assignment.get("deliveryPartnerId")).isBlank()) {
                throw new IllegalStateException("This delivery is no longer available for assignment.");
            }

            DocumentSnapshot partner = transaction.get(partnerRef).get();
            if (!partner.exists() || !"delivery".equalsIgnoreCase(text(partner.get("role")))) {
                throw new IllegalStateException("The selected delivery boy account is unavailable.");
            }
            if ("Off Duty".equalsIgnoreCase(text(partner.get("dutyStatus")))) {
                throw new IllegalStateException("The selected delivery boy is off duty.");
            }

            Map<String, Object> updates = new HashMap<>();
            updates.put("deliveryPartnerId", partnerId);
            updates.put("deliveryPartnerName", firstText(partner, "name", "fullName"));
            updates.put("assignedByNurseryId", nurseryId);
            updates.put("partnerAssignedAt", FieldValue.serverTimestamp());
            updates.put("updatedAt", FieldValue.serverTimestamp());
            transaction.update(assignmentRef, updates);
            return Boolean.TRUE;
        });
        complete(future, callback);
    }

    public void linkPartnerToNursery(String nurseryId, String partnerId,
            BiConsumer<Boolean, Throwable> callback) {
        DocumentReference nurseryRef = db.collection("users").document(nurseryId);
        DocumentReference partnerRef = db.collection("users").document(partnerId);
        ApiFuture<Boolean> future = db.runTransaction(transaction -> {
            DocumentSnapshot nursery = transaction.get(nurseryRef).get();
            DocumentSnapshot partner = transaction.get(partnerRef).get();
            if (!nursery.exists()) {
                throw new IllegalStateException("The nursery account could not be found.");
            }
            if (!partner.exists() || !"delivery".equalsIgnoreCase(text(partner.get("role")))) {
                throw new IllegalStateException("The selected delivery boy account is unavailable.");
            }
            if ("Off Duty".equalsIgnoreCase(text(partner.get("dutyStatus")))) {
                throw new IllegalStateException("The selected delivery boy is off duty.");
            }

            Map<String, Object> updates = new HashMap<>();
            updates.put("assignedDeliveryPartnerId", partnerId);
            updates.put("assignedDeliveryPartnerName", firstText(partner, "name", "fullName"));
            updates.put("assignedDeliveryPartnerMobile",
                    firstText(partner, "mobile", "phone", "mobileNumber"));
            updates.put("deliveryPartnerLinkedAt", FieldValue.serverTimestamp());
            transaction.update(nurseryRef, updates);

            String nurseryName = firstText(nursery, "nurseryName", "name", "fullName");
            if (nurseryName.isBlank()) nurseryName = "A nursery";
            Map<String, Object> partnerUpdates = new HashMap<>();
            partnerUpdates.put("nurseryDriverNotificationTitle", "New Nursery Delivery Assignment");
            partnerUpdates.put("nurseryDriverNotificationMessage", nurseryName
                    + " assigned you as its delivery partner. New orders will appear in your dashboard.");
            partnerUpdates.put("nurseryDriverNotificationNurseryId", nurseryId);
            partnerUpdates.put("nurseryDriverNotificationNurseryName", nurseryName);
            partnerUpdates.put("nurseryDriverNotificationAt", FieldValue.serverTimestamp());
            transaction.update(partnerRef, partnerUpdates);
            return Boolean.TRUE;
        });
        future.addListener(() -> {
            try {
                if (!Boolean.TRUE.equals(future.get())) {
                    callback.accept(Boolean.FALSE, null);
                    return;
                }
                assignExistingNurseryOrders(nurseryId, partnerId, callback);
            } catch (Exception error) {
                callback.accept(Boolean.FALSE, unwrap(error));
            }
        }, CALLBACK_EXECUTOR);
    }

    public ListenerRegistration listenToNurseryLinkedPartner(String nurseryId,
            Consumer<DeliveryPartner> onData, Consumer<Throwable> onFailure) {
        if (nurseryId == null || nurseryId.isBlank()) {
            onFailure.accept(new IllegalStateException("The nursery ID is unavailable."));
            return () -> { };
        }
        return db.collection("users").document(nurseryId).addSnapshotListener((snapshot, error) -> {
            if (error != null) {
                onFailure.accept(error);
            } else if (snapshot == null || !snapshot.exists()) {
                onData.accept(null);
            } else {
                String partnerId = text(snapshot.get("assignedDeliveryPartnerId"));
                if (partnerId.isBlank()) {
                    onData.accept(null);
                } else {
                    onData.accept(new DeliveryPartner(partnerId,
                            text(snapshot.get("assignedDeliveryPartnerName")),
                            text(snapshot.get("assignedDeliveryPartnerMobile")), "Linked"));
                }
            }
        });
    }

    private void assignExistingNurseryOrders(String nurseryId, String partnerId,
            BiConsumer<Boolean, Throwable> callback) {
        try {
            QuerySnapshot confirmedOrders = db.collection(CONFIRMED_ORDERS)
                    .whereEqualTo("nurseryId", nurseryId).get().get();
            for (DocumentSnapshot order : confirmedOrders.getDocuments()) {
                if ("Confirmed".equalsIgnoreCase(text(order.get("orderStatus")))) {
                    ensureAssignment(order).get();
                }
            }

            QuerySnapshot existingAssignments = db.collection(ASSIGNMENTS)
                    .whereEqualTo("nurseryId", nurseryId).get().get();
            DocumentSnapshot partner = db.collection("users").document(partnerId).get().get();
            String partnerName = firstText(partner, "name", "fullName");
            for (DocumentSnapshot assignment : existingAssignments.getDocuments()) {
                ApiFuture<Boolean> updateFuture = db.runTransaction(transaction -> {
                    DocumentSnapshot current = transaction.get(assignment.getReference()).get();
                    if (!current.exists()
                            || !"Pending".equalsIgnoreCase(text(current.get("assignmentStatus")))
                            || !"Pending".equalsIgnoreCase(text(current.get("deliveryStatus")))
                            || !text(current.get("deliveryPartnerId")).isBlank()) {
                        return Boolean.FALSE;
                    }
                    Map<String, Object> updates = new HashMap<>();
                    updates.put("deliveryPartnerId", partnerId);
                    updates.put("deliveryPartnerName", partnerName);
                    updates.put("assignedByNurseryId", nurseryId);
                    updates.put("partnerAssignedAt", FieldValue.serverTimestamp());
                    updates.put("updatedAt", FieldValue.serverTimestamp());
                    transaction.update(current.getReference(), updates);
                    return Boolean.TRUE;
                });
                updateFuture.get();
            }
            callback.accept(Boolean.TRUE, null);
        } catch (Exception error) {
            callback.accept(Boolean.FALSE, unwrap(error));
        }
    }

    private ApiFuture<Boolean> ensureAssignment(DocumentSnapshot order) {
        DocumentReference assignmentRef = db.collection(ASSIGNMENTS).document(order.getId());
        return db.runTransaction(transaction -> {
            DocumentSnapshot existing = transaction.get(assignmentRef).get();
            if (existing.exists()) return Boolean.FALSE;

            Map<String, Object> data = new HashMap<>(order.getData());
            data.putIfAbsent("orderId", order.getId());
            String nurseryId = firstText(order, "nurseryId", "nurseryUid", "assignedByNurseryId");
            String farmerId = firstText(order, "farmerId", "customerId", "buyerId", "customerUid", "userId");
            DocumentSnapshot nursery = null;
            DocumentSnapshot farmer = null;
            if (!nurseryId.isBlank()) {
                nursery = transaction.get(
                        db.collection("users").document(nurseryId)).get();
                if (nursery.exists()) {
                    String pickup = nurseryPickupAddress(nursery);
                    if (!pickup.isBlank()) {
                        data.put("pickupLocation", pickup);
                        data.put("pickupAddress", pickup);
                        data.put("nurseryAddress", pickup);
                    }
                }
            }
            if (!farmerId.isBlank()) {
                farmer = transaction.get(db.collection("users").document(farmerId)).get();
                if (farmer.exists()) {
                    String destination = farmerDeliveryAddress(farmer);
                    if (!destination.isBlank()) {
                        data.put("deliveryLocation", destination);
                        data.put("deliveryAddress", destination);
                    }
                }
            }
            if (nursery != null && nursery.exists()) {
                String linkedPartnerId = text(nursery.get("assignedDeliveryPartnerId"));
                if (!linkedPartnerId.isBlank()) {
                    DocumentSnapshot partner = transaction.get(
                            db.collection("users").document(linkedPartnerId)).get();
                    if (partner.exists()
                            && "delivery".equalsIgnoreCase(text(partner.get("role")))
                            && !"Off Duty".equalsIgnoreCase(text(partner.get("dutyStatus")))) {
                        data.put("deliveryPartnerId", linkedPartnerId);
                        data.put("deliveryPartnerName", firstText(partner, "name", "fullName"));
                        data.put("assignedByNurseryId", nurseryId);
                        data.put("partnerAssignedAt", FieldValue.serverTimestamp());
                    }
                }
            }
            data.put("assignmentStatus", "Pending");
            data.put("deliveryStatus", "Pending");
            data.put("assignedAt", FieldValue.serverTimestamp());
            data.put("deliveryCharge", FIXED_DELIVERY_CHARGE);
            transaction.create(assignmentRef, data);
            return Boolean.TRUE;
        });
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
            if ("Off Duty".equalsIgnoreCase(dutyStatus)
                    && !partnerId.equals(currentPartner)) {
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
            if ((!ownerId.isBlank() && !ownerId.equals(partnerId))
                    || !"Pending".equalsIgnoreCase(current)
                    || !"Pending".equalsIgnoreCase(text(assignment.get("assignmentStatus")))) {
                throw new IllegalStateException("Only a pending delivery assigned to you can be rejected.");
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
            updates.put(timestampField, FieldValue.serverTimestamp());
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
            Map<String, Object> updates = new HashMap<>();
            updates.put("farmerNotifiedAt", FieldValue.serverTimestamp());
            updates.put("assignmentId", ref.getId());
            updates.put("orderId", firstText(assignment, "orderId", "id", assignment.getId()));
            updates.put("deliveryPartnerId", partnerId);
            updates.put("lastActionPartnerId", partnerId);
            addTransitionMetadata(updates, assignment, partnerId, "Delivered", "Farmer Notified");
            transaction.update(ref, updates);
            transaction.update(ref, "farmerNotifiedAt", FieldValue.serverTimestamp());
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
        return listenToUserProfile(partnerId, onProfile, onFailure);
    }

    public ListenerRegistration listenToUserProfile(String userId,
            Consumer<Map<String, Object>> onProfile, Consumer<Throwable> onFailure) {
        if (userId == null || userId.isBlank()) {
            onFailure.accept(new IllegalStateException("The user ID is unavailable."));
            return () -> { };
        }
        return db.collection("users").document(userId).addSnapshotListener((snapshot, error) -> {
            if (error != null) {
                onFailure.accept(error);
            } else if (snapshot == null) {
                onFailure.accept(new IllegalStateException("Firestore returned no user profile snapshot."));
            } else {
                onProfile.accept(snapshot.exists() && snapshot.getData() != null
                        ? new HashMap<>(snapshot.getData()) : Map.of());
            }
        });
    }

    public ListenerRegistration listenToLinkedNurseryProfile(String partnerId,
            BiConsumer<String, Map<String, Object>> onProfile,
            Consumer<Throwable> onFailure) {
        if (partnerId == null || partnerId.isBlank()) {
            onFailure.accept(new IllegalStateException("The delivery partner ID is unavailable."));
            return () -> { };
        }
        return db.collection("users")
                .whereEqualTo("assignedDeliveryPartnerId", partnerId)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        onFailure.accept(error);
                    } else if (snapshot == null) {
                        onFailure.accept(new IllegalStateException("Firestore returned no linked nursery profile."));
                    } else if (snapshot.isEmpty()) {
                        onProfile.accept("", Map.of());
                    } else {
                        DocumentSnapshot nursery = snapshot.getDocuments().get(0);
                        onProfile.accept(nursery.getId(), nursery.getData() == null
                                ? Map.of() : new HashMap<>(nursery.getData()));
                    }
                });
    }

    public void updatePartnerLocation(String partnerId, String address,
            double latitude, double longitude, BiConsumer<Boolean, Throwable> callback) {
        if (partnerId == null || partnerId.isBlank()) {
            callback.accept(Boolean.FALSE,
                    new IllegalStateException("The delivery partner ID is unavailable."));
            return;
        }
        if (address == null || address.isBlank()) {
            callback.accept(Boolean.FALSE,
                    new IllegalArgumentException("Enter or select a delivery partner location."));
            return;
        }
        Map<String, Object> updates = new HashMap<>();
        updates.put("location", address.trim());
        updates.put("address", address.trim());
        updates.put("latitude", latitude);
        updates.put("longitude", longitude);
        updates.put("locationUpdatedAt", FieldValue.serverTimestamp());
        ApiFuture<WriteResult> future = db.collection("users").document(partnerId).update(updates);
        future.addListener(() -> {
            try {
                future.get();
                callback.accept(Boolean.TRUE, null);
            } catch (Exception error) {
                callback.accept(Boolean.FALSE, unwrap(error));
            }
        }, CALLBACK_EXECUTOR);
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
        assignment.setFarmerId(firstText(document,
                "farmerId", "customerId", "buyerId", "customerUid", "userId"));
        assignment.setFarmerName(firstText(document, "farmerName", "buyerName", "customerName"));
        assignment.setFarmerPhone(firstText(document, "farmerPhone", "buyerPhone", "customerPhone", "mobileNumber"));
        assignment.setNurseryId(firstText(document, "nurseryId", "nurseryUid", "assignedByNurseryId"));
        assignment.setNurseryName(text(document.get("nurseryName")));
        assignment.setNurseryPhone(firstText(document, "nurseryPhone", "nurseryMobile"));
        assignment.setDeliveryPartnerId(text(document.get("deliveryPartnerId")));
        assignment.setDeliveryPartnerName(text(document.get("deliveryPartnerName")));
        assignment.setAssignedByNurseryId(text(document.get("assignedByNurseryId")));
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
        Object partnerAssignedAt = document.get("partnerAssignedAt");
        if (partnerAssignedAt instanceof Timestamp) {
            assignment.setPartnerAssignedAt((Timestamp) partnerAssignedAt);
        }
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
        // Object assignedAt = document.get("assignedAt");
        // if (assignedAt instanceof Timestamp) assignment.setAssignedAt((Timestamp) assignedAt);
        // Object deliveredAt = document.get("deliveredAt");
        // if (deliveredAt instanceof Timestamp) assignment.setDeliveredAt((Timestamp) deliveredAt);
        Object charge = document.get("deliveryCharge");
        assignment.setDeliveryCharge(charge instanceof Number
            ? ((Number) charge).intValue() : FIXED_DELIVERY_CHARGE);
        assignment.setFarmerNotified(document.get("farmerNotifiedAt") != null);
        return assignment;
    }

    private static String nurseryPickupAddress(DocumentSnapshot nursery) {
        String address = firstText(nursery, "address", "fullAddress", "location");
        if (!address.isBlank()) return address;
        List<String> parts = new ArrayList<>();
        for (String field : List.of("city", "district", "state", "pincode", "pinCode")) {
            String value = text(nursery.get(field));
            if (!value.isBlank()) parts.add(value);
        }
        return String.join(", ", parts);
    }

    private static String farmerDeliveryAddress(DocumentSnapshot farmer) {
        String address = firstText(farmer,
                "address", "fullAddress", "location", "deliveryLocation", "deliveryAddress");
        if (!address.isBlank()) return address;
        List<String> parts = new ArrayList<>();
        for (String field : List.of("city", "district", "state", "pincode", "pinCode")) {
            String value = text(farmer.get(field));
            if (!value.isBlank()) parts.add(value);
        }
        return String.join(", ", parts);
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
        // for (DeliveryAssignmentModel assignment : assignments) {
        //     String assignedPartner = assignment.getDeliveryPartnerId();
        //     boolean owned = partnerId != null && partnerId.equals(assignedPartner);
        //     boolean open = assignedPartner == null || assignedPartner.isBlank();
        //     boolean availableToPartner = owned || open;
        //     if (availableToPartner && assignment.getAssignedAt() != null
        //             && assignment.getAssignedAt().toDate().toInstant()
        //                 .atZone(ZoneId.systemDefault()).toLocalDate().equals(today)) {
        //         todayCount++;
        //     }
        //     if (availableToPartner && "Pending".equalsIgnoreCase(assignment.getAssignmentStatus())) {
        //         pendingCount++;
        //     }
        //     if (owned && "Delivered".equalsIgnoreCase(assignment.getDeliveryStatus())) {
        //         completedCount++;
        //     }
        // }
        // return new DeliveryDashboardStats(todayCount, pendingCount, completedCount,
        //     completedCount * FIXED_DELIVERY_CHARGE);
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
