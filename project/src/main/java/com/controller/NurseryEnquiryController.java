package com.controller;

import java.util.List;
import java.util.function.Consumer;

import com.google.cloud.firestore.ListenerRegistration;
import com.model.NurseryEnquiryModel;
import com.service.NurseryEnquiryService;

/** Routes farmer enquiry creation and nursery-owner enquiry management. */
public class NurseryEnquiryController {
    private final NurseryEnquiryService service = new NurseryEnquiryService();

    public String submitForProduct(String productId, String buyerUid, String buyerName,
            String buyerEmail, String buyerMobile, int quantity, String message) {
        return service.submit(productId, buyerUid, buyerName,
                buyerEmail, buyerMobile, quantity, message);
    }

    public ListenerRegistration listenForNursery(String nurseryUid,
            Consumer<List<NurseryEnquiryModel>> onData, Consumer<Throwable> onFailure) {
        return service.listenForNursery(nurseryUid, onData, onFailure);
    }

    public void updateStatus(String nurseryUid, String enquiryId, String status) {
        service.updateStatus(nurseryUid, enquiryId, status);
    }
}
