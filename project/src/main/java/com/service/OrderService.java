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
            String nurseryId = firstText(product, "nurseryUid", "nurseryId", "ownerUid", "userId", "uid");
            order.setNurseryId(nurseryId);
            String nurseryName = firstText(product, "nurseryName");
            if (!nurseryId.isBlank()) {
                DocumentSnapshot nurseryProfile = transaction.get(db.collection("users").document(nurseryId)).get();
                if (nurseryName.isBlank() && nurseryProfile.exists()) {
                    nurseryName = firstText(nurseryProfile, "nurseryName", "name");
                }
            }
            order.setNurseryName(nurseryName);
            // NurseryProductModel has no growing-duration field.
            order.setGrowingDuration("Not provided by nursery");
            if (order.getPaymentStatus() == null || order.getPaymentStatus().isBlank()) {
                order.setPaymentStatus("Pending");
            }
            order.setOrderStatus("Pending");

            transaction.update(productRef, "quantity", stock - 1);
            java.util.Map<String, Object> orderData = order.toFirestoreMap();
            orderData.put("createdAt", FieldValue.serverTimestamp());
            orderData.put("quantity", 1);
            transaction.create(orderRef, orderData);
            order.setDocumentId(orderRef.getId());
            return order;
        });

        future.addListener(() -> {
            try {
                callback.accept(future.get(), null);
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
                for (DocumentSnapshot document : future.get().getDocuments()) orders.add(readOrder(document));
                callback.accept(orders, null);
            } catch (Exception error) {
                callback.accept(null, error.getCause() == null ? error : error.getCause());
            }
        }, CALLBACK_EXECUTOR);
    }

    public ListenerRegistration listenToFarmerOrders(String farmerId,
            Consumer<List<OrderModel>> onOrders, Consumer<Throwable> onFailure) {
        if (farmerId == null || farmerId.isBlank()) {
            onFailure.accept(new IllegalStateException("The signed-in farmer ID is unavailable."));
            return () -> { };
        }
        java.util.concurrent.atomic.AtomicBoolean active = new java.util.concurrent.atomic.AtomicBoolean(true);
        ListenerRegistration registration = db.collection(ORDERS)
                .whereEqualTo("farmerId", farmerId)
                .addSnapshotListener((snapshot, error) -> {
                    if (!active.get()) return;
                    if (error != null) { onFailure.accept(error); return; }
                    if (snapshot == null) return;
                    try {
                        List<OrderModel> orders = new ArrayList<>();
                        for (DocumentSnapshot document : snapshot.getDocuments()) {
                            orders.add(readOrder(document));
                        }
                        onOrders.accept(orders);
                    } catch (RuntimeException mappingError) {
                        onFailure.accept(mappingError);
                    }
                });
        return () -> { active.set(false); registration.remove(); };
    }

    /** Streams all order records, retaining Firestore document IDs for status updates. */
    public ListenerRegistration listenToOrders(
            Consumer<List<OrderModel>> onOrders, Consumer<Throwable> onFailure) {
        return db.collection(ORDERS).addSnapshotListener((snapshot, error) -> {
            if (error != null) {
                onFailure.accept(error);
                return;
            }
            if (snapshot == null) return;

            List<OrderModel> orders = new ArrayList<>();
            for (DocumentSnapshot document : snapshot.getDocuments()) {
                OrderModel order = new OrderModel();
                order = readOrder(document);
                orders.add(order);
            }
            onOrders.accept(orders);
        });
    }

    /** Streams order requests for one nursery so its dashboard can show new farmer orders. */
    public ListenerRegistration listenToNurseryOrders(String nurseryId,
            Consumer<List<OrderModel>> onOrders, Consumer<Throwable> onFailure) {
        if (nurseryId == null || nurseryId.isBlank()) {
            onFailure.accept(new IllegalStateException("The signed-in nursery ID is unavailable."));
            return () -> { };
        }
        java.util.concurrent.atomic.AtomicBoolean active = new java.util.concurrent.atomic.AtomicBoolean(true);
        ListenerRegistration registration = db.collection(ORDERS)
                .whereEqualTo("nurseryId", nurseryId)
                .addSnapshotListener((snapshot, error) -> {
                    if (!active.get()) return;
                    if (error != null) { onFailure.accept(error); return; }
                    if (snapshot == null) return;
                    try {
                        List<OrderModel> orders = new ArrayList<>();
                        for (DocumentSnapshot document : snapshot.getDocuments()) {
                            orders.add(readOrder(document));
                        }
                        onOrders.accept(orders);
                    } catch (RuntimeException mappingError) {
                        onFailure.accept(mappingError);
                    }
                });
        return () -> { active.set(false); registration.remove(); };
    }

    private static OrderModel readOrder(DocumentSnapshot document) {
        OrderModel order = new OrderModel();
        order.setDocumentId(document.getId());
        order.setOrderId(firstText(document, "orderId"));
        if (order.getOrderId().isBlank()) order.setOrderId(document.getId());
        order.setProductId(firstText(document, "productId", "cropId"));
        order.setNurseryId(firstText(document, "nurseryId", "nurseryUid"));
        order.setNurseryName(firstText(document, "nurseryName"));
        order.setFarmerId(firstText(document, "farmerId"));
        order.setBuyerName(firstText(document, "buyerName", "farmerName"));
        order.setMobileNumber(firstText(document, "mobileNumber", "farmerPhone"));
        order.setCropName(firstText(document, "cropName", "productName"));
        order.setCropImageUrl(firstText(document, "cropImageUrl", "productImageUrl"));
        order.setCropVariety(firstText(document, "cropVariety", "variety"));
        order.setDeliveryAddress(firstText(document, "deliveryAddress", "deliveryLocation"));
        order.setCity(firstText(document, "city"));
        order.setPaymentMethod(firstText(document, "paymentMethod"));
        order.setPaymentStatus(firstText(document, "paymentStatus"));
        order.setOrderStatus(firstText(document, "orderStatus"));
        Object price = document.get("cropPrice");
        if (price instanceof Number amount && Double.isFinite(amount.doubleValue()) && amount.doubleValue() >= 0) {
            order.setCropPrice(amount.doubleValue());
        }
        Object quantity = document.get("quantity");
        if (quantity instanceof Number count && count.intValue() > 0) order.setQuantity(count.intValue());
        return order;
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
            firestoreRegistration = db.collection(ORDERS).addSnapshotListener((snapshot, error) -> {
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

    /** Loads the initial dashboard snapshot before the window is shown. */
    public OrderStatsModel getOrderStatsSnapshot() {
        try {
            return calculateOrderStats(db.collection(ORDERS).get().get());
        } catch (Exception error) {
            throw new IllegalStateException("Could not load initial order statistics.", error);
        }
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

    private static String firstText(DocumentSnapshot document, String... fields) {
        for (String field : fields) {
            String value = text(document.get(field));
            if (!value.isBlank()) return value;
        }
        return "";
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
