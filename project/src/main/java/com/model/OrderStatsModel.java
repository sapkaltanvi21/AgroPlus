package com.model;

import java.math.BigDecimal;

/** Values calculated from the current Firestore orders snapshot. */
public final class OrderStatsModel {
    private final int totalOrders;
    private final int pendingOrders;
    private final BigDecimal totalRevenue;
    private final BigDecimal monthlySales;

    public OrderStatsModel(int totalOrders, int pendingOrders,
            BigDecimal totalRevenue, BigDecimal monthlySales) {
        this.totalOrders = totalOrders;
        this.pendingOrders = pendingOrders;
        this.totalRevenue = totalRevenue;
        this.monthlySales = monthlySales;
    }

    public int getTotalOrders() { return totalOrders; }
    public int getPendingOrders() { return pendingOrders; }
    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public BigDecimal getMonthlySales() { return monthlySales; }
}
