package com.controller;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import com.dao.NurseryProductDao;
import com.model.NurseryProductModel;
import com.google.cloud.firestore.ListenerRegistration;
import com.service.NurseryProductService;

public class NurseryProductController {

    private final NurseryProductDao dao = new NurseryProductDao();
    private final NurseryProductService service = new NurseryProductService();

    public void addProduct(
            String emoji,
            String name,
            String variety,
            int quantity,
            double price
    ) {
        addProduct(emoji, name, variety, quantity, price, null);
    }

    public void addProduct(
            String emoji,
            String name,
            String variety,
            int quantity,
            double price,
            String imageUrl
    ) {
        NurseryProductModel product = new NurseryProductModel(
                emoji,
                name,
                variety,
                quantity,
                price,
                imageUrl
        );

        dao.saveProduct(product);
    }

    public void addProduct(
            String emoji,
            String name,
            String variety,
            int quantity,
            double price,
            String imageUrl,
            String guideId,
            String guideDistrict,
            String suitableSeason,
            String sowingWindow,
            String temperatureRange,
            String growingConditions,
            String guideSource,
            boolean guideVerified
    ) {
        addProduct(emoji, name, variety, quantity, price, imageUrl, guideId, guideDistrict,
                suitableSeason, sowingWindow, temperatureRange, growingConditions,
                guideSource, guideVerified, null);
    }

    public void addProduct(
            String emoji,
            String name,
            String variety,
            int quantity,
            double price,
            String imageUrl,
            String guideId,
            String guideDistrict,
            String suitableSeason,
            String sowingWindow,
            String temperatureRange,
            String growingConditions,
            String guideSource,
            boolean guideVerified,
            String nurseryUid
    ) {
        NurseryProductModel product = new NurseryProductModel(
                emoji, name, variety, quantity, price, imageUrl, guideId, guideDistrict,
                suitableSeason, sowingWindow, temperatureRange,
                growingConditions, guideSource, guideVerified
        );
        product.setNurseryUid(nurseryUid);
        dao.saveProduct(product);
    }

    public ListenerRegistration listenToNurseryInventory(
            String nurseryUid,
            BiConsumer<List<NurseryProductDao.InventoryItem>, Throwable> listener) {
        return dao.listenToNurseryInventory(nurseryUid, listener);
    }

    public void updateNurseryInventoryProduct(
            String nurseryUid, String documentId, Map<String, Object> changes) {
        dao.updateNurseryInventoryProduct(nurseryUid, documentId, changes);
    }

    public void deleteNurseryInventoryProduct(String nurseryUid, String documentId) {
        dao.deleteNurseryInventoryProduct(nurseryUid, documentId);
    }

    public NurseryProductModel getProduct(String documentId) {
        return dao.getProduct(documentId);
    }

    public void updateProduct(
            String documentId,
            NurseryProductModel product
    ) {
        dao.updateProduct(documentId, product);
    }

    public void deleteProduct(String documentId) {
        dao.deleteProduct(documentId);
    }

    public List<NurseryProductModel> getAllProducts() {
        return dao.getAllProducts();
    }

    public ListenerRegistration listenToProductCount(
            java.util.function.BiConsumer<Integer, Throwable> listener) {
        return service.listenToProductCount(listener);
    }

    public ListenerRegistration listenToProductCounts(
            java.util.function.BiConsumer<NurseryProductDao.ProductCounts, Throwable> listener) {
        return dao.listenToProductCounts(listener);
    }

    public void fetchProducts(
            Consumer<Map<String, NurseryProductModel>> onSuccess,
            Consumer<Throwable> onFailure) {
        service.fetchProducts(onSuccess, onFailure);
    }

    public ListenerRegistration listenToNurseryProducts(
            String nurseryUid,
            java.util.function.BiConsumer<List<NurseryProductModel>, Throwable> listener) {
        return service.listenToNurseryProducts(nurseryUid, listener);
    }

    public void fetchProduct(String productId,
            BiConsumer<NurseryProductModel, Throwable> callback) {
        service.fetchProduct(productId, callback);
    }
}
