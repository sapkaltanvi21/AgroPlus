package com.dao;

import java.util.ArrayList;
import java.util.List;

import com.config.FirebaseConfig;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.ListenerRegistration;
import com.model.NurseryProductModel;

public class NurseryProductDao {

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
        try {
            ApiFuture<QuerySnapshot> future =
                    db.collection(COLLECTION_NAME).get();
            return mapProducts(future.get());
        } catch (Exception e) {
            throw new IllegalStateException("Could not load nursery products from Firestore.", e);
        }
    }

    /** Loads only products owned by the supplied authenticated nursery UID. */
    public List<NurseryProductModel> getProductsForNursery(String nurseryUid) {
        String ownerUid = requireNurseryUid(nurseryUid);
        try {
            QuerySnapshot snapshot = db.collection(COLLECTION_NAME)
                    .whereEqualTo("nurseryUid", ownerUid)
                    .get()
                    .get();
            return mapProducts(snapshot);
        } catch (Exception e) {
            throw new IllegalStateException("Could not load this nursery's products from Firestore.", e);
        }
    }

    private List<NurseryProductModel> mapProducts(QuerySnapshot snapshot) {
        List<NurseryProductModel> products = new ArrayList<>();
        for (DocumentSnapshot document : snapshot.getDocuments()) {
            NurseryProductModel product = document.toObject(NurseryProductModel.class);
            if (product != null) {
                products.add(product);
            }
        }
        return products;
    }

    /** Listens to the full collection so additions and deletions update the count. */
    public ListenerRegistration listenToProductCount(
            java.util.function.BiConsumer<Integer, Throwable> countListener) {
        return db.collection(COLLECTION_NAME).addSnapshotListener((snapshot, error) -> {
            if (error != null) {
                countListener.accept(null, error);
                return;
            }
            if (snapshot != null) {
                countListener.accept(snapshot.size(), null);
            }
        });
    }

    /** Listens only to the current nursery owner's products. */
    public ListenerRegistration listenToProductCount(String nurseryUid,
            java.util.function.BiConsumer<Integer, Throwable> countListener) {
        String ownerUid = requireNurseryUid(nurseryUid);
        return db.collection(COLLECTION_NAME)
                .whereEqualTo("nurseryUid", ownerUid)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        countListener.accept(null, error);
                    } else if (snapshot != null) {
                        countListener.accept(snapshot.size(), null);
                    }
                });
    }

    private static String requireNurseryUid(String nurseryUid) {
        if (nurseryUid == null || nurseryUid.isBlank()) {
            throw new IllegalArgumentException("A signed-in nursery owner UID is required.");
        }
        return nurseryUid.trim();
    }
}
