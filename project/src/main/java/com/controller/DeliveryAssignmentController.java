package com.controller;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import com.google.cloud.firestore.ListenerRegistration;
import com.model.DeliveryAssignmentModel;
import com.service.DeliveryAssignmentService;
import com.service.DeliveryAssignmentService.DeliveryDashboardStats;
import com.service.DeliveryAssignmentService.DeliveryPartner;

/** Checkout/navigation-facing controller for delivery assignments. */
public class DeliveryAssignmentController {
    private final DeliveryAssignmentService service = new DeliveryAssignmentService();

    public ListenerRegistration listen(String partnerId,
            BiConsumer<List<DeliveryAssignmentModel>, DeliveryDashboardStats> onData,
            Consumer<Throwable> onFailure) {
        return service.listenToAssignments(partnerId, onData, onFailure);
    }

    public ListenerRegistration listenToAllAssignments(
            Consumer<List<DeliveryAssignmentModel>> onData,
            Consumer<Throwable> onFailure) {
        return service.listenToAllAssignments(onData, onFailure);
    }

    public void listDeliveryPartners(BiConsumer<List<DeliveryPartner>, Throwable> callback) {
        service.listDeliveryPartners(callback);
    }

    public void assignToPartnerByNursery(String assignmentId, String nurseryId,
            String partnerId, BiConsumer<Boolean, Throwable> callback) {
        service.assignToPartnerByNursery(assignmentId, nurseryId, partnerId, callback);
    }

    public void linkPartnerToNursery(String nurseryId, String partnerId,
            BiConsumer<Boolean, Throwable> callback) {
        service.linkPartnerToNursery(nurseryId, partnerId, callback);
    }

    public ListenerRegistration listenToNurseryLinkedPartner(String nurseryId,
            Consumer<DeliveryPartner> onData, Consumer<Throwable> onFailure) {
        return service.listenToNurseryLinkedPartner(nurseryId, onData, onFailure);
    }

    public void accept(String documentId, String partnerId,
            BiConsumer<Boolean, Throwable> callback) {
        service.acceptAssignment(documentId, partnerId, callback);
    }

    public void reject(String documentId, String partnerId, String reason,
            BiConsumer<Boolean, Throwable> callback) {
        service.rejectAssignment(documentId, partnerId, reason, callback);
    }

    public void advance(String documentId, String partnerId, String status,
            BiConsumer<Boolean, Throwable> callback) {
        service.advanceDelivery(documentId, partnerId, status, callback);
    }

    public void notifyFarmer(String documentId, String partnerId,
            BiConsumer<Boolean, Throwable> callback) {
        service.markFarmerNotified(documentId, partnerId, callback);
    }

    public ListenerRegistration listenToPartnerProfile(String partnerId,
            Consumer<Map<String, Object>> onProfile, Consumer<Throwable> onFailure) {
        return service.listenToPartnerProfile(partnerId, onProfile, onFailure);
    }

    public ListenerRegistration listenToUserProfile(String userId,
            Consumer<Map<String, Object>> onProfile, Consumer<Throwable> onFailure) {
        return service.listenToUserProfile(userId, onProfile, onFailure);
    }

    public ListenerRegistration listenToLinkedNurseryProfile(String partnerId,
            BiConsumer<String, Map<String, Object>> onProfile,
            Consumer<Throwable> onFailure) {
        return service.listenToLinkedNurseryProfile(partnerId, onProfile, onFailure);
    }

    public void updatePartnerLocation(String partnerId, String address,
            double latitude, double longitude, BiConsumer<Boolean, Throwable> callback) {
        service.updatePartnerLocation(partnerId, address, latitude, longitude, callback);
    }

    public void updateDutyStatus(String partnerId, boolean onDuty,
            BiConsumer<Boolean, Throwable> callback) {
        service.updateDutyStatus(partnerId, onDuty, callback);
    }
}
