package com.controller;

import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import com.google.cloud.firestore.ListenerRegistration;
import com.model.OrderModel;
import com.model.OrderStatsModel;
import com.model.NurseryProductModel;
import com.service.OrderService;
import com.service.NurseryProductService;

/** Coordinates checkout order confirmation and retrieval. */
public class OrderController {
    private final OrderService service = new OrderService();
    private final NurseryProductService productService = new NurseryProductService();

    public void loadSelectedProduct(String productId,
            BiConsumer<NurseryProductModel, Throwable> callback) {
        productService.fetchProduct(productId, callback);
    }

    public void confirmOrder(OrderModel order, BiConsumer<OrderModel, Throwable> callback) {
        if (order.getOrderId() == null || order.getOrderId().isBlank()) {
            order.setOrderId("KN-" + UUID.randomUUID());
        }
        service.confirmOrder(order, callback);
    }

    public void getOrders(String farmerId, BiConsumer<List<OrderModel>, Throwable> callback) {
        service.getOrders(farmerId, callback);
    }

    public ListenerRegistration listenToFarmerOrders(String farmerId,
            Consumer<List<OrderModel>> onOrders, Consumer<Throwable> onFailure) {
        return service.listenToFarmerOrders(farmerId, onOrders, onFailure);
    }

    public ListenerRegistration listenToOrderStats(
            Consumer<OrderStatsModel> onStats, Consumer<Throwable> onFailure) {
        return service.listenToOrderStats(onStats, onFailure);
    }

    public OrderStatsModel getOrderStatsSnapshot() {
        return service.getOrderStatsSnapshot();
    }

    public ListenerRegistration listenToOrders(
            Consumer<List<OrderModel>> onOrders, Consumer<Throwable> onFailure) {
        return service.listenToOrders(onOrders, onFailure);
    }

    public ListenerRegistration listenToNurseryOrders(String nurseryId,
            Consumer<List<OrderModel>> onOrders, Consumer<Throwable> onFailure) {
        return service.listenToNurseryOrders(nurseryId, onOrders, onFailure);
    }

    public void decideOrder(String documentId, String status,
            BiConsumer<Boolean, Throwable> callback) {
        service.decideOrder(documentId, status, callback);
    }
}
