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
    private final NotificationController notificationController = new NotificationController();

    public void loadSelectedProduct(String productId,
            BiConsumer<NurseryProductModel, Throwable> callback) {
        productService.fetchProduct(productId, callback);
    }

    public void confirmOrder(OrderModel order, BiConsumer<OrderModel, Throwable> callback) {
        if (order.getOrderId() == null || order.getOrderId().isBlank()) {
            order.setOrderId("KN-" + UUID.randomUUID());
        }
        service.confirmOrder(order, (savedOrder, error) -> {
            if (error != null || savedOrder == null) {
                callback.accept(savedOrder, error);
                return;
            }
            try {
                notificationController.saveOrderCreatedNotification(savedOrder);
                notificationController.savePaymentStatusNotification(
                        savedOrder, savedOrder.getPaymentStatus(), savedOrder.getTransactionId());
                callback.accept(savedOrder, null);
            } catch (RuntimeException notificationError) {
                callback.accept(savedOrder, new IllegalStateException(
                        "The order was saved, but its Admin notification could not be saved.", notificationError));
            }
        });
    }

    public void getOrders(String farmerId, BiConsumer<List<OrderModel>, Throwable> callback) {
        service.getOrders(farmerId, callback);
    }

    public List<OrderModel> getAllOrders() {
        return service.getAllOrders();
    }

    public ListenerRegistration listenToOrderStats(
            Consumer<OrderStatsModel> onStats, Consumer<Throwable> onFailure) {
        return service.listenToOrderStats(onStats, onFailure);
    }

    public ListenerRegistration listenToNurseryOrderStats(String nurseryUid,
            Consumer<OrderStatsModel> onStats, Consumer<Throwable> onFailure) {
        return service.listenToNurseryOrderStats(nurseryUid, onStats, onFailure);
    }

    public ListenerRegistration listenToOrders(
            Consumer<List<OrderModel>> onOrders, Consumer<Throwable> onFailure) {
        return service.listenToOrders(onOrders, onFailure);
    }

    public ListenerRegistration listenToNurseryOrders(String nurseryUid,
            Consumer<List<OrderModel>> onOrders, Consumer<Throwable> onFailure) {
        return service.listenToNurseryOrders(nurseryUid, onOrders, onFailure);
    }

    public void decideOrder(String documentId, String status,
            BiConsumer<Boolean, Throwable> callback) {
        service.decideOrder(documentId, status, (saved, error) -> {
            if (error != null || !Boolean.TRUE.equals(saved)) {
                callback.accept(saved, error);
                return;
            }
            try {
                OrderModel updatedOrder = service.getOrderByDocumentId(documentId);
                notificationController.saveOrderStatusNotification(updatedOrder, status);
                callback.accept(Boolean.TRUE, null);
            } catch (RuntimeException notificationOrReadError) {
                callback.accept(Boolean.TRUE, new IllegalStateException(
                        "The order status was saved, but its Admin notification could not be saved.",
                        notificationOrReadError));
            }
        });
    }

    /** Call only from a payment provider's confirmed result callback, never on opening checkout. */
    public void recordConfirmedPaymentResult(String orderDocumentId, String paymentStatus, String transactionId,
            BiConsumer<OrderModel, Throwable> callback) {
        service.recordConfirmedPaymentResult(orderDocumentId, paymentStatus, transactionId, (order, error) -> {
            if (error != null || order == null) {
                callback.accept(order, error);
                return;
            }
            try {
                notificationController.savePaymentStatusNotification(
                        order, order.getPaymentStatus(), order.getTransactionId());
                callback.accept(order, null);
            } catch (RuntimeException notificationError) {
                callback.accept(order, new IllegalStateException(
                        "The payment result was saved, but its Admin notification could not be saved.",
                        notificationError));
            }
        });
    }
}
