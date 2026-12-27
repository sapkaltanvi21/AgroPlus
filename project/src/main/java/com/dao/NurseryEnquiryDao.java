package com.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import com.model.NurseryEnquiryModel;

/** Firestore persistence for requests made by authenticated farmer accounts. */
public class NurseryEnquiryDao {
    private static final String ENQUIRIES = "nursery_enquiries";
    private static final String PRODUCTS = "nursery_products";
    private final Firestore db;

    public NurseryEnquiryDao() {
        this(FirebaseConfig.getFirestore());
    }

    NurseryEnquiryDao(Firestore db) {
        this.db = db;
    }

    /** Resolves the owner and product name from Firestore before creating a request. */
    public String createForProduct(String productId, String buyerUid, String buyerName,
            String buyerEmail, String buyerMobile, int quantity, String message) {
        requireText(productId, "A product is required.");
        requireText(buyerUid, "A signed-in farmer UID is required.");
        requireText(buyerName, "Buyer name is required.");
        if (quantity <= 0) throw new IllegalArgumentException("Requested quantity must be greater than zero.");

        DocumentReference productRef = db.collection(PRODUCTS).document(productId.trim());
        DocumentReference enquiryRef = db.collection(ENQUIRIES).document();
        ApiFuture<String> future = db.runTransaction(transaction -> {
            DocumentSnapshot product = transaction.get(productRef).get();
            if (!product.exists()) throw new IllegalStateException("This product is no longer available.");
            String nurseryUid = text(product.get("nurseryUid"));
            if (nurseryUid.isBlank()) {
                throw new IllegalStateException("This product has no verified nursery owner and cannot receive enquiries.");
            }
            String productName = text(product.get("name"));
            if (productName.isBlank()) throw new IllegalStateException("This product has no name in Firestore.");

            Map<String, Object> values = new HashMap<>();
            values.put("nurseryUid", nurseryUid);
            values.put("buyerUid", buyerUid.trim());
            values.put("buyerName", buyerName.trim());
            values.put("buyerEmail", safeText(buyerEmail));
            values.put("buyerMobile", safeText(buyerMobile));
            values.put("productId", productRef.getId());
            values.put("productName", productName);
            values.put("quantity", quantity);
            values.put("message", safeText(message));
            values.put("status", "Pending");
            values.put("createdAt", FieldValue.serverTimestamp());
            values.put("updatedAt", FieldValue.serverTimestamp());
            transaction.create(enquiryRef, values);
            return enquiryRef.getId();
        });
        try {
            return future.get();
        } catch (Exception error) {
            throw new IllegalStateException("Could not send the enquiry to Firestore.", unwrap(error));
        }
    }

    /** Listens only to requests addressed to this authenticated nursery owner. */
    public ListenerRegistration listenForNursery(String nurseryUid,
            Consumer<List<NurseryEnquiryModel>> onData, Consumer<Throwable> onFailure) {
        String ownerUid = requireNurseryUid(nurseryUid);
        return db.collection(ENQUIRIES).whereEqualTo("nurseryUid", ownerUid)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        onFailure.accept(error);
                        return;
                    }
                    if (snapshot == null) return;
                    List<NurseryEnquiryModel> enquiries = new ArrayList<>();
                    for (DocumentSnapshot document : snapshot.getDocuments()) {
                        NurseryEnquiryModel enquiry = map(document);
                        if (enquiry != null) enquiries.add(enquiry);
                    }
                    onData.accept(enquiries);
                });
    }

    /** Verifies ownership inside the transaction before changing a request's status. */
    public void updateStatus(String nurseryUid, String enquiryId, String status) {
        String ownerUid = requireNurseryUid(nurseryUid);
        requireText(enquiryId, "An enquiry ID is required.");
        if (!"Accepted".equals(status) && !"Rejected".equals(status)) {
            throw new IllegalArgumentException("Unsupported enquiry status.");
        }

        DocumentReference ref = db.collection(ENQUIRIES).document(enquiryId.trim());
        ApiFuture<Void> future = db.runTransaction(transaction -> {
            DocumentSnapshot document = transaction.get(ref).get();
            if (!document.exists()) throw new IllegalStateException("This enquiry no longer exists.");
            if (!ownerUid.equals(text(document.get("nurseryUid")))) {
                throw new SecurityException("This enquiry belongs to another nursery.");
            }
            if (!"Pending".equalsIgnoreCase(text(document.get("status")))) {
                throw new IllegalStateException("Only pending enquiries can be accepted or rejected.");
            }
            transaction.update(ref, Map.of(
                    "status", status,
                    "updatedAt", FieldValue.serverTimestamp()));
            return null;
        });
        try {
            future.get();
        } catch (Exception error) {
            throw new IllegalStateException("Could not update the enquiry in Firestore.", unwrap(error));
        }
    }

    private static NurseryEnquiryModel map(DocumentSnapshot document) {
        NurseryEnquiryModel enquiry = new NurseryEnquiryModel();
        enquiry.setDocumentId(document.getId());
        enquiry.setNurseryUid(text(document.get("nurseryUid")));
        enquiry.setBuyerUid(text(document.get("buyerUid")));
        enquiry.setBuyerName(text(document.get("buyerName")));
        enquiry.setBuyerEmail(text(document.get("buyerEmail")));
        enquiry.setBuyerMobile(text(document.get("buyerMobile")));
        enquiry.setProductId(text(document.get("productId")));
        enquiry.setProductName(text(document.get("productName")));
        Object quantity = document.get("quantity");
        if (quantity instanceof Number) enquiry.setQuantity(((Number) quantity).intValue());
        enquiry.setMessage(text(document.get("message")));
        enquiry.setStatus(defaultText(document.get("status"), "Unknown"));
        Object createdAt = document.get("createdAt");
        if (createdAt instanceof Timestamp) enquiry.setCreatedAt((Timestamp) createdAt);
        Object updatedAt = document.get("updatedAt");
        if (updatedAt instanceof Timestamp) enquiry.setUpdatedAt((Timestamp) updatedAt);
        return enquiry;
    }

    private static String requireNurseryUid(String nurseryUid) {
        requireText(nurseryUid, "A signed-in nursery owner UID is required.");
        return nurseryUid.trim();
    }

    private static void requireText(String value, String message) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(message);
    }

    private static String safeText(String value) {
        return value == null ? "" : value.trim();
    }

    private static String text(Object value) {
        return value instanceof String ? ((String) value).trim() : "";
    }

    private static String defaultText(Object value, String fallback) {
        String result = text(value);
        return result.isBlank() ? fallback : result;
    }

    private static Throwable unwrap(Exception error) {
        return error.getCause() == null ? error : error.getCause();
    }
}
