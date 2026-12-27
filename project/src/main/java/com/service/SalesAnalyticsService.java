package com.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

import com.config.FirebaseConfig;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.ListenerRegistration;
import com.google.cloud.firestore.QuerySnapshot;
import com.model.SalesAnalyticsData;

/** Reads the existing Firestore collections used by nursery products and orders. */
public final class SalesAnalyticsService {
    private static final String PRODUCTS = "nursery_products";
    private static final String ORDERS = "orders";
    private static final String DELIVERY_ASSIGNMENTS = "delivery_assignments";
    private static final List<String> OWNER_FIELDS =
            List.of("nurseryUid", "nurseryId", "ownerUid", "userId", "uid");

    private final Firestore db = FirebaseConfig.getFirestore();

    public ListenerRegistration listenToNurserySales(String nurseryUid,
            Consumer<SalesAnalyticsData> onData, Consumer<Throwable> onFailure) {
        if (nurseryUid == null || nurseryUid.isBlank()) {
            onFailure.accept(new IllegalStateException("The logged-in nursery ID is unavailable."));
            return () -> { };
        }

        AtomicBoolean active = new AtomicBoolean(true);
        Object lock = new Object();
        QuerySnapshot[] latest = new QuerySnapshot[3];
        Runnable publish = () -> {
            SalesAnalyticsData data;
            synchronized (lock) {
                if (!active.get() || latest[0] == null || latest[1] == null) return;
                data = buildData(nurseryUid, latest[0], latest[1], latest[2]);
            }
            if (active.get()) onData.accept(data);
        };

        ListenerRegistration products = null;
        ListenerRegistration orders = null;
        ListenerRegistration assignments = null;
        try {
            products = db.collection(PRODUCTS).addSnapshotListener((snapshot, error) -> {
                if (!active.get()) return;
                if (error != null) { onFailure.accept(error); return; }
                if (snapshot == null) return;
                synchronized (lock) { latest[0] = snapshot; }
                publish.run();
            });
            orders = db.collection(ORDERS).addSnapshotListener((snapshot, error) -> {
                if (!active.get()) return;
                if (error != null) { onFailure.accept(error); return; }
                if (snapshot == null) return;
                synchronized (lock) { latest[1] = snapshot; }
                publish.run();
            });
            assignments = db.collection(DELIVERY_ASSIGNMENTS).addSnapshotListener((snapshot, error) -> {
                if (!active.get()) return;
                if (error != null) { onFailure.accept(error); return; }
                if (snapshot == null) return;
                synchronized (lock) { latest[2] = snapshot; }
                publish.run();
            });
        } catch (RuntimeException error) {
            active.set(false);
            if (products != null) products.remove();
            if (orders != null) orders.remove();
            if (assignments != null) assignments.remove();
            throw error;
        }

        ListenerRegistration productListener = products;
        ListenerRegistration orderListener = orders;
        ListenerRegistration assignmentListener = assignments;
        return () -> {
            active.set(false);
            productListener.remove();
            orderListener.remove();
            assignmentListener.remove();
        };
    }

    private static SalesAnalyticsData buildData(String nurseryUid, QuerySnapshot productSnapshot,
            QuerySnapshot orderSnapshot, QuerySnapshot assignmentSnapshot) {
        Map<String, SalesAnalyticsData.Product> products = new LinkedHashMap<>();
        for (DocumentSnapshot document : productSnapshot.getDocuments()) {
            Map<String, Object> values = document.getData();
            if (values == null || !belongsToNursery(values, nurseryUid)) continue;
            String name = firstText(values, "name", "productName");
            BigDecimal price = firstNumber(values, "price", "marketPrice");
            int stock = firstInteger(values, "quantity", "availableStock", "availableQuantity",
                    "stockQuantity", "stock");
            products.put(document.getId(), new SalesAnalyticsData.Product(document.getId(),
                    name.isBlank() ? "Unnamed product" : name, price, stock, isActive(values)));
        }

        List<SalesAnalyticsData.Order> orders = new ArrayList<>();
        Set<String> relatedOrderIds = new HashSet<>();
        for (DocumentSnapshot document : orderSnapshot.getDocuments()) {
            Map<String, Object> values = document.getData();
            if (values == null) continue;
            String productId = firstText(values, "productId", "cropId");
            if (!products.containsKey(productId)) continue;
            String orderId = firstText(values, "orderId", "id");
            relatedOrderIds.add(document.getId());
            if (!orderId.isBlank()) relatedOrderIds.add(orderId);
            String productName = firstText(values, "cropName", "productName", "plantName");
            orders.add(new SalesAnalyticsData.Order(document.getId(), productId,
                    productName.isBlank() ? products.get(productId).name() : productName,
                    firstNumber(values, "cropPrice", "unitPrice", "price"),
                    firstInteger(values, "quantity", "orderQuantity"),
                    firstText(values, "orderStatus", "status"), timestamp(values.get("createdAt"))));
        }

        Set<String> deliveredOrderIds = new LinkedHashSet<>();
        if (assignmentSnapshot != null) {
            for (DocumentSnapshot document : assignmentSnapshot.getDocuments()) {
                Map<String, Object> values = document.getData();
                if (values == null || !"delivered".equalsIgnoreCase(
                        firstText(values, "deliveryStatus", "assignmentStatus"))) continue;
                String productId = firstText(values, "productId", "cropId");
                String linkedOrderId = firstText(values, "orderDocumentId", "orderId");
                if (products.containsKey(productId) || relatedOrderIds.contains(document.getId())
                        || relatedOrderIds.contains(linkedOrderId)) {
                    deliveredOrderIds.add(document.getId());
                    if (!linkedOrderId.isBlank()) deliveredOrderIds.add(linkedOrderId);
                }
            }
        }
        return new SalesAnalyticsData(List.copyOf(products.values()), orders, deliveredOrderIds);
    }

    private static boolean belongsToNursery(Map<String, Object> values, String nurseryUid) {
        for (String field : OWNER_FIELDS) {
            Object owner = values.get(field);
            if (owner != null && nurseryUid.equals(String.valueOf(owner))) return true;
        }
        return false;
    }

    private static boolean isActive(Map<String, Object> values) {
        for (String key : List.of("isActive", "active")) {
            Object active = values.get(key);
            if (active instanceof Boolean) return (Boolean) active;
        }
        String status = firstText(values, "status", "productStatus");
        return !(status.equalsIgnoreCase("inactive") || status.equalsIgnoreCase("disabled")
                || status.equalsIgnoreCase("archived"));
    }

    private static String firstText(Map<String, Object> values, String... keys) {
        for (String key : keys) {
            Object value = values.get(key);
            if (value != null) return String.valueOf(value).trim();
        }
        return "";
    }

    private static BigDecimal firstNumber(Map<String, Object> values, String... keys) {
        for (String key : keys) {
            Object value = values.get(key);
            if (value instanceof Number) {
                try {
                    BigDecimal number = new BigDecimal(value.toString());
                    if (number.signum() >= 0) return number;
                } catch (NumberFormatException ignored) { }
            }
        }
        return BigDecimal.ZERO;
    }

    private static int firstInteger(Map<String, Object> values, String... keys) {
        for (String key : keys) {
            Object value = values.get(key);
            if (value instanceof Number) return Math.max(0, ((Number) value).intValue());
            if (value != null) {
                try { return Math.max(0, Integer.parseInt(String.valueOf(value))); }
                catch (NumberFormatException ignored) { }
            }
        }
        return -1;
    }

    private static Instant timestamp(Object value) {
        if (value instanceof Timestamp) return ((Timestamp) value).toDate().toInstant();
        if (value instanceof Date) return ((Date) value).toInstant();
        if (value instanceof Instant) return (Instant) value;
        if (value instanceof Number) return Instant.ofEpochMilli(((Number) value).longValue());
        if (value instanceof String) {
            try { return Instant.parse((String) value); }
            catch (RuntimeException ignored) { return null; }
        }
        return null;
    }
}
