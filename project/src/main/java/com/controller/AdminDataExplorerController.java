package com.controller;

import java.util.List;
import com.dao.AdminDataExplorerDao;
import com.model.AdminDataRecord;

public final class AdminDataExplorerController {
    private final AdminDataExplorerDao dao = new AdminDataExplorerDao();
    public List<AdminDataRecord> loadRecords() { return dao.loadRecords(); }
}
