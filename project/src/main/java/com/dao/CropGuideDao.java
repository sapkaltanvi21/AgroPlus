package com.dao;

import java.util.ArrayList;
import java.util.List;

import com.config.FirebaseConfig;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QuerySnapshot;
import com.model.CropGuideModel;

public class CropGuideDao {

    private static final String COLLECTION = "crop_guides";
    private final Firestore db = FirebaseConfig.getFirestore();

    public void save(CropGuideModel guide) {
        try {
            if (guide.getId() != null && !guide.getId().isBlank()) {
                db.collection(COLLECTION).document(guide.getId()).set(guide).get();
                return;
            }
            DocumentReference document = db.collection(COLLECTION).document();
            guide.setId(document.getId());
            document.set(guide).get();
        } catch (Exception e) {
            throw new IllegalStateException("Could not save crop guide.", e);
        }
    }

    public List<CropGuideModel> getAll() {
        try {
            ApiFuture<QuerySnapshot> future = db.collection(COLLECTION).get();
            List<CropGuideModel> guides = new ArrayList<>();
            for (DocumentSnapshot document : future.get().getDocuments()) {
                CropGuideModel guide = document.toObject(CropGuideModel.class);
                if (guide != null) {
                    if (guide.getId() == null || guide.getId().isBlank()) {
                        guide.setId(document.getId());
                    }
                    guides.add(guide);
                }
            }
            return guides;
        } catch (Exception e) {
            throw new IllegalStateException("Could not load crop guides.", e);
        }
    }

    public List<CropGuideModel> getVerified() {
        List<CropGuideModel> guides = new ArrayList<>();
        for (CropGuideModel guide : getAll()) {
            if (guide.isVerified()) {
                guides.add(guide);
            }
        }
        return guides;
    }
}
