package com.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.ListenerRegistration;
import com.google.firebase.cloud.FirestoreClient;

/** Reads and updates the existing users/{nurseryUid} registration document. */
public final class NurseryProfileController {
    private final Firestore firestore;
    private final DocumentReference profileReference;
    private final ExecutorService writes = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "nursery-profile-writes");
        thread.setDaemon(true);
        return thread;
    });

    public NurseryProfileController(String nurseryUid) {
        if (nurseryUid == null || nurseryUid.isBlank()) {
            throw new IllegalArgumentException("A logged-in nursery UID is required.");
        }
        firestore = FirestoreClient.getFirestore();
        profileReference = firestore.collection("users").document(nurseryUid);
    }

    public ListenerRegistration listen(BiConsumer<DocumentSnapshot, Throwable> listener) {
        return profileReference.addSnapshotListener((snapshot, error) ->
                listener.accept(snapshot, error));
    }

    public void update(Map<String, Object> changes, Consumer<Throwable> completion) {
        writes.execute(() -> {
            Throwable failure = null;
            try {
                profileReference.update(changes).get();
                if (changes.keySet().stream().anyMatch(NurseryProfileController::isLocationField)) {
                    syncPickupLocations();
                }
            } catch (Exception error) {
                failure = error;
            }
            completion.accept(failure);
        });
    }

    private static boolean isLocationField(String key) {
        return key != null && List.of("address", "city", "district", "state", "pincode",
                "pinCode", "latitude", "longitude").contains(key);
    }

    private void syncPickupLocations() throws Exception {
        var profile = profileReference.get().get();
        if (!profile.exists()) return;
        String address = firstText(profile.get("address"), profile.get("fullAddress"), profile.get("location"));
        if (address.isBlank()) {
            List<String> parts = new ArrayList<>();
            addPart(parts, profile.get("city"));
            addPart(parts, profile.get("district"));
            addPart(parts, profile.get("state"));
            addPart(parts, profile.get("pincode"));
            addPart(parts, profile.get("pinCode"));
            address = String.join(", ", parts);
        }
        if (address.isBlank()) return;

        Map<String, DocumentReference> targets = new LinkedHashMap<>();
        for (String collection : List.of("orders", "confirmed_orders", "delivery_assignments")) {
            for (var document : firestore.collection(collection)
                    .whereEqualTo("nurseryId", profileReference.getId()).get().get().getDocuments()) {
                targets.put(collection + "/" + document.getId(), document.getReference());
            }
        }
        for (var document : firestore.collection("delivery_assignments")
                .whereEqualTo("assignedByNurseryId", profileReference.getId()).get().get().getDocuments()) {
            targets.put("delivery_assignments/" + document.getId(), document.getReference());
        }

        String linkedPartnerId = firstText(profile.get("assignedDeliveryPartnerId"));
        String nurseryName = firstText(profile.get("nurseryName"), profile.get("name"), profile.get("fullName"));
        if (!linkedPartnerId.isBlank()) {
            for (var document : firestore.collection("delivery_assignments")
                    .whereEqualTo("deliveryPartnerId", linkedPartnerId).get().get().getDocuments()) {
                String assignmentNurseryId = firstText(document.get("nurseryId"),
                        document.get("nurseryUid"), document.get("assignedByNurseryId"));
                String assignmentNurseryName = firstText(document.get("nurseryName"));
                boolean sameNursery = assignmentNurseryId.isBlank()
                        || profileReference.getId().equals(assignmentNurseryId);
                boolean sameName = nurseryName.isBlank() || assignmentNurseryName.isBlank()
                        || nurseryName.equalsIgnoreCase(assignmentNurseryName);
                if (sameNursery && sameName) {
                    targets.put("delivery_assignments/" + document.getId(), document.getReference());
                }
            }
        }

        Map<String, Object> pickupFields = new LinkedHashMap<>();
        pickupFields.put("pickupLocation", address);
        pickupFields.put("pickupAddress", address);
        pickupFields.put("nurseryAddress", address);
        pickupFields.put("nurseryId", profileReference.getId());
        pickupFields.put("assignedByNurseryId", profileReference.getId());
        if (!nurseryName.isBlank()) pickupFields.put("nurseryName", nurseryName);
        for (Entry<String, DocumentReference> target : targets.entrySet()) {
            target.getValue().update(pickupFields).get();
        }
    }

    private static String firstText(Object... values) {
        for (Object value : values) {
            if (value != null && !value.toString().isBlank()) return value.toString().trim();
        }
        return "";
    }

    private static void addPart(List<String> parts, Object value) {
        if (value != null && !value.toString().isBlank()) parts.add(value.toString().trim());
    }

    public void close() {
        writes.shutdownNow();
    }
}
