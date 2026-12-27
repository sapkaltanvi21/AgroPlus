package com.dao;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.config.FirebaseConfig;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.model.AdminDashboardData;
import com.model.UserModel;

/** Reads existing Firestore collections to supply real administrator dashboard data. */
public final class AdminDashboardDao {
    private final Firestore db;
    private final UserDao userDao;

    public AdminDashboardDao() {
        this(FirebaseConfig.getFirestore(), new UserDao());
    }

    AdminDashboardDao(Firestore db, UserDao userDao) {
        this.db = db;
        this.userDao = userDao;
    }

    public AdminDashboardData load() {
        try {
            List<UserModel> users = userDao.getAllUsers();
            Map<String, Long> roles = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
            Map<YearMonth, Long> registrations = new TreeMap<>();
            Map<YearMonth, Long> ordersByMonth = new TreeMap<>();
            List<AdminDashboardData.Registration> recent = new ArrayList<>();
            int pendingApprovals = 0;
            int recordsWithStatus = 0;

            for (UserModel user : users) {
                String role = clean(user.getRole());
                roles.merge(role.isEmpty() ? "Unknown" : role, 1L, Long::sum);
                String status = clean(user.getAccountStatus());
                if (!status.isEmpty()) {
                    recordsWithStatus++;
                    if ("Pending".equalsIgnoreCase(status)) pendingApprovals++;
                }

                Instant registeredAt = parseInstant(user.getRegistrationDate());
                if (registeredAt != null) {
                    registrations.merge(toMonth(registeredAt), 1L, Long::sum);
                    String normalizedRole = displayRole(role);
                    if (normalizedRole != null) {
                        recent.add(new AdminDashboardData.Registration(
                                user.getUid(),
                                display(user.getName()),
                                normalizedRole,
                                display(user.getMobile()),
                                        display(status),
                                registeredAt));
                    }
                }
            }

            List<QueryDocumentSnapshot> orderDocuments = db.collection("orders").limit(501).get().get().getDocuments();
            for (QueryDocumentSnapshot order : orderDocuments) {
                Instant createdAt = parseInstant(order.get("createdAt"));
                if (createdAt != null) ordersByMonth.merge(toMonth(createdAt), 1L, Long::sum);
            }

            recent.sort(Comparator.comparing(AdminDashboardData.Registration::getRegisteredAt).reversed());
            return new AdminDashboardData(roles, orderDocuments.size(),
                    recordsWithStatus == 0 ? null : pendingApprovals,
                    registrations, ordersByMonth, recent);
        } catch (Exception error) {
            throw new IllegalStateException("Could not load administrator dashboard data from Firestore.", error);
        }
    }

    private static Instant parseInstant(Object value) {
        if (value instanceof Timestamp) return ((Timestamp) value).toDate().toInstant();
        if (value instanceof Date) return ((Date) value).toInstant();
        if (value instanceof String) {
            String text = ((String) value).trim();
            if (text.isEmpty()) return null;
            try {
                return Instant.parse(text);
            } catch (DateTimeParseException ignored) {
                try {
                    return LocalDate.parse(text).atStartOfDay(ZoneId.systemDefault()).toInstant();
                } catch (DateTimeParseException invalidDate) {
                    return null;
                }
            }
        }
        return null;
    }

    private static YearMonth toMonth(Instant value) {
        return YearMonth.from(value.atZone(ZoneId.systemDefault()));
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private static String display(String value) {
        String clean = clean(value);
        return clean.isEmpty() ? "Not provided" : clean;
    }

    private static String displayRole(String role) {
        if ("farmer".equalsIgnoreCase(role)) return "Farmer";
        if ("nursery".equalsIgnoreCase(role)) return "Nursery";
        if ("delivery".equalsIgnoreCase(role)) return "Delivery Partner";
        return null;
    }
}
