package com.controller;

import com.dao.AdminDashboardDao;
import com.model.AdminDashboardData;

/** Loads aggregate data for the Admin Dashboard. */
public final class AdminDashboardController {
    private final AdminDashboardDao dao;

    public AdminDashboardController() {
        this(new AdminDashboardDao());
    }

    AdminDashboardController(AdminDashboardDao dao) {
        this.dao = dao;
    }

    public AdminDashboardData load() {
        return dao.load();
    }
}
