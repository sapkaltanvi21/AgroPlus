package com.controller;

import java.util.List;
import com.dao.AdminCropProgressDao;
import com.model.AdminCropRecordModel;

public final class AdminCropProgressController {
    private final AdminCropProgressDao dao = new AdminCropProgressDao();
    public List<AdminCropRecordModel> getCropRecords() { return dao.getCropRecords(); }
}
