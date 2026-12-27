package com.model;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/** Read-only aggregates used by the administrator dashboard. */
public final class AdminDashboardData {
    private final Map<String, Long> roleCounts;
    private final int totalOrders;
    private final Integer pendingApprovals;
    private final Map<YearMonth, Long> monthlyRegistrations;
    private final Map<YearMonth, Long> monthlyOrders;
    private final List<Registration> recentRegistrations;

    public AdminDashboardData(Map<String, Long> roleCounts, int totalOrders,
            Integer pendingApprovals, Map<YearMonth, Long> monthlyRegistrations,
            Map<YearMonth, Long> monthlyOrders, List<Registration> recentRegistrations) {
        this.roleCounts = Map.copyOf(roleCounts);
        this.totalOrders = totalOrders;
        this.pendingApprovals = pendingApprovals;
        this.monthlyRegistrations = Map.copyOf(monthlyRegistrations);
        this.monthlyOrders = Map.copyOf(monthlyOrders);
        this.recentRegistrations = List.copyOf(recentRegistrations);
    }

    public Map<String, Long> getRoleCounts() { return roleCounts; }
    public int getTotalOrders() { return totalOrders; }
    public Integer getPendingApprovals() { return pendingApprovals; }
    public Map<YearMonth, Long> getMonthlyRegistrations() { return monthlyRegistrations; }
    public Map<YearMonth, Long> getMonthlyOrders() { return monthlyOrders; }
    public List<Registration> getRecentRegistrations() { return recentRegistrations; }

    public static final class Registration {
        private final String uid;
        private final String name;
        private final String role;
        private final String mobile;
        private final String registrationStatus;
        private final java.time.Instant registeredAt;

        public Registration(String uid, String name, String role, String mobile, String registrationStatus,
                java.time.Instant registeredAt) {
            this.uid = uid;
            this.name = name;
            this.role = role;
            this.mobile = mobile;
            this.registrationStatus = registrationStatus;
            this.registeredAt = registeredAt;
        }

        public String getUid() { return uid; }
        public String getName() { return name; }
        public String getRole() { return role; }
        public String getMobile() { return mobile; }
        public String getRegistrationStatus() { return registrationStatus; }
        public java.time.Instant getRegisteredAt() { return registeredAt; }
    }
}
