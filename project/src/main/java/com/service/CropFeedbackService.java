package com.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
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
import com.model.CropFeedbackModel;

/** Firestore reads and writes for farmer reviews of delivered nursery crops. */
public class CropFeedbackService {
    private static final String ORDERS = "orders";
    private static final String ASSIGNMENTS = "delivery_assignments";
    private static final String PRODUCTS = "nursery_products";
    private static final String USERS = "users";
    private static final String FEEDBACK = "crop_feedback";
    private static final Executor CALLBACK_EXECUTOR = Runnable::run;
    private final Firestore db = FirebaseConfig.getFirestore();

    public void submitFeedback(String orderDocumentId, String farmerId, int rating,
            String writtenFeedback, BiConsumer<Boolean, Throwable> callback) {
        if (orderDocumentId == null || orderDocumentId.isBlank()
                || farmerId == null || farmerId.isBlank()) {
            callback.accept(Boolean.FALSE,
                    new IllegalArgumentException("The order and signed-in farmer IDs are required."));
            return;
        }
        if (rating < 1 || rating > 5) {
            callback.accept(Boolean.FALSE,
                    new IllegalArgumentException("Choose a rating from 1 to 5 stars."));
            return;
        }
        String text = writtenFeedback == null ? "" : writtenFeedback.trim();
        if (text.isBlank() || text.length() > 2000) {
            callback.accept(Boolean.FALSE,
                    new IllegalArgumentException("Feedback must contain 1 to 2000 characters."));
            return;
        }

        DocumentReference orderRef = db.collection(ORDERS).document(orderDocumentId);
        DocumentReference assignmentRef = db.collection(ASSIGNMENTS).document(orderDocumentId);
        DocumentReference feedbackRef = db.collection(FEEDBACK).document(orderDocumentId);
        ApiFuture<Boolean> future = db.runTransaction(transaction -> {
            DocumentSnapshot order = transaction.get(orderRef).get();
            if (!order.exists()) throw new IllegalStateException("This order was not found.");
            if (!farmerId.equals(text(order.get("farmerId")))) {
                throw new IllegalStateException("Only the farmer who owns this order can review it.");
            }

            String cropId = firstText(order, "productId", "cropId");
            if (cropId.isBlank()) {
                throw new IllegalStateException("This order is missing productId/cropId; the purchased crop cannot be verified.");
            }
            DocumentReference productRef = db.collection(PRODUCTS).document(cropId);
            DocumentSnapshot product = transaction.get(productRef).get();
            if (!product.exists()) throw new IllegalStateException("The ordered crop product no longer exists.");

            DocumentSnapshot assignment = transaction.get(assignmentRef).get();
            String deliveredStatus = assignment.exists()
                    ? text(assignment.get("deliveryStatus")) : text(order.get("orderStatus"));
            if (!"Delivered".equalsIgnoreCase(deliveredStatus)) {
                throw new IllegalStateException("Feedback is available only after this order is Delivered.");
            }

            String productNurseryId = firstText(product, "nurseryUid", "nurseryId", "ownerUid", "userId", "uid");
            String orderNurseryId = firstText(order, "nurseryId", "nurseryUid");
            if (!productNurseryId.isBlank() && !orderNurseryId.isBlank()
                    && !productNurseryId.equals(orderNurseryId)) {
                throw new IllegalStateException("The order nursery does not match the nursery that owns this crop.");
            }
            String nurseryId = productNurseryId.isBlank() ? orderNurseryId : productNurseryId;
            if (nurseryId.isBlank()) {
                throw new IllegalStateException("The linked nursery product is missing nurseryUid/nurseryId.");
            }

            DocumentSnapshot feedbackDocument = transaction.get(feedbackRef).get();
            if (feedbackDocument.exists()) {
                throw new IllegalStateException("Feedback has already been submitted for this order.");
            }
            DocumentSnapshot farmerProfile = transaction.get(db.collection(USERS).document(farmerId)).get();
            DocumentSnapshot nurseryProfile = transaction.get(db.collection(USERS).document(nurseryId)).get();

            String orderId = firstText(order, "orderId");
            if (orderId.isBlank()) orderId = orderDocumentId;
            String cropName = firstText(order, "cropName", "productName");
            if (cropName.isBlank()) cropName = firstText(product, "name", "productName");
            if (cropName.isBlank()) {
                throw new IllegalStateException("The linked crop is missing its name.");
            }
            String nurseryName = firstText(order, "nurseryName");
            if (nurseryName.isBlank()) nurseryName = firstText(product, "nurseryName");
            if (nurseryName.isBlank() && nurseryProfile.exists()) {
                nurseryName = firstText(nurseryProfile, "nurseryName", "name");
            }
            String farmerName = firstText(order, "buyerName", "farmerName");
            if (farmerName.isBlank() && farmerProfile.exists()) {
                farmerName = firstText(farmerProfile, "name");
            }
            String imageUrl = firstText(order, "cropImageUrl", "productImageUrl");
            if (imageUrl.isBlank()) imageUrl = firstText(product, "imageUrl", "productImage", "image");

            Map<String, Object> review = new HashMap<>();
            review.put("feedbackId", feedbackRef.getId());
            review.put("orderId", orderId);
            review.put("farmerId", farmerId);
            review.put("farmerName", farmerName.isBlank() ? "Not provided" : farmerName);
            review.put("nurseryId", nurseryId);
            review.put("nurseryName", nurseryName.isBlank() ? "Not provided" : nurseryName);
            review.put("cropId", cropId);
            review.put("cropName", cropName);
            review.put("cropImageUrl", imageUrl);
            review.put("rating", rating);
            review.put("feedback", text);
            review.put("createdAt", FieldValue.serverTimestamp());
            review.put("orderStatus", "Delivered");
            transaction.create(feedbackRef, review);
            return Boolean.TRUE;
        });
        future.addListener(() -> {
            try {
                callback.accept(future.get(), null);
            } catch (Exception error) {
                callback.accept(Boolean.FALSE, unwrap(error));
            }
        }, CALLBACK_EXECUTOR);
    }

    public ListenerRegistration listenToFarmerDeliveryStatuses(String farmerId,
            Consumer<Map<String, String>> onData, Consumer<Throwable> onFailure) {
        if (farmerId == null || farmerId.isBlank()) {
            onFailure.accept(new IllegalStateException("The signed-in farmer ID is unavailable."));
            return () -> { };
        }
        java.util.concurrent.atomic.AtomicBoolean active = new java.util.concurrent.atomic.AtomicBoolean(true);
        ListenerRegistration registration = db.collection(ASSIGNMENTS)
                .whereEqualTo("farmerId", farmerId)
                .addSnapshotListener((snapshot, error) -> {
                    if (!active.get()) return;
                    if (error != null) { onFailure.accept(error); return; }
                    if (snapshot == null) return;
                    Map<String, String> statuses = new LinkedHashMap<>();
                    for (DocumentSnapshot document : snapshot.getDocuments()) {
                        String orderId = firstText(document, "orderId");
                        if (orderId.isBlank()) orderId = document.getId();
                        String status = firstText(document, "deliveryStatus", "assignmentStatus");
                        if (!status.isBlank()) statuses.put(orderId, status);
                    }
                    onData.accept(statuses);
                });
        return () -> { active.set(false); registration.remove(); };
    }

    public ListenerRegistration listenToFarmerFeedback(String farmerId,
            Consumer<List<CropFeedbackModel>> onData, Consumer<Throwable> onFailure) {
        return listenToFeedback("farmerId", farmerId, onData, onFailure);
    }

    public ListenerRegistration listenToNurseryFeedback(String nurseryId,
            Consumer<List<CropFeedbackModel>> onData, Consumer<Throwable> onFailure) {
        return listenToFeedback("nurseryId", nurseryId, onData, onFailure);
    }

    private ListenerRegistration listenToFeedback(String ownerField, String ownerId,
            Consumer<List<CropFeedbackModel>> onData, Consumer<Throwable> onFailure) {
        if (ownerId == null || ownerId.isBlank()) {
            onFailure.accept(new IllegalStateException("The signed-in account ID is unavailable."));
            return () -> { };
        }
        java.util.concurrent.atomic.AtomicBoolean active = new java.util.concurrent.atomic.AtomicBoolean(true);
        ListenerRegistration registration = db.collection(FEEDBACK)
                .whereEqualTo(ownerField, ownerId)
                .addSnapshotListener((snapshot, error) -> {
                    if (!active.get()) return;
                    if (error != null) { onFailure.accept(error); return; }
                    if (snapshot == null) return;
                    List<CropFeedbackModel> reviews = new ArrayList<>();
                    for (DocumentSnapshot document : snapshot.getDocuments()) {
                        CropFeedbackModel review = readFeedback(document);
                        if (ownerId.equals("nurseryId".equals(ownerField)
                                ? review.getNurseryId() : review.getFarmerId())) {
                            reviews.add(review);
                        }
                    }
                    onData.accept(reviews);
                });
        return () -> { active.set(false); registration.remove(); };
    }

    public void resolveNurseryForProduct(String productId,
            BiConsumer<CropFeedbackModel.NurseryIdentity, Throwable> callback) {
        if (productId == null || productId.isBlank()) {
            callback.accept(null, new IllegalArgumentException("The order is missing productId."));
            return;
        }
        ApiFuture<DocumentSnapshot> productFuture = db.collection(PRODUCTS).document(productId).get();
        productFuture.addListener(() -> {
            try {
                DocumentSnapshot product = productFuture.get();
                if (!product.exists()) throw new IllegalStateException("The crop product was not found.");
                String nurseryId = firstText(product, "nurseryUid", "nurseryId", "ownerUid", "userId", "uid");
                if (nurseryId.isBlank()) {
                    throw new IllegalStateException("The crop product is missing nurseryUid/nurseryId.");
                }
                ApiFuture<DocumentSnapshot> profileFuture = db.collection(USERS).document(nurseryId).get();
                profileFuture.addListener(() -> {
                    try {
                        DocumentSnapshot profile = profileFuture.get();
                        String name = profile.exists() ? firstText(profile, "nurseryName", "name") : "";
                        callback.accept(new CropFeedbackModel.NurseryIdentity(nurseryId,
                                name.isBlank() ? "Not provided" : name), null);
                    } catch (Exception error) {
                        callback.accept(null, unwrap(error));
                    }
                }, CALLBACK_EXECUTOR);
            } catch (Exception error) {
                callback.accept(null, unwrap(error));
            }
        }, CALLBACK_EXECUTOR);
    }

    private static CropFeedbackModel readFeedback(DocumentSnapshot document) {
        CropFeedbackModel review = new CropFeedbackModel();
        review.setFeedbackId(firstText(document, "feedbackId"));
        if (review.getFeedbackId().isBlank()) review.setFeedbackId(document.getId());
        review.setOrderId(firstText(document, "orderId"));
        review.setFarmerId(firstText(document, "farmerId"));
        review.setFarmerName(firstText(document, "farmerName"));
        review.setNurseryId(firstText(document, "nurseryId"));
        review.setNurseryName(firstText(document, "nurseryName"));
        review.setCropId(firstText(document, "cropId"));
        review.setCropName(firstText(document, "cropName"));
        review.setCropImageUrl(firstText(document, "cropImageUrl"));
        Object rating = document.get("rating");
        if (rating instanceof Number number) review.setRating(number.intValue());
        review.setFeedback(firstText(document, "feedback"));
        Object createdAt = document.get("createdAt");
        if (createdAt instanceof Timestamp timestamp) review.setCreatedAt(timestamp);
        review.setOrderStatus(firstText(document, "orderStatus"));
        return review;
    }

    private static String firstText(DocumentSnapshot document, String... keys) {
        for (String key : keys) {
            String value = text(document.get(key));
            if (!value.isBlank()) return value;
        }
        return "";
    }

    private static String text(Object value) {
        return value instanceof String ? ((String) value).trim() : "";
    }

    private static Throwable unwrap(Exception error) {
        return error.getCause() == null ? error : error.getCause();
    }
}
