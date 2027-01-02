package com.dao;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import com.config.FirebaseConfig;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.ListenerRegistration;
import com.model.NurseryProductModel;

public class NurseryProductDao {

    public record ProductCounts(int available, int total) { }

    private final Firestore db = FirebaseConfig.getFirestore();
    private static final String COLLECTION_NAME = "nursery_products";

    public void saveProduct(NurseryProductModel product) {
        try {
            db.collection(COLLECTION_NAME)
                    .add(product)
                    .get();

            System.out.println("Nursery product saved");
        } catch (Exception e) {
            throw new IllegalStateException("Could not save nursery product to Firestore.", e);
        }
    }

    public ListenerRegistration listenToNurseryInventory(
            String nurseryUid,
            BiConsumer<List<InventoryItem>, Throwable> listener) {
        if (nurseryUid == null || nurseryUid.isBlank()) {
            listener.accept(List.of(), new IllegalStateException(
                    "The logged-in nursery ID is unavailable."));
            return () -> { };
        }

        List<String> ownerFields = List.of("nurseryUid", "nurseryId", "ownerUid", "userId", "uid");
        List<ListenerRegistration> registrations = new ArrayList<>();
        Map<String, Map<String, InventoryItem>> matchesByField = new LinkedHashMap<>();
        Object lock = new Object();
        java.util.concurrent.atomic.AtomicBoolean closed = new java.util.concurrent.atomic.AtomicBoolean();

        for (String ownerField : ownerFields) matchesByField.put(ownerField, new LinkedHashMap<>());
        for (String ownerField : ownerFields) {
            ListenerRegistration registration = db.collection(COLLECTION_NAME)
                    .whereEqualTo(ownerField, nurseryUid)
                    .addSnapshotListener((snapshot, error) -> {
                        if (closed.get()) return;
                        if (error != null) {
                            listener.accept(List.of(), error);
                            return;
                        }
                        if (snapshot == null) {
                            listener.accept(List.of(), new IllegalStateException(
                                    "Firestore returned no inventory snapshot."));
                            return;
                        }

                        synchronized (lock) {
                            Map<String, InventoryItem> fieldMatches = matchesByField.get(ownerField);
                            fieldMatches.clear();
                            for (DocumentSnapshot document : snapshot.getDocuments()) {
                                Map<String, Object> data = document.getData();
                                if (data != null) {
                                    fieldMatches.put(document.getId(), toInventoryItem(document.getId(), data));
                                }
                            }
                            Map<String, InventoryItem> combined = new LinkedHashMap<>();
                            for (Map<String, InventoryItem> fieldProducts : matchesByField.values()) {
                                combined.putAll(fieldProducts);
                            }
                            listener.accept(new ArrayList<>(combined.values()), null);
                        }
                    });
            registrations.add(registration);
        }

        return () -> {
            closed.set(true);
            registrations.forEach(ListenerRegistration::remove);
        };
    }

    public void updateNurseryInventoryProduct(
            String nurseryUid, String documentId, Map<String, Object> changes) {
        verifyOwnership(nurseryUid, documentId);
        try {
            db.collection(COLLECTION_NAME).document(documentId).update(changes).get();
        } catch (Exception e) {
            throw new IllegalStateException("Could not update inventory product.", e);
        }
    }

    public void deleteNurseryInventoryProduct(String nurseryUid, String documentId) {
        verifyOwnership(nurseryUid, documentId);
        try {
            db.collection(COLLECTION_NAME).document(documentId).delete().get();
        } catch (Exception e) {
            throw new IllegalStateException("Could not delete inventory product.", e);
        }
    }

    private void verifyOwnership(String nurseryUid, String documentId) {
        if (nurseryUid == null || nurseryUid.isBlank()) {
            throw new IllegalStateException("The logged-in nursery ID is unavailable.");
        }
        try {
            DocumentSnapshot document = db.collection(COLLECTION_NAME)
                    .document(documentId).get().get();
            if (!document.exists() || document.getData() == null
                    || !belongsToNursery(document.getData(), nurseryUid)) {
                throw new IllegalStateException("This product does not belong to the logged-in nursery.");
            }
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Could not verify inventory product ownership.", e);
        }
    }

    private static boolean belongsToNursery(Map<String, Object> data, String nurseryUid) {
        for (String key : List.of("nurseryUid", "nurseryId", "ownerUid", "userId", "uid")) {
            Object value = data.get(key);
            if (value != null && nurseryUid.equals(String.valueOf(value))) return true;
        }
        return false;
    }

    private static InventoryItem toInventoryItem(String documentId, Map<String, Object> data) {
        return new InventoryItem(
                documentId,
                stringValue(data, "name", "productName"),
                stringValue(data, "category", "productCategory"),
                integerValue(data, "quantity", "availableStock", "availableQuantity", "stockQuantity", "stock"),
                stringValue(data, "unit"),
                doubleValue(data, "price", "marketPrice"),
                stringValue(data, "imageUrl", "productImage", "image"),
                stringValue(data, "description", "productDescription", "growingConditions", "variety"));
    }

    private static String stringValue(Map<String, Object> data, String... keys) {
        for (String key : keys) {
            Object value = data.get(key);
            if (value != null) return String.valueOf(value);
        }
        return null;
    }

    private static Integer integerValue(Map<String, Object> data, String... keys) {
        for (String key : keys) {
            Object value = data.get(key);
            if (value instanceof Number number) return number.intValue();
            if (value != null) {
                try { return Integer.valueOf(String.valueOf(value)); }
                catch (NumberFormatException ignored) { return null; }
            }
        }
        return null;
    }

    private static Double doubleValue(Map<String, Object> data, String... keys) {
        for (String key : keys) {
            Object value = data.get(key);
            if (value instanceof Number number) return number.doubleValue();
            if (value != null) {
                try { return Double.valueOf(String.valueOf(value)); }
                catch (NumberFormatException ignored) { return null; }
            }
        }
        return null;
    }

    public static final class InventoryItem {
        private final String documentId;
        private final String name;
        private final String category;
        private final Integer quantity;
        private final String unit;
        private final Double price;
        private final String imageUrl;
        private final String description;

        private InventoryItem(String documentId, String name, String category,
                Integer quantity, String unit, Double price, String imageUrl, String description) {
            this.documentId = documentId;
            this.name = name;
            this.category = category;
            this.quantity = quantity;
            this.unit = unit;
            this.price = price;
            this.imageUrl = imageUrl;
            this.description = description;
        }

        public String getDocumentId() { return documentId; }
        public String getName() { return name; }
        public String getCategory() { return category; }
        public Integer getQuantity() { return quantity; }
        public String getUnit() { return unit; }
        public Double getPrice() { return price; }
        public String getImageUrl() { return imageUrl; }
        public String getDescription() { return description; }

    }

    public NurseryProductModel getProduct(String documentId) {
        try {
            ApiFuture<DocumentSnapshot> future = db.collection(COLLECTION_NAME)
                    .document(documentId)
                    .get();

            DocumentSnapshot document = future.get();

            if (document.exists()) {
                return document.toObject(NurseryProductModel.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public void updateProduct(
            String documentId,
            NurseryProductModel product
    ) {
        try {
            db.collection(COLLECTION_NAME)
                    .document(documentId)
                    .set(product)
                    .get();

            System.out.println("Nursery product updated");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteProduct(String documentId) {
        try {
            db.collection(COLLECTION_NAME)
                    .document(documentId)
                    .delete()
                    .get();

            System.out.println("Nursery product deleted");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<NurseryProductModel> getAllProducts() {
        List<NurseryProductModel> products = new ArrayList<>();

        try {
            ApiFuture<QuerySnapshot> future =
                    db.collection(COLLECTION_NAME).get();

            QuerySnapshot snapshot = future.get();

            for (DocumentSnapshot document : snapshot.getDocuments()) {
                NurseryProductModel product =
                        document.toObject(NurseryProductModel.class);

                if (product != null) {
                    products.add(product);
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Could not load nursery products from Firestore.", e);
        }

        return products;
    }

    /** Listens to the full collection so additions and deletions update the count. */
    public ListenerRegistration listenToProductCount(
            java.util.function.BiConsumer<Integer, Throwable> countListener) {
        return listenToProductCounts((counts, error) -> {
            countListener.accept(counts == null ? null : counts.total(), error);
        });
    }

    public ListenerRegistration listenToProductCounts(
            BiConsumer<ProductCounts, Throwable> countListener) {
        return db.collection(COLLECTION_NAME).addSnapshotListener((snapshot, error) -> {
            if (error != null) {
                countListener.accept(null, error);
            } else if (snapshot != null) {
                int available = 0;
                for (DocumentSnapshot document : snapshot.getDocuments()) {
                    Map<String, Object> data = document.getData();
                    if (data != null && isAvailable(data)) available++;
                }
                countListener.accept(new ProductCounts(available, snapshot.size()), null);
            }
        });
    }

    private static boolean isAvailable(Map<String, Object> data) {
        for (String key : List.of("quantity", "availableStock", "availableQuantity", "stockQuantity", "stock")) {
            Object value = data.get(key);
            if (value instanceof Number number) return number.intValue() > 0;
            if (value != null) {
                try { return Integer.parseInt(String.valueOf(value)) > 0; }
                catch (NumberFormatException ignored) { return false; }
            }
        }
        // Older products without a stock field are still listed as products.
        return true;
    }

    // public record ProductCounts(int available, int total) { 
    //     return db.collection(COLLECTION_NAME).addSnapshotListener((snapshot, error) -> {
    //         if (error != null) {
    //             countListener.accept(null, error);
    //             return;
    //         }
    //         if (snapshot != null) {
    //             countListener.accept(snapshot.size(), null);
    //         }
    //     });
    // }
}

