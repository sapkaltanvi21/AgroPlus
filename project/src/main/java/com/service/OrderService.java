package com.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.Duration;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import com.config.FirebaseConfig;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.FieldValue;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.Query;
import com.google.cloud.Timestamp;
import com.model.OrderModel;
import com.model.OrderStatsModel;
import com.google.cloud.firestore.ListenerRegistration;

/** Firestore operations for farmer orders. */
public class OrderService {
    private static final String ORDERS = "orders";
    private static final String CONFIRMED_ORDERS = "confirmed_orders";
    private static final String REJECTED_ORDERS = "rejected_orders";
    private static final String DELIVERY_ASSIGNMENTS = "delivery_assignments";
    private static final String PRODUCTS = "nursery_products";
    private static final Executor CALLBACK_EXECUTOR = Runnable::run;
    private final Firestore db = FirebaseConfig.getFirestore();

    /** Revalidates the product and reserves one stock unit atomically with order creation. */
    public void confirmOrder(OrderModel order, BiConsumer<OrderModel, Throwable> callback) {
        DocumentReference productRef = db.collection(PRODUCTS).document(order.getProductId());
        DocumentReference orderRef = db.collection(ORDERS).document();
        ApiFuture<OrderModel> future = db.runTransaction(transaction -> {
            DocumentSnapshot product = transaction.get(productRef).get();
            if (!product.exists()) {
                throw new IllegalStateException("This crop is no longer available.");
            }

            Object stockObject = product.get("quantity");
            Number stockValue = stockObject instanceof Number ? (Number) stockObject : null;
            int stock = stockValue == null ? 0 : stockValue.intValue();
            if (stock < 1) {
                throw new IllegalStateException("This crop is out of stock.");
            }

            Object priceObject = product.get("price");
            Number priceValue = priceObject instanceof Number ? (Number) priceObject : null;
            order.setCropName(product.getString("name"));
            order.setCropImageUrl(product.getString("imageUrl"));
            order.setCropPrice(priceValue == null ? 0 : priceValue.doubleValue());
            order.setCropVariety(product.getString("variety"));
            order.setNurseryUid(text(product.get("nurseryUid")));
            // NurseryProductModel has no growing-duration field.
            order.setGrowingDuration("Not provided by nursery");
            order.setPaymentStatus("Pending");
            order.setOrderStatus("Pending");

            transaction.update(productRef, "quantity", stock - 1);
            java.util.Map<String, Object> orderData = order.toFirestoreMap();
            orderData.put("createdAt", FieldValue.serverTimestamp());
            orderData.put("quantity", 1);
            transaction.create(orderRef, orderData);
            return order;
        });

        future.addListener(() -> {
            try {
                OrderModel saved = future.get();
                saved.setDocumentId(orderRef.getId());
                try {
                    DocumentSnapshot document = orderRef.get().get();
                    Object createdAt = document.get("createdAt");
                    if (createdAt instanceof Timestamp) saved.setCreatedAt((Timestamp) createdAt);
                } catch (Exception readError) {
                    // Firestore create succeeded; the notification still carries its own server timestamp.
                }
                callback.accept(saved, null);
            } catch (Exception error) {
                callback.accept(null, error.getCause() == null ? error : error.getCause());
            }
        }, CALLBACK_EXECUTOR);
    }

    public void getOrders(String farmerId, BiConsumer<List<OrderModel>, Throwable> callback) {
        ApiFuture<QuerySnapshot> future = db.collection(ORDERS)
            .whereEqualTo("farmerId", farmerId).get();
        future.addListener(() -> {
            try {
                List<OrderModel> orders = new ArrayList<>();
                for (DocumentSnapshot document : future.get().getDocuments()) {
                    OrderModel order = document.toObject(OrderModel.class);
                    if (order != null) orders.add(order);
                }
                callback.accept(orders, null);
            } catch (Exception error) {
                callback.accept(null, error.getCause() == null ? error : error.getCause());
            }
        }, CALLBACK_EXECUTOR);
    }

    /** Loads the authoritative orders collection for read-only administrator views. */
    public List<OrderModel> getAllOrders() {
        try {
            QuerySnapshot snapshot = db.collection(ORDERS).limit(500).get().get();
            List<OrderModel> orders = new ArrayList<>();
            for (DocumentSnapshot document : snapshot.getDocuments()) {
                OrderModel order = new OrderModel();
                order.setDocumentId(document.getId());
                order.setOrderId(text(document.get("orderId")));
                if (order.getOrderId().isBlank()) order.setOrderId(document.getId());
                order.setFarmerId(text(document.get("farmerId")));
                order.setNurseryUid(text(document.get("nurseryUid")));
                order.setBuyerName(text(document.get("buyerName")));
                order.setCropName(text(document.get("cropName")));
                order.setOrderStatus(defaultText(document.get("orderStatus"), "Not provided"));
                order.setPaymentStatus(defaultText(document.get("paymentStatus"), "Not provided"));
                Object quantity = document.get("quantity");
                if (quantity instanceof Number) order.setQuantity(((Number) quantity).intValue());
                Object price = document.get("cropPrice");
                if (price instanceof Number) order.setCropPrice(((Number) price).doubleValue());
                orders.add(order);
            }
            return orders;
        } catch (Exception error) {
            throw new IllegalStateException("Could not load orders from Firestore.", error);
        }
    }

    /** Loads one authoritative order document after a committed status transition. */
    public OrderModel getOrderByDocumentId(String documentId) {
        if (documentId == null || documentId.isBlank()) {
            throw new IllegalArgumentException("Order document ID is required.");
        }
        try {
            DocumentSnapshot document = db.collection(ORDERS).document(documentId.trim()).get().get();
            if (!document.exists()) throw new IllegalStateException("This order no longer exists in Firestore.");
            return mapOrder(document);
        } catch (Exception error) {
            throw new IllegalStateException("Could not reload the updated order from Firestore.", error);
        }
    }

    /** Applies a payment result received from a real provider callback, then reports the saved result. */
    public void recordConfirmedPaymentResult(String documentId, String paymentStatus, String transactionId,
            BiConsumer<OrderModel, Throwable> callback) {
        String normalizedStatus = normalizePaymentStatus(paymentStatus);
        if (documentId == null || documentId.isBlank()) {
            callback.accept(null, new IllegalArgumentException("Order document ID is required."));
            return;
        }
        DocumentReference orderRef = db.collection(ORDERS).document(documentId.trim());
        ApiFuture<OrderModel> future = db.runTransaction(transaction -> {
            DocumentSnapshot current = transaction.get(orderRef).get();
            if (!current.exists()) throw new IllegalStateException("This order no longer exists in Firestore.");
            OrderModel order = mapOrder(current);
            order.setPaymentStatus(normalizedStatus);
            if (transactionId != null && !transactionId.isBlank()) {
                order.setTransactionId(transactionId.trim());
            }
            java.util.Map<String, Object> updates = new java.util.HashMap<>();
            updates.put("paymentStatus", normalizedStatus);
            updates.put("paymentUpdatedAt", FieldValue.serverTimestamp());
            if (transactionId != null && !transactionId.isBlank()) updates.put("transactionId", transactionId.trim());
            transaction.update(orderRef, updates);
            return order;
        });
        future.addListener(() -> {
            try {
                OrderModel saved = future.get();
                DocumentSnapshot latest = orderRef.get().get();
                saved.setPaymentStatus(defaultText(latest.get("paymentStatus"), normalizedStatus));
                saved.setTransactionId(text(latest.get("transactionId")));
                callback.accept(saved, null);
            } catch (Exception error) {
                callback.accept(null, error.getCause() == null ? error : error.getCause());
            }
        }, CALLBACK_EXECUTOR);
    }

    /** Streams all order records, retaining Firestore document IDs for status updates. */
    public ListenerRegistration listenToOrders(
            Consumer<List<OrderModel>> onOrders, Consumer<Throwable> onFailure) {
        return listenToOrders(db.collection(ORDERS), onOrders, onFailure);
    }

    /** Streams only orders whose nursery ownership was copied from their product. */
    public ListenerRegistration listenToNurseryOrders(String nurseryUid,
            Consumer<List<OrderModel>> onOrders, Consumer<Throwable> onFailure) {
        String ownerUid = requireNurseryUid(nurseryUid);
        return listenToOrders(db.collection(ORDERS)
                .whereEqualTo("nurseryUid", ownerUid), onOrders, onFailure);
    }

    private ListenerRegistration listenToOrders(Query query,
            Consumer<List<OrderModel>> onOrders, Consumer<Throwable> onFailure) {
        return query.addSnapshotListener((snapshot, error) -> {
            if (error != null) {
                onFailure.accept(error);
                return;
            }
            if (snapshot == null) return;

            List<OrderModel> orders = new ArrayList<>();
            for (DocumentSnapshot document : snapshot.getDocuments()) {
                OrderModel order = new OrderModel();
                order.setDocumentId(document.getId());
                order.setOrderId(text(document.get("orderId")));
                if (order.getOrderId().isBlank()) order.setOrderId(document.getId());
                order.setBuyerName(text(document.get("buyerName")));
                order.setCropName(text(document.get("cropName")));
                order.setOrderStatus(text(document.get("orderStatus")));
                order.setPaymentStatus(text(document.get("paymentStatus")));
                order.setProductId(text(document.get("productId")));
                Object createdAt = document.get("createdAt");
                if (createdAt instanceof Timestamp) {
                    order.setCreatedAt((Timestamp) createdAt);
                }
                Object price = document.get("cropPrice");
                if (price instanceof Number) {
                    double amount = ((Number) price).doubleValue();
                    if (Double.isFinite(amount) && amount >= 0) order.setCropPrice(amount);
                }
                Object quantity = document.get("quantity");
                if (quantity instanceof Number) order.setQuantity(((Number) quantity).intValue());
                orders.add(order);
            }
            onOrders.accept(orders);
        });
    }

    /** Copies the complete pending order and updates its source in one transaction. */
    public void decideOrder(String documentId, String decision,
            BiConsumer<Boolean, Throwable> callback) {
        boolean confirmed = "Confirmed".equals(decision);
        boolean rejected = "Rejected".equals(decision);
        if (!confirmed && !rejected) {
            callback.accept(Boolean.FALSE, new IllegalArgumentException("Unsupported order decision."));
            return;
        }

        DocumentReference sourceRef = db.collection(ORDERS).document(documentId);
        String destinationCollection = confirmed ? CONFIRMED_ORDERS : REJECTED_ORDERS;
        DocumentReference destinationRef = db.collection(destinationCollection).document(documentId);
        DocumentReference assignmentRef = db.collection(DELIVERY_ASSIGNMENTS).document(documentId);
        String timestampField = confirmed ? "confirmedAt" : "rejectedAt";

        ApiFuture<Boolean> future = db.runTransaction(transaction -> {
            DocumentSnapshot source = transaction.get(sourceRef).get();
            if (!source.exists()) {
                throw new IllegalStateException("This order no longer exists in Firestore.");
            }
            String currentStatus = text(source.get("orderStatus"));
            if (!"Pending".equalsIgnoreCase(currentStatus)) {
                throw new IllegalStateException("Only pending orders can be confirmed or rejected. Current status: "
                    + (currentStatus.isBlank() ? "Unknown" : currentStatus));
            }

            DocumentSnapshot destination = transaction.get(destinationRef).get();
            if (destination.exists()) {
                throw new IllegalStateException("This order already has a "
                    + (confirmed ? "confirmation" : "rejection") + " record.");
            }

            DocumentSnapshot assignment = confirmed ? transaction.get(assignmentRef).get() : null;
            if (assignment != null && assignment.exists()) {
                throw new IllegalStateException("A delivery assignment already exists for this order.");
            }

            java.util.Map<String, Object> completeOrder = new java.util.HashMap<>(source.getData());
            completeOrder.put("orderStatus", decision);
            completeOrder.put(timestampField, FieldValue.serverTimestamp());
            transaction.create(destinationRef, completeOrder);
            if (confirmed) {
                java.util.Map<String, Object> deliveryAssignment =
                    new java.util.HashMap<>(source.getData());
                deliveryAssignment.put("orderStatus", "Confirmed");
                deliveryAssignment.put("assignmentStatus", "Pending");
                deliveryAssignment.put("deliveryStatus", "Pending");
                deliveryAssignment.put("assignedAt", FieldValue.serverTimestamp());
                deliveryAssignment.put("deliveryCharge", 30);
                transaction.create(assignmentRef, deliveryAssignment);
            }
            transaction.update(sourceRef, "orderStatus", decision);
            return Boolean.TRUE;
        });

        future.addListener(() -> {
            try {
                callback.accept(future.get(), null);
            } catch (Exception error) {
                callback.accept(Boolean.FALSE, error.getCause() == null ? error : error.getCause());
            }
        }, CALLBACK_EXECUTOR);
    }

    /** Streams aggregate dashboard values from each full orders collection snapshot. */
    public ListenerRegistration listenToOrderStats(
            Consumer<OrderStatsModel> onStats, Consumer<Throwable> onFailure) {
        return listenToOrderStats(db.collection(ORDERS), onStats, onFailure);
    }

    /** Streams statistics for orders with a confirmed nursery owner UID only. */
    public ListenerRegistration listenToNurseryOrderStats(String nurseryUid,
            Consumer<OrderStatsModel> onStats, Consumer<Throwable> onFailure) {
        String ownerUid = requireNurseryUid(nurseryUid);
        return listenToOrderStats(db.collection(ORDERS)
                .whereEqualTo("nurseryUid", ownerUid), onStats, onFailure);
    }

    private ListenerRegistration listenToOrderStats(Query query,
            Consumer<OrderStatsModel> onStats, Consumer<Throwable> onFailure) {
        AtomicBoolean active = new AtomicBoolean(true);
        ScheduledExecutorService monthBoundaryScheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "order-stats-month-boundary");
            thread.setDaemon(true);
            return thread;
        });
        java.util.concurrent.atomic.AtomicReference<QuerySnapshot> latestSnapshot =
            new java.util.concurrent.atomic.AtomicReference<>();
        Runnable[] scheduleNextMonth = new Runnable[1];
        scheduleNextMonth[0] = () -> {
            if (!active.get()) return;
            ZoneId zone = ZoneId.systemDefault();
            ZonedDateTime now = ZonedDateTime.now(zone);
            ZonedDateTime nextMonth = YearMonth.from(now).plusMonths(1)
                .atDay(1).atStartOfDay(zone);
            long delay = Math.max(1, Duration.between(now, nextMonth).toMillis());
            monthBoundaryScheduler.schedule(() -> {
                QuerySnapshot snapshot = latestSnapshot.get();
                if (active.get() && snapshot != null) onStats.accept(calculateOrderStats(snapshot));
                scheduleNextMonth[0].run();
            }, delay, TimeUnit.MILLISECONDS);
        };
        scheduleNextMonth[0].run();

        ListenerRegistration firestoreRegistration;
        try {
            firestoreRegistration = query.addSnapshotListener((snapshot, error) -> {
                if (error != null) {
                    if (active.get()) onFailure.accept(error);
                    return;
                }
                if (snapshot == null || !active.get()) return;
                latestSnapshot.set(snapshot);
                onStats.accept(calculateOrderStats(snapshot));
            });
        } catch (RuntimeException error) {
            active.set(false);
            monthBoundaryScheduler.shutdownNow();
            throw error;
        }
        return () -> {
            active.set(false);
            firestoreRegistration.remove();
            monthBoundaryScheduler.shutdownNow();
        };
    }

    private static String requireNurseryUid(String nurseryUid) {
        if (nurseryUid == null || nurseryUid.isBlank()) {
            throw new IllegalArgumentException("A signed-in nursery owner UID is required.");
        }
        return nurseryUid.trim();
    }

    private static OrderStatsModel calculateOrderStats(QuerySnapshot snapshot) {
        int pendingOrders = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal monthlySales = BigDecimal.ZERO;
        YearMonth currentMonth = YearMonth.now(ZoneId.systemDefault());

        for (DocumentSnapshot document : snapshot.getDocuments()) {
            String orderStatus = text(document.get("orderStatus"));
            String paymentStatus = text(document.get("paymentStatus"));
            if ("pending".equalsIgnoreCase(orderStatus)) pendingOrders++;

            if (!isCompletedAndPaid(orderStatus, paymentStatus)) continue;
            BigDecimal amount = validAmount(document.get("cropPrice"));
            if (amount == null) continue;
            totalRevenue = totalRevenue.add(amount);

            YearMonth orderMonth = orderMonth(document.get("createdAt"));
            if (currentMonth.equals(orderMonth)) monthlySales = monthlySales.add(amount);
        }

        return new OrderStatsModel(snapshot.size(), pendingOrders, totalRevenue, monthlySales);
    }

    private static boolean isCompletedAndPaid(String orderStatus, String paymentStatus) {
        boolean completed = "completed".equalsIgnoreCase(orderStatus)
            || "delivered".equalsIgnoreCase(orderStatus);
        return completed && "paid".equalsIgnoreCase(paymentStatus);
    }

    private static String text(Object value) {
        return value instanceof String ? ((String) value).trim() : "";
    }

    private static String defaultText(Object value, String fallback) {
        String result = text(value);
        return result.isBlank() ? fallback : result;
    }

    private static OrderModel mapOrder(DocumentSnapshot document) {
        OrderModel order = new OrderModel();
        order.setDocumentId(document.getId());
        order.setOrderId(defaultText(document.get("orderId"), document.getId()));
        order.setProductId(text(document.get("productId")));
        order.setFarmerId(text(document.get("farmerId")));
        order.setNurseryUid(text(document.get("nurseryUid")));
        order.setCropName(text(document.get("cropName")));
        order.setCropImageUrl(text(document.get("cropImageUrl")));
        Object price = document.get("cropPrice");
        if (price instanceof Number) order.setCropPrice(((Number) price).doubleValue());
        Object quantity = document.get("quantity");
        if (quantity instanceof Number) order.setQuantity(((Number) quantity).intValue());
        order.setCropVariety(text(document.get("cropVariety")));
        order.setGrowingDuration(text(document.get("growingDuration")));
        order.setBuyerName(text(document.get("buyerName")));
        order.setMobileNumber(text(document.get("mobileNumber")));
        order.setDeliveryAddress(text(document.get("deliveryAddress")));
        order.setCity(text(document.get("city")));
        order.setPaymentMethod(text(document.get("paymentMethod")));
        order.setPaymentStatus(defaultText(document.get("paymentStatus"), "Pending"));
        order.setTransactionId(text(document.get("transactionId")));
        order.setOrderStatus(defaultText(document.get("orderStatus"), "Pending"));
        Object createdAt = document.get("createdAt");
        if (createdAt instanceof Timestamp) order.setCreatedAt((Timestamp) createdAt);
        return order;
    }

    private static String normalizePaymentStatus(String status) {
        if ("Pending".equalsIgnoreCase(status)) return "Pending";
        if ("Paid".equalsIgnoreCase(status) || "Successful".equalsIgnoreCase(status)) return "Paid";
        if ("Failed".equalsIgnoreCase(status)) return "Failed";
        throw new IllegalArgumentException("Payment result must be Pending, Paid/Successful, or Failed.");
    }

    private static BigDecimal validAmount(Object value) {
        if (!(value instanceof Number)) return null;
        try {
            BigDecimal amount = new BigDecimal(value.toString());
            return amount.signum() >= 0 ? amount : null;
        } catch (NumberFormatException error) {
            return null;
        }
    }

    private static YearMonth orderMonth(Object value) {
        Instant instant = null;
        if (value instanceof Timestamp) {
            instant = ((Timestamp) value).toDate().toInstant();
        } else if (value instanceof Date) {
            instant = ((Date) value).toInstant();
        }
        return instant == null ? null
            : YearMonth.from(instant.atZone(ZoneId.systemDefault()).toLocalDate());
    }
}
