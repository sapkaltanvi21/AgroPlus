package com.service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentChange;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.ListenerRegistration;
import com.google.cloud.firestore.WriteResult;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.model.CallModel;

/** Stores call invitations and lifecycle state. Jitsi handles WebRTC media/signalling. */
public class FirebaseCallService {
    public record NurseryContact(String id, String name, String email) { }
    public record ConsultationMessage(String id, String conversationId, String senderId,
            String senderName, String receiverId, String text, Date createdAt) { }
    private final Firestore db;

    public FirebaseCallService(Firestore db) {
        if (db == null) throw new IllegalArgumentException("Firestore is required");
        this.db = db;
    }

    public ApiFuture<WriteResult> createCall(CallModel call) {
        DocumentReference ref = db.collection("calls").document(call.getCallId());
        call.setCreatedAt(new Date());
        call.setStatus("RINGING");
        Map<String, Object> data = new HashMap<>();
        data.put("callId", call.getCallId());
        data.put("callerId", call.getCallerId());
        data.put("receiverId", call.getReceiverId());
        data.put("callType", call.getCallType());
        data.put("roomName", call.getRoomName());
        data.put("status", call.getStatus());
        data.put("createdAt", call.getCreatedAt());
        return ref.set(data);
    }

    public ApiFuture<WriteResult> updateCallStatus(String callId, String status) {
        return db.collection("calls").document(callId).update("status", status);
    }

    public List<NurseryContact> findNurseries() throws Exception {
        List<NurseryContact> nurseries = new ArrayList<>();
        for (QueryDocumentSnapshot doc : db.collection("users")
                .whereEqualTo("role", "nursery").get().get(15, TimeUnit.SECONDS).getDocuments()) {
            String name = doc.getString("nurseryName");
            if (name == null || name.isBlank()) name = doc.getString("name");
            String email = doc.getString("email");
            nurseries.add(new NurseryContact(doc.getId(),
                    name == null || name.isBlank() ? "Nursery" : name,
                    email == null ? "" : email));
        }
        return nurseries;
    }

    public ApiFuture<WriteResult> sendMessage(String conversationId, String senderId,
            String senderName, String receiverId, String text) {
        Map<String, Object> data = new HashMap<>();
        data.put("messageId", UUID.randomUUID().toString());
        data.put("conversationId", conversationId);
        data.put("senderId", senderId);
        data.put("senderName", senderName);
        data.put("receiverId", receiverId);
        data.put("text", text);
        data.put("createdAt", new Date());
        return db.collection("consultation_messages").document().set(data);
    }

    public ListenerRegistration listenToConversation(String conversationId,
            Consumer<List<ConsultationMessage>> onMessages, Consumer<Throwable> onError) {
        return db.collection("consultation_messages")
                .whereEqualTo("conversationId", conversationId)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) { onError.accept(error); return; }
                    if (snapshots == null) return;
                    List<ConsultationMessage> messages = new ArrayList<>();
                    for (QueryDocumentSnapshot document : snapshots.getDocuments()) {
                        Date createdAt = document.getDate("createdAt");
                        messages.add(new ConsultationMessage(document.getId(), conversationId,
                                document.getString("senderId"), document.getString("senderName"),
                                document.getString("receiverId"), document.getString("text"), createdAt));
                    }
                    messages.sort(Comparator.comparing(message -> message.createdAt() == null
                            ? new Date(0) : message.createdAt()));
                    onMessages.accept(messages);
                });
    }

    public ListenerRegistration listenForMessagesTo(String receiverId,
            Consumer<ConsultationMessage> onMessage, Consumer<Throwable> onError) {
        AtomicBoolean initialSnapshot = new AtomicBoolean(true);
        return db.collection("consultation_messages").whereEqualTo("receiverId", receiverId)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) { onError.accept(error); return; }
                    if (snapshots == null) return;
                    if (initialSnapshot.getAndSet(false)) return;
                    for (DocumentChange change : snapshots.getDocumentChanges()) {
                        if (change.getType() != DocumentChange.Type.ADDED) continue;
                        QueryDocumentSnapshot document = change.getDocument();
                        onMessage.accept(new ConsultationMessage(document.getId(),
                                document.getString("conversationId"), document.getString("senderId"),
                                document.getString("senderName"), document.getString("receiverId"),
                                document.getString("text"), document.getDate("createdAt")));
                    }
                });
    }

    public ListenerRegistration listenToCall(String callId,
            Consumer<CallModel> onUpdate, Consumer<Throwable> onError) {
        return db.collection("calls").document(callId).addSnapshotListener((snapshot, error) -> {
            if (error != null) { onError.accept(error); return; }
            if (snapshot != null && snapshot.exists()) onUpdate.accept(toCall(snapshot));
        });
    }

    public ListenerRegistration listenForIncomingCalls(String receiverId,
            Consumer<CallModel> onIncoming, Consumer<Throwable> onError) {
        return db.collection("calls").whereEqualTo("receiverId", receiverId)
                .whereEqualTo("status", "RINGING").addSnapshotListener((snapshots, error) -> {
                    if (error != null) { onError.accept(error); return; }
                    if (snapshots == null) return;
                    for (DocumentChange change : snapshots.getDocumentChanges()) {
                        if (change.getType() == DocumentChange.Type.ADDED) {
                            onIncoming.accept(toCall(change.getDocument()));
                        }
                    }
                });
    }

    private CallModel toCall(DocumentSnapshot snapshot) {
        CallModel call = snapshot.toObject(CallModel.class);
        if (call != null && call.getCallId() == null) call.setCallId(snapshot.getId());
        return call;
    }
}
