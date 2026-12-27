package com.controller;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import com.google.cloud.firestore.ListenerRegistration;
import com.model.CropFeedbackModel;
import com.service.CropFeedbackService;

/** Coordinates farmer crop reviews and nursery feedback snapshots. */
public class CropFeedbackController {
    private final CropFeedbackService service = new CropFeedbackService();

    public void submitFeedback(String orderDocumentId, String farmerId, int rating,
            String feedback, BiConsumer<Boolean, Throwable> callback) {
        service.submitFeedback(orderDocumentId, farmerId, rating, feedback, callback);
    }

    public ListenerRegistration listenToFarmerDeliveryStatuses(String farmerId,
            Consumer<Map<String, String>> onData, Consumer<Throwable> onFailure) {
        return service.listenToFarmerDeliveryStatuses(farmerId, onData, onFailure);
    }

    public ListenerRegistration listenToFarmerFeedback(String farmerId,
            Consumer<List<CropFeedbackModel>> onData, Consumer<Throwable> onFailure) {
        return service.listenToFarmerFeedback(farmerId, onData, onFailure);
    }

    public ListenerRegistration listenToNurseryFeedback(String nurseryId,
            Consumer<List<CropFeedbackModel>> onData, Consumer<Throwable> onFailure) {
        return service.listenToNurseryFeedback(nurseryId, onData, onFailure);
    }

    public void resolveNurseryForProduct(String productId,
            BiConsumer<CropFeedbackModel.NurseryIdentity, Throwable> callback) {
        service.resolveNurseryForProduct(productId, callback);
    }
}
