package com.service;

import java.util.function.BiConsumer;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

import com.config.FirebaseConfig;
import com.dao.NurseryProductDao;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.ListenerRegistration;
import com.google.cloud.firestore.QuerySnapshot;
import com.model.NurseryProductModel;

/** Service operations for nursery products. */
public class NurseryProductService {

    private final NurseryProductDao dao = new NurseryProductDao();
    private final Firestore db = FirebaseConfig.getFirestore();
    private static final Executor CALLBACK_EXECUTOR = Runnable::run;

    public void fetchProducts(Consumer<Map<String, NurseryProductModel>> onSuccess,
            Consumer<Throwable> onFailure) {
        ApiFuture<QuerySnapshot> future = db.collection("nursery_products").get();
        future.addListener(() -> {
            try {
                Map<String, NurseryProductModel> products = new LinkedHashMap<>();
                for (DocumentSnapshot document : future.get().getDocuments()) {
                    NurseryProductModel product = document.toObject(NurseryProductModel.class);
                    if (product != null) products.put(document.getId(), product);
                }
                onSuccess.accept(products);
            } catch (Exception error) {
                onFailure.accept(error);
            }
        }, CALLBACK_EXECUTOR);
    }

    public void fetchProduct(String productId, BiConsumer<NurseryProductModel, Throwable> callback) {
        ApiFuture<DocumentSnapshot> future = db.collection("nursery_products").document(productId).get();
        future.addListener(() -> {
            try {
                DocumentSnapshot document = future.get();
                callback.accept(document.exists() ? document.toObject(NurseryProductModel.class) : null, null);
            } catch (Exception error) {
                callback.accept(null, error);
            }
        }, CALLBACK_EXECUTOR);
    }

    public ListenerRegistration listenToProductCount(BiConsumer<Integer, Throwable> listener) {
        return dao.listenToProductCount(listener);
    }
}
