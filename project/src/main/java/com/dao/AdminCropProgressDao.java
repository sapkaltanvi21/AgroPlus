package com.dao;

import java.util.ArrayList;
import java.util.List;

import com.config.FirebaseConfig;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.model.AdminCropRecordModel;

/** Reads farmer crops and optional farm area using each users document ID. */
public final class AdminCropProgressDao {
    private static final int MAX_FARMERS = 25;
    private static final int MAX_CROPS_PER_FARMER = 50;
    private final Firestore db = FirebaseConfig.getFirestore();

    public List<AdminCropRecordModel> getCropRecords() {
        try {
            List<AdminCropRecordModel> records = new ArrayList<>();
            List<QueryDocumentSnapshot> users = db.collection("users").limit(101).get().get().getDocuments();
            int farmerProfilesRead = 0;
            for (DocumentSnapshot user : users) {
                String role = text(user.get("role"));
                if (!"farmer".equalsIgnoreCase(role) || farmerProfilesRead >= MAX_FARMERS) continue;
                farmerProfilesRead++;
                String uid = user.getId();
                String farmerName = fallback(text(user.get("name")), "Not provided");
                String landArea = readLandArea(uid);
                List<QueryDocumentSnapshot> crops = db.collection("users").document(uid)
                        .collection("crops").limit(MAX_CROPS_PER_FARMER).get().get().getDocuments();
                for (DocumentSnapshot crop : crops) {
                    Object progressValue = crop.get("progress");
                    double progress = progressValue instanceof Number
                            ? ((Number) progressValue).doubleValue() : 0;
                    if (!Double.isFinite(progress)) progress = 0;
                    if (progress > 0 && progress <= 1) progress *= 100;
                    progress = Math.max(0, Math.min(100, progress));
                    records.add(new AdminCropRecordModel(
                            uid, farmerName, crop.getId(),
                            fallback(text(crop.get("cropName")), "Not provided"),
                            fallback(text(crop.get("stage")), "Not provided"),
                            landArea, progress,
                            fallback(text(crop.get("health")), "Not provided"),
                            readDate(crop.get("updatedAt"))));
                }
            }
            return records;
        } catch (Exception error) {
            throw new IllegalStateException("Could not load farmer crop progress from Firestore.", error);
        }
    }

    private String readLandArea(String uid) {
        try {
            DocumentSnapshot profile = db.collection("users").document(uid)
                    .collection("farms").document("profile").get().get();
            Object area = profile.get("areaAcres");
            if (area instanceof Number) return area + " acres";
            return fallback(text(area), "Not provided");
        } catch (Exception ignored) {
            return "Not provided";
        }
    }

    private static String readDate(Object value) {
        if (value instanceof Timestamp) return ((Timestamp) value).toDate().toInstant().toString();
        return fallback(text(value), "Not provided");
    }

    private static String text(Object value) { return value instanceof String ? ((String) value).trim() : ""; }
    private static String fallback(String value, String fallback) { return value.isBlank() ? fallback : value; }
}
