package com.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Immutable Firestore data and derived sales/demand analytics for one nursery. */
public final class SalesAnalyticsData {
    public enum Range {
        LAST_7_DAYS("Last 7 Days"),
        LAST_30_DAYS("Last 30 Days"),
        LAST_6_MONTHS("Last 6 Months"),
        THIS_YEAR("This Year");

        private final String label;
        Range(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    public enum Granularity {
        DAILY("Daily"), WEEKLY("Weekly"), MONTHLY("Monthly");
        private final String label;
        Granularity(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    public record Product(String id, String name, BigDecimal price, int stock, boolean active) { }
    public record Order(String id, String productId, String productName, BigDecimal unitPrice,
                        int quantity, String status, Instant createdAt) { }
    public record TrendPoint(String label, BigDecimal revenue, int quantity) { }
    public record ProductMetric(String id, String name, BigDecimal price, int stock,
                                int quantitySold, BigDecimal revenue, int salesOrders,
                                int quantityDemanded, int demandOrders, String demandGrowth,
                                String demandStatus, String salesPerformance) { }

    public record Summary(int totalProducts, int availableProducts, int outOfStockProducts,
                          int activeProducts, int totalOrders, int confirmedOrders,
                          int completedOrders, int pendingOrders, int cancelledOrders,
                          int totalQuantitySold,
                          BigDecimal totalRevenue, BigDecimal todayRevenue,
                          BigDecimal thisMonthRevenue, BigDecimal previousMonthRevenue,
                          String revenueGrowth, List<TrendPoint> trends,
                          List<ProductMetric> products) { }

    private final List<Product> products;
    private final List<Order> orders;
    private final Set<String> deliveredOrderIds;

    public SalesAnalyticsData(List<Product> products, List<Order> orders,
                              Set<String> deliveredOrderIds) {
        this.products = List.copyOf(products);
        this.orders = List.copyOf(orders);
        this.deliveredOrderIds = Set.copyOf(deliveredOrderIds);
    }

    public Summary summarize(Range range, ZoneId zone) {
        Granularity granularity = range == Range.LAST_6_MONTHS || range == Range.THIS_YEAR
                ? Granularity.MONTHLY : Granularity.DAILY;
        return summarize(range, granularity, zone);
    }

    public Summary summarize(Range range, Granularity granularity, ZoneId zone) {
        LocalDate today = LocalDate.now(zone);
        Period period = Period.forRange(range, today, granularity);
        Map<String, Product> productById = new HashMap<>();
        for (Product product : products) productById.put(product.id(), product);

        int available = (int) products.stream().filter(product -> product.stock() > 0).count();
        int outOfStock = (int) products.stream().filter(product -> product.stock() == 0).count();
        int active = (int) products.stream().filter(Product::active).count();
        int confirmed = 0;
        int completed = 0;
        int pending = 0;
        int cancelled = 0;
        int totalQuantitySold = 0;
        BigDecimal revenue = BigDecimal.ZERO;
        BigDecimal todayRevenue = BigDecimal.ZERO;
        BigDecimal monthRevenue = BigDecimal.ZERO;
        BigDecimal previousMonthRevenue = BigDecimal.ZERO;
        Map<String, MutableMetric> metricById = new LinkedHashMap<>();
        for (Product product : products) metricById.put(product.id(), new MutableMetric(product));
        Map<String, MutableTrend> trendByKey = new LinkedHashMap<>();
        for (Bucket bucket : period.buckets()) trendByKey.put(bucket.key(), new MutableTrend(bucket.label()));

        for (Order order : orders) {
            String status = normalize(order.status());
            boolean rejected = status.equals("rejected") || status.equals("cancelled")
                    || status.equals("canceled") || status.equals("cancel");
            boolean delivered = deliveredOrderIds.contains(order.id())
                    || status.equals("completed") || status.equals("delivered");
            boolean isConfirmed = !rejected && !delivered
                    && (status.equals("confirmed") || status.equals("dispatched")
                        || status.equals("in transit") || status.equals("picked up"));
            boolean isPending = status.equals("pending");
            if (rejected) cancelled++;
            else if (delivered) completed++;
            else if (isConfirmed) confirmed++;
            else if (isPending) pending++;

            Product product = productById.get(order.productId());
            if (product == null) continue;
            MutableMetric metric = metricById.get(product.id());
            int quantity = Math.max(0, order.quantity());
            boolean demandOrder = !rejected && quantity > 0;
            boolean sale = !rejected && (delivered || isConfirmed);
            BigDecimal lineRevenue = sale
                    ? order.unitPrice().multiply(BigDecimal.valueOf(quantity)) : BigDecimal.ZERO;

            if (demandOrder) {
                metric.quantityDemanded += quantity;
                metric.demandOrders++;
                if (period.containsCurrent(order.createdAt(), zone)) metric.currentDemand += quantity;
                else if (period.containsPrevious(order.createdAt(), zone)) metric.previousDemand += quantity;
            }
            if (sale) {
                metric.quantitySold += quantity;
                metric.salesOrders++;
                metric.revenue = metric.revenue.add(lineRevenue);
                revenue = revenue.add(lineRevenue);
                totalQuantitySold += quantity;
            }
            if (sale && order.createdAt() != null) {
                LocalDate orderDate = order.createdAt().atZone(zone).toLocalDate();
                if (orderDate.equals(today)) todayRevenue = todayRevenue.add(lineRevenue);
                YearMonth orderMonth = YearMonth.from(orderDate);
                if (orderMonth.equals(YearMonth.from(today))) monthRevenue = monthRevenue.add(lineRevenue);
                if (orderMonth.equals(YearMonth.from(today).minusMonths(1))) {
                    previousMonthRevenue = previousMonthRevenue.add(lineRevenue);
                }
            }
            Bucket bucket = period.bucketFor(order.createdAt(), zone);
            if (bucket != null) {
                MutableTrend trend = trendByKey.get(bucket.key());
                if (demandOrder) trend.quantity += quantity;
                if (sale) trend.revenue = trend.revenue.add(lineRevenue);
            }
        }

        List<TrendPoint> trends = trendByKey.values().stream()
                .map(value -> new TrendPoint(value.label, value.revenue, value.quantity)).toList();
        List<ProductMetric> productMetrics = new ArrayList<>();
        List<MutableMetric> salesRanking = metricById.values().stream()
                .sorted(Comparator.comparingInt((MutableMetric metric) -> metric.quantitySold).reversed()
                        .thenComparing(metric -> metric.product.name(), String.CASE_INSENSITIVE_ORDER))
                .toList();
        Map<String, Integer> salesRankById = new HashMap<>();
        for (int index = 0; index < salesRanking.size(); index++) {
            salesRankById.put(salesRanking.get(index).product.id(), index + 1);
        }
        for (MutableMetric metric : metricById.values()) {
            String growth = growthText(metric.currentDemand, metric.previousDemand);
            String status = metric.previousDemand == 0 ? "Insufficient historical data"
                    : metric.currentDemand > metric.previousDemand ? "Growing"
                    : metric.currentDemand < metric.previousDemand ? "Declining" : "Steady";
            productMetrics.add(new ProductMetric(metric.product.id(), metric.product.name(),
                    metric.product.price(), metric.product.stock(), metric.quantitySold,
                    metric.revenue, metric.salesOrders, metric.quantityDemanded,
                    metric.demandOrders, growth, status, metric.quantitySold == 0
                            ? "No sales" : "Sales rank #" + salesRankById.get(metric.product.id())));
        }
        productMetrics.sort(Comparator.comparingInt(ProductMetric::quantityDemanded).reversed()
                .thenComparing(ProductMetric::name, String.CASE_INSENSITIVE_ORDER));

        String revenueGrowth = growthText(monthRevenue, previousMonthRevenue);
        return new Summary(products.size(), available, outOfStock,
                active, orders.size(), confirmed, completed, pending, cancelled,
                totalQuantitySold,
                revenue, todayRevenue, monthRevenue, previousMonthRevenue,
                revenueGrowth, trends, List.copyOf(productMetrics));
    }

    private static String growthText(BigDecimal current, BigDecimal previous) {
        if (previous.signum() == 0) return "Insufficient historical data";
        BigDecimal percent = current.subtract(previous).multiply(BigDecimal.valueOf(100))
                .divide(previous, 1, RoundingMode.HALF_UP);
        return (percent.signum() > 0 ? "+" : "") + percent.toPlainString() + "%";
    }

    private static String growthText(int current, int previous) {
        return growthText(BigDecimal.valueOf(current), BigDecimal.valueOf(previous));
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private static final class MutableMetric {
        final Product product;
        int quantitySold;
        int salesOrders;
        int quantityDemanded;
        int demandOrders;
        int currentDemand;
        int previousDemand;
        BigDecimal revenue = BigDecimal.ZERO;
        MutableMetric(Product product) { this.product = product; }
    }

    private static final class MutableTrend {
        final String label;
        int quantity;
        BigDecimal revenue = BigDecimal.ZERO;
        MutableTrend(String label) { this.label = label; }
    }

    private record Bucket(String key, String label, LocalDate start, LocalDate endExclusive) { }

    private record Period(LocalDate currentStart, LocalDate currentEndExclusive,
                          LocalDate previousStart, LocalDate previousEndExclusive,
                          List<Bucket> buckets) {
        static Period forRange(Range range, LocalDate today, Granularity granularity) {
            LocalDate currentStart;
            LocalDate currentEnd = today.plusDays(1);
            LocalDate previousStart;
            LocalDate previousEnd;
            if (range == Range.LAST_7_DAYS || range == Range.LAST_30_DAYS) {
                int days = range == Range.LAST_7_DAYS ? 7 : 30;
                currentStart = today.minusDays(days - 1L);
                previousStart = currentStart.minusDays(days);
                previousEnd = currentStart;
            } else if (range == Range.LAST_6_MONTHS) {
                YearMonth first = YearMonth.from(today).minusMonths(5);
                YearMonth previousFirst = first.minusMonths(6);
                currentStart = first.atDay(1);
                currentEnd = YearMonth.from(today).plusMonths(1).atDay(1);
                previousStart = previousFirst.atDay(1);
                previousEnd = currentStart;
            } else {
                currentStart = today.withDayOfYear(1);
                currentEnd = today.plusDays(1);
                previousStart = currentStart.minusYears(1);
                previousEnd = currentStart;
            }
            List<Bucket> buckets = new ArrayList<>();
            if (granularity == Granularity.DAILY) {
                for (LocalDate date = currentStart; date.isBefore(currentEnd); date = date.plusDays(1)) {
                    buckets.add(new Bucket(date.toString(), date.format(DateTimeFormatter.ofPattern("d MMM")),
                            date, date.plusDays(1)));
                }
            } else if (granularity == Granularity.WEEKLY) {
                for (LocalDate start = currentStart; start.isBefore(currentEnd); start = start.plusDays(7)) {
                    LocalDate end = start.plusDays(7).isAfter(currentEnd) ? currentEnd : start.plusDays(7);
                    String label = start.format(DateTimeFormatter.ofPattern("d MMM")) + " - "
                            + end.minusDays(1).format(DateTimeFormatter.ofPattern("d MMM"));
                    buckets.add(new Bucket(start.toString(), label, start, end));
                }
            } else {
                YearMonth firstMonth = YearMonth.from(currentStart);
                YearMonth lastMonth = YearMonth.from(currentEnd.minusDays(1));
                for (YearMonth month = firstMonth; !month.isAfter(lastMonth); month = month.plusMonths(1)) {
                    LocalDate start = month.atDay(1).isBefore(currentStart) ? currentStart : month.atDay(1);
                    LocalDate end = month.plusMonths(1).atDay(1).isAfter(currentEnd)
                            ? currentEnd : month.plusMonths(1).atDay(1);
                    buckets.add(new Bucket(month.toString(), month.format(DateTimeFormatter.ofPattern("MMM yy")),
                            start, end));
                }
            }
            return new Period(currentStart, currentEnd, previousStart, previousEnd, buckets);
        }

        boolean containsCurrent(Instant instant, ZoneId zone) {
            return contains(instant, currentStart, currentEndExclusive, zone);
        }
        boolean containsPrevious(Instant instant, ZoneId zone) {
            return contains(instant, previousStart, previousEndExclusive, zone);
        }
        private static boolean contains(Instant instant, LocalDate start, LocalDate end, ZoneId zone) {
            if (instant == null) return false;
            LocalDate date = instant.atZone(zone).toLocalDate();
            return !date.isBefore(start) && date.isBefore(end);
        }
        Bucket bucketFor(Instant instant, ZoneId zone) {
            if (instant == null) return null;
            LocalDate date = instant.atZone(zone).toLocalDate();
            for (Bucket bucket : buckets) {
                if (!date.isBefore(bucket.start()) && date.isBefore(bucket.endExclusive())) return bucket;
            }
            return null;
        }
    }
}
