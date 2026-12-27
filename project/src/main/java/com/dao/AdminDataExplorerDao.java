package com.dao;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.config.FirebaseConfig;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.model.AdminDataRecord;

/** Bounded, read-only view of the Firestore collections used by the application. */
public final class AdminDataExplorerDao {
    private static final int ROOT_LIMIT = 100;
    private static final int NESTED_USER_LIMIT = 25;
    private static final int NESTED_COLLECTION_LIMIT = 20;
    private static final Set<String> ROOT_COLLECTIONS = Set.of(
            "nursery_products", "nursery_enquiries", "orders", "confirmed_orders",
            "rejected_orders", "delivery_assignments", "crop_guides", "landListings");
    private static final List<String> USER_SUBCOLLECTIONS = List.of(
            "farms", "crops", "equipment", "activities", "farmPlans", "observations");
    private final Firestore db = FirebaseConfig.getFirestore();

    public List<AdminDataRecord> loadRecords() {
        try {
            List<AdminDataRecord> rows = new ArrayList<>();
            List<QueryDocumentSnapshot> users = db.collection("users").limit(ROOT_LIMIT).get().get().getDocuments();
            for (DocumentSnapshot user : users) {
                rows.add(map("users", user));
            }
            for (String collection : ROOT_COLLECTIONS) {
                for (QueryDocumentSnapshot document : db.collection(collection)
                        .limit(ROOT_LIMIT).get().get().getDocuments()) {
                    rows.add(map(collection, document));
                }
            }

            int inspectedFarmerUsers = 0;
            for (DocumentSnapshot user : users) {
                if (!"farmer".equalsIgnoreCase(text(user.get("role")))) continue;
                if (inspectedFarmerUsers++ >= NESTED_USER_LIMIT) break;
                String uid = user.getId();
                for (String subcollection : USER_SUBCOLLECTIONS) {
                    for (QueryDocumentSnapshot nested : db.collection("users").document(uid)
                            .collection(subcollection).limit(NESTED_COLLECTION_LIMIT)
                            .get().get().getDocuments()) {
                        rows.add(map("users/" + uid + "/" + subcollection, nested, uid));
                    }
                }
            }
            return rows;
        } catch (Exception error) {
            throw new IllegalStateException("Could not load administrator Firestore records.", error);
        }
    }

    private static AdminDataRecord map(String collection, DocumentSnapshot document) {
        return map(collection, document, "");
    }

    private static AdminDataRecord map(String collection, DocumentSnapshot document, String farmerUid) {
        Map<String, Object> data = document.getData() == null ? Map.of() : document.getData();
        String name = first(data, "name", "nurseryName", "cropName", "productName", "buyerName", "title");
        String status;
        if ("orders".equals(collection)) status = text(data.get("orderStatus"));
        else if ("delivery_assignments".equals(collection)) status = text(data.get("deliveryStatus"));
        else status = first(data, "accountStatus", "status", "orderStatus", "deliveryStatus", "assignmentStatus");
        return new AdminDataRecord(
                collection,
                document.getId(),
                farmerUid.isBlank() ? first(data, "farmerUid", "farmerId") : farmerUid,
                text(data.get("buyerUid")),
                text(data.get("deliveryPartnerId")),
                text(data.get("nurseryUid")),
                text(data.get("nurseryId")),
                fallback(name),
                fallback(status),
                safeDetails(data));
    }

    private static String safeDetails(Map<String, Object> data) {
        return data.entrySet().stream()
                .filter(entry -> !isSensitive(entry.getKey()))
                .filter(entry -> !entry.getKey().equals("uid"))
                .limit(12)
                .map(entry -> entry.getKey() + "=" + String.valueOf(entry.getValue()))
                .collect(Collectors.joining(" | "));
    }

    private static boolean isSensitive(String key) {
        String normalized = key.toLowerCase(java.util.Locale.ROOT);
        return normalized.contains("password") || normalized.contains("token")
                || normalized.contains("secret") || normalized.contains("credential");
    }

    private static String first(Map<String, Object> data, String... names) {
        for (String name : names) {
            String value = text(data.get(name));
            if (!value.isBlank()) return value;
        }
        return "";
    }

    private static String text(Object value) { return value == null ? "" : String.valueOf(value).trim(); }
    private static String fallback(String value) { return value.isBlank() ? "Not provided" : value; }
}
