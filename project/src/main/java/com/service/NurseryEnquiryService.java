package com.service;

import java.util.List;
import java.util.function.Consumer;

import com.dao.NurseryEnquiryDao;
import com.google.cloud.firestore.ListenerRegistration;
import com.model.NurseryEnquiryModel;

/** Business-facing enquiry operations shared by farmer and nursery controllers. */
public class NurseryEnquiryService {
    private final NurseryEnquiryDao dao = new NurseryEnquiryDao();

    public String submit(String productId, String buyerUid, String buyerName,
            String buyerEmail, String buyerMobile, int quantity, String message) {
        return dao.createForProduct(productId, buyerUid, buyerName,
                buyerEmail, buyerMobile, quantity, message);
    }

    public ListenerRegistration listenForNursery(String nurseryUid,
            Consumer<List<NurseryEnquiryModel>> onData, Consumer<Throwable> onFailure) {
        return dao.listenForNursery(nurseryUid, onData, onFailure);
    }

    public void updateStatus(String nurseryUid, String enquiryId, String status) {
        dao.updateStatus(nurseryUid, enquiryId, status);
    }
}
