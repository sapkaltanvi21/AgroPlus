package com.controller;

import java.util.UUID;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.BiConsumer;

import com.config.FirebaseConfig;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.ListenerRegistration;
import com.google.cloud.firestore.WriteResult;
import com.model.CallModel;
import com.service.FirebaseCallService;
import com.service.FirebaseCallService.NurseryContact;
import com.service.FirebaseCallService.ConsultationMessage;

/** Coordinates call invitations and state in Firestore. */
public class CallController {
    private final FirebaseCallService service;

    public CallController() {
        FirebaseConfig.getFirebaseConfig();
        service = new FirebaseCallService(FirebaseConfig.getFirestore());
    }

    public String startCall(String callerId, String receiverId, String callType,
            String roomName, BiConsumer<Boolean, Throwable> callback) {
        CallModel call = new CallModel();
        call.setCallId(UUID.randomUUID().toString());
        call.setCallerId(callerId);
        call.setReceiverId(receiverId);
        call.setCallType(callType);
        call.setRoomName(roomName);
        write(service.createCall(call), callback);
        return call.getCallId();
    }

    public List<NurseryContact> findNurseries() throws Exception {
        return service.findNurseries();
    }

    public void sendMessage(String conversationId, String senderId, String senderName,
            String receiverId, String text, BiConsumer<Boolean, Throwable> callback) {
        write(service.sendMessage(conversationId, senderId, senderName, receiverId, text), callback);
    }

    public ListenerRegistration listenToConversation(String conversationId,
            Consumer<List<ConsultationMessage>> onMessages, Consumer<Throwable> onError) {
        return service.listenToConversation(conversationId, onMessages, onError);
    }

    public ListenerRegistration listenForMessagesTo(String receiverId,
            Consumer<ConsultationMessage> onMessage, Consumer<Throwable> onError) {
        return service.listenForMessagesTo(receiverId, onMessage, onError);
    }

    public void acceptCall(String callId, BiConsumer<Boolean, Throwable> callback) {
        update(callId, "ACCEPTED", callback);
    }

    public void rejectCall(String callId, BiConsumer<Boolean, Throwable> callback) {
        update(callId, "REJECTED", callback);
    }

    public void endCall(String callId, BiConsumer<Boolean, Throwable> callback) {
        update(callId, "ENDED", callback);
    }

    public ListenerRegistration listenToCall(String callId, BiConsumer<CallModel, Throwable> callback) {
        return service.listenToCall(callId, call -> callback.accept(call, null),
                error -> callback.accept(null, error));
    }

    public ListenerRegistration listenForIncomingCalls(String receiverId,
            BiConsumer<CallModel, Throwable> callback) {
        return service.listenForIncomingCalls(receiverId, call -> callback.accept(call, null),
                error -> callback.accept(null, error));
    }

    private void update(String callId, String status, BiConsumer<Boolean, Throwable> callback) {
        write(service.updateCallStatus(callId, status), callback);
    }

    private void write(ApiFuture<WriteResult> future, BiConsumer<Boolean, Throwable> callback) {
        future.addListener(() -> {
            try {
                future.get();
                callback.accept(true, null);
            } catch (Exception error) {
                callback.accept(false, error);
            }
        }, Runnable::run);
    }
}
