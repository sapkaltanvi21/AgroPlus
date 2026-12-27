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
    private final NotificationController notificationController = new NotificationController();

    public ListenerRegistration listen(String partnerId,
            BiConsumer<List<DeliveryAssignmentModel>, DeliveryDashboardStats> onData,
            Consumer<Throwable> onFailure) {
        return service.listenToAssignments(partnerId, onData, onFailure);
    }

    public void accept(String documentId, String partnerId,
            BiConsumer<Boolean, Throwable> callback) {
        service.acceptAssignment(documentId, partnerId, (saved, error) -> {
            if (error != null || !Boolean.TRUE.equals(saved)) {
                callback.accept(saved, error);
                return;
            }
            notifySavedStatus(documentId, "Pending", "Accepted", callback);
        });
    }

    public void advance(String documentId, String partnerId, String status,
            BiConsumer<Boolean, Throwable> callback) {
        String previousStatus = switch (status) {
            case "Picked Up" -> "Accepted";
            case "In Transit" -> "Picked Up";
            case "Delivered" -> "In Transit";
            default -> null;
        };
        service.advanceDelivery(documentId, partnerId, status, (saved, error) -> {
            if (error != null || !Boolean.TRUE.equals(saved)) {
                callback.accept(saved, error);
                return;
            }
            notifySavedStatus(documentId, previousStatus, status, callback);
        });
    }

    private void notifySavedStatus(String documentId, String previousStatus, String newStatus,
            BiConsumer<Boolean, Throwable> callback) {
        try {
            DeliveryAssignmentModel assignment = service.getAssignmentByDocumentId(documentId);
            notificationController.saveDeliveryStatusNotification(assignment, previousStatus, newStatus);
            callback.accept(Boolean.TRUE, null);
        } catch (RuntimeException notificationError) {
            callback.accept(Boolean.TRUE, new IllegalStateException(
                    "Delivery status was saved, but its Admin notification could not be saved.",
                    notificationError));
        }
    }

    public void notifyFarmer(String documentId, String partnerId,
            BiConsumer<Boolean, Throwable> callback) {
        service.markFarmerNotified(documentId, partnerId, callback);
    }
}
