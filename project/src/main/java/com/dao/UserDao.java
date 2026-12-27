package com.dao;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import com.config.FirebaseConfig;
import com.google.api.core.ApiFuture;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.FieldValue;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.DocumentReference;
import com.model.UserModel;

/** Reads user profiles from the existing Firestore users collection. */
public class UserDao {
    private static final String COLLECTION = "users";
    private final Firestore db;

    public UserDao() {
        this(FirebaseConfig.getFirestore());
    }

    UserDao(Firestore db) {
        this.db = db;
    }

    public List<UserModel> getAllUsers() {
        try {
            ApiFuture<QuerySnapshot> future = db.collection(COLLECTION).get();
            List<UserModel> users = new ArrayList<>();
            for (DocumentSnapshot document : future.get().getDocuments()) {
                users.add(mapUser(document));
            }
            return users;
        } catch (Exception error) {
            throw new IllegalStateException("Could not load users from Firestore.", error);
        }
    }

    /** Persist a verified account status and return the saved status event timestamp. */
    public Timestamp updateAccountStatus(String uid, String accountStatus, String adminIdentifier) {
        String userId = required(uid, "uid");
        String status = normalizeAccountStatus(accountStatus);
        DocumentReference userRef = db.collection(COLLECTION).document(userId);

        try {
            db.runTransaction(transaction -> {
                DocumentSnapshot user = transaction.get(userRef).get();
                if (!user.exists()) {
                    throw new IllegalArgumentException("The selected user account no longer exists.");
                }
                if (!isVerifiableRole(text(user.get("role")))) {
                    throw new IllegalArgumentException("Only Farmer, Nursery, and Delivery Partner accounts can be verified.");
                }

                String currentStatus = text(user.get("accountStatus"));
                Object currentUpdatedAt = user.get("statusUpdatedAt");
                if (status.equalsIgnoreCase(currentStatus) && currentUpdatedAt instanceof Timestamp) {
                    return null;
                }

                Map<String, Object> updates = new java.util.HashMap<>();
                updates.put("accountStatus", status);
                updates.put("statusUpdatedAt", FieldValue.serverTimestamp());
                if (adminIdentifier != null && !adminIdentifier.isBlank()) {
                    updates.put("statusUpdatedBy", adminIdentifier.trim());
                }
                transaction.update(userRef, updates);
                return null;
            }).get();

            DocumentSnapshot saved = userRef.get().get();
            Object updatedAt = saved.get("statusUpdatedAt");
            if (!(updatedAt instanceof Timestamp)) {
                throw new IllegalStateException("Firestore did not return the saved status timestamp.");
            }
            return (Timestamp) updatedAt;
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while updating the account status.", error);
        } catch (java.util.concurrent.ExecutionException error) {
            Throwable cause = error.getCause() == null ? error : error.getCause();
            if (cause instanceof RuntimeException) throw (RuntimeException) cause;
            throw new IllegalStateException("Could not update the account status in Firestore.", cause);
        }
    }

    private static boolean isVerifiableRole(String role) {
        return "farmer".equalsIgnoreCase(role)
                || "nursery".equalsIgnoreCase(role)
                || "delivery".equalsIgnoreCase(role)
                || "delivery partner".equalsIgnoreCase(role)
                || "delivery_partner".equalsIgnoreCase(role);
    }

    private static String normalizeAccountStatus(String status) {
        if ("Pending".equalsIgnoreCase(status)) return "Pending";
        if ("Approved".equalsIgnoreCase(status)) return "Approved";
        if ("Rejected".equalsIgnoreCase(status)) return "Rejected";
        throw new IllegalArgumentException("Account status must be Pending, Approved, or Rejected.");
    }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required.");
        return value.trim();
    }

    /** Loads registered farmer profiles and the optional farm details used by the admin table. */
    public List<UserModel> getFarmers() {
        try {
            List<UserModel> farmers = new ArrayList<>();
            QuerySnapshot snapshot = db.collection(COLLECTION).get().get();
            for (DocumentSnapshot document : snapshot.getDocuments()) {
                if (!"farmer".equalsIgnoreCase(text(document.get("role")))) {
                    continue;
                }

                UserModel farmer = mapUser(document);
                // Firestore document ID is the Firebase Auth UID and is canonical here.
                farmer.setUid(document.getId());
                readOptionalFarmerDetails(document, farmer);
                farmers.add(farmer);
            }
            return farmers;
        } catch (Exception error) {
            throw new IllegalStateException("Could not load farmer profiles from Firestore.", error);
        }
    }

    /** Loads registered nursery accounts from the shared users collection. */
    public List<UserModel> getNurseries() {
        try {
            List<UserModel> nurseries = new ArrayList<>();
            QuerySnapshot snapshot = db.collection(COLLECTION).get().get();
            for (DocumentSnapshot document : snapshot.getDocuments()) {
                if (!"nursery".equalsIgnoreCase(text(document.get("role")))) {
                    continue;
                }
                UserModel nursery = mapUser(document);
                // Auth registration writes users/{localId}; use that UID as the account ID.
                nursery.setUid(document.getId());
                nurseries.add(nursery);
            }
            return nurseries;
        } catch (Exception error) {
            throw new IllegalStateException("Could not load nursery profiles from Firestore.", error);
        }
    }

    private void readOptionalFarmerDetails(DocumentSnapshot userDocument, UserModel farmer) {
        farmer.setLocation(text(userDocument.get("location")));
        farmer.setTotalLand(firstLand(userDocument, "totalLand", "landAreaAcres", "areaAcres"));
        farmer.setMainCrop(text(userDocument.get("mainCrop")));
        farmer.setAccountStatus(firstText(userDocument, "accountStatus", "status"));

        try {
            DocumentSnapshot farmProfile = db.collection(COLLECTION)
                    .document(userDocument.getId())
                    .collection("farms")
                    .document("profile")
                    .get()
                    .get();
            if (farmProfile.exists()) {
                if (farmer.getLocation().isBlank()) {
                    farmer.setLocation(text(farmProfile.get("location")));
                }
                if (farmer.getTotalLand().isBlank()) {
                    farmer.setTotalLand(displayLand(farmProfile.get("areaAcres")));
                }
            }
        } catch (Exception ignored) {
            // Farmer profiles can exist before farm details have been saved.
        }

        if (farmer.getMainCrop().isBlank()) {
            try {
                QuerySnapshot crops = db.collection(COLLECTION)
                        .document(userDocument.getId())
                        .collection("crops")
                        .get()
                        .get();
                Set<String> cropNames = new LinkedHashSet<>();
                for (DocumentSnapshot crop : crops.getDocuments()) {
                    String name = text(crop.get("cropName"));
                    if (!name.isBlank()) cropNames.add(name);
                }
                farmer.setMainCrop(String.join(", ", cropNames));
            } catch (Exception ignored) {
                // A missing or unreadable optional crop subcollection does not hide the user profile.
            }
        }
    }

    private static UserModel mapUser(DocumentSnapshot document) {
        UserModel user = new UserModel(
                document.getId(),
                text(document.get("name")),
                text(document.get("email")),
                text(document.get("mobile")),
                text(document.get("role")),
                text(document.get("nurseryName")));
        user.setLocation(text(document.get("location")));
        user.setTotalLand(firstLand(document, "totalLand", "landAreaAcres", "areaAcres"));
        user.setMainCrop(text(document.get("mainCrop")));
        user.setAccountStatus(firstText(document, "accountStatus", "status"));
        user.setRegistrationDate(firstDate(document, "createdAt", "registrationDate"));
        return user;
    }

    private static String firstText(DocumentSnapshot document, String... fields) {
        for (String field : fields) {
            String value = text(document.get(field));
            if (!value.isBlank()) return value;
        }
        return "";
    }

    private static String firstLand(DocumentSnapshot document, String... fields) {
        for (String field : fields) {
            String value = displayLand(document.get(field));
            if (!value.isBlank()) return value;
        }
        return "";
    }

    private static String displayLand(Object value) {
        if (value instanceof Number) return value + " acres";
        String land = text(value);
        if (land.matches("\\d+(\\.\\d+)?")) return land + " acres";
        return land;
    }

    private static String firstDate(DocumentSnapshot document, String... fields) {
        for (String field : fields) {
            Object value = document.get(field);
            if (value instanceof String && !((String) value).isBlank()) {
                return ((String) value).trim();
            }
            if (value instanceof Timestamp) {
                return ((Timestamp) value).toDate().toInstant().toString();
            }
            if (value instanceof java.util.Date) {
                return ((java.util.Date) value).toInstant().toString();
            }
        }
        return "";
    }

    /** Returns role counts; blank or missing roles are grouped as Unknown. */
    public Map<String, Long> getUserCountsByRole() {
        Map<String, Long> counts = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (UserModel user : getAllUsers()) {
            String role = user.getRole() == null ? "" : user.getRole().trim();
            if (role.isEmpty()) {
                role = "Unknown";
            }
            counts.merge(role, 1L, Long::sum);
        }
        return counts;
    }

    private static String text(Object value) {
        return value instanceof String ? ((String) value).trim() : "";
    }
}
