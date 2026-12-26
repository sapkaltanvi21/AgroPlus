package com.controller;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import com.google.cloud.firestore.ListenerRegistration;
import com.model.DeliveryAssignmentModel;
import com.service.DeliveryAssignmentService;
import com.service.DeliveryAssignmentService.DeliveryDashboardStats;

/** Checkout/navigation-facing controller for delivery assignments. */
public class DeliveryAssignmentController {
    private final DeliveryAssignmentService service = new DeliveryAssignmentService();

    public ListenerRegistration listen(String partnerId,
            BiConsumer<List<DeliveryAssignmentModel>, DeliveryDashboardStats> onData,
            Consumer<Throwable> onFailure) {
        return service.listenToAssignments(partnerId, onData, onFailure);
    }

    public void accept(String documentId, String partnerId,
            BiConsumer<Boolean, Throwable> callback) {
        service.acceptAssignment(documentId, partnerId, callback);
    }

    public void advance(String documentId, String partnerId, String status,
            BiConsumer<Boolean, Throwable> callback) {
        service.advanceDelivery(documentId, partnerId, status, callback);
    }

    public void notifyFarmer(String documentId, String partnerId,
            BiConsumer<Boolean, Throwable> callback) {
        service.markFarmerNotified(documentId, partnerId, callback);
    }
}
