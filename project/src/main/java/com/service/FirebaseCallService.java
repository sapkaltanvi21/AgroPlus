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
import com.google.cloud.firestore.SetOptions;
import com.google.cloud.firestore.WriteBatch;
import com.model.CallModel;

/** Stores call invitations and lifecycle state. Jitsi handles WebRTC media/signalling. */
public class FirebaseCallService {
    public record NurseryContact(String id, String name, String email) { }
    public record ConsultationMessage(String id, String conversationId, String senderId,
            String senderName, String receiverId, String text, Date createdAt) { }
    public record ConsultationSummary(String conversationId, String farmerId,
            String farmerName, String lastMessage, Date updatedAt) { }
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
                .get().get(15, TimeUnit.SECONDS).getDocuments()) {
            Object roleValue = doc.get("role");
            String role = roleValue == null ? "" : String.valueOf(roleValue).trim();
            if (!role.toLowerCase(java.util.Locale.ROOT).contains("nursery")) continue;
            String name = doc.getString("nurseryName");
            if (name == null || name.isBlank()) name = doc.getString("name");
            String email = doc.getString("email");
            if (name == null || name.isBlank()) name = email;
            if (name == null || name.isBlank()) {
                name = "Nursery " + doc.getId().substring(0, Math.min(6, doc.getId().length()));
            }
            // Some existing profiles were written with an auto-generated Firestore
            // document ID. Route chat by the Firebase Auth UID stored in the profile,
            // which is the ID the nursery dashboard listens with.
            String nurseryUid = doc.getString("uid");
            if (nurseryUid == null || nurseryUid.isBlank()) nurseryUid = doc.getId();
            nurseries.add(new NurseryContact(nurseryUid,
                    name.trim(),
                    email == null ? "" : email));
        }
        nurseries.sort(Comparator.comparing(NurseryContact::name,
                String.CASE_INSENSITIVE_ORDER));
        return nurseries;
    }

    public ApiFuture<?> sendMessage(String conversationId, String senderId,
            String senderName, String receiverId, String text) {
        Date createdAt = new Date();
        Map<String, Object> data = new HashMap<>();
        data.put("messageId", UUID.randomUUID().toString());
        data.put("conversationId", conversationId);
        data.put("senderId", senderId);
        data.put("senderName", senderName);
        data.put("receiverId", receiverId);
        data.put("text", text);
        data.put("createdAt", createdAt);

        boolean senderIsNursery = "Nursery".equalsIgnoreCase(senderName == null ? "" : senderName);
        String farmerId = senderIsNursery ? receiverId : senderId;
        String nurseryId = senderIsNursery ? senderId : receiverId;
        Map<String, Object> summary = new HashMap<>();
        summary.put("conversationId", conversationId);
        summary.put("farmerId", farmerId);
        summary.put("nurseryId", nurseryId);
        summary.put("farmerName", "Farmer");
        summary.put("nurseryName", "Nursery");
        summary.put("lastMessage", text);
        summary.put("lastSenderId", senderId);
        summary.put("updatedAt", createdAt);

        WriteBatch batch = db.batch();
        batch.set(db.collection("consultation_messages").document(), data);
        batch.set(db.collection("consultation_conversations").document(conversationId),
                summary, SetOptions.merge());
        return batch.commit();
    }

    /** Returns one latest-message summary for each conversation involving a user. */
    public List<ConsultationSummary> findConsultationsForUser(String userId) throws Exception {
        Map<String, ConsultationSummary> conversations = new HashMap<>();
        collectConversationDocuments(userId, "farmerId", conversations);
        collectConversationDocuments(userId, "nurseryId", conversations);
        collectConsultations(userId, true, conversations);
        collectConsultations(userId, false, conversations);
        List<ConsultationSummary> result = new ArrayList<>(conversations.values());
        result.sort(Comparator.comparing((ConsultationSummary summary) ->
                summary.updatedAt() == null ? new Date(0) : summary.updatedAt()).reversed());
        return result;
    }

    private void collectConversationDocuments(String userId, String participantField,
            Map<String, ConsultationSummary> conversations) throws Exception {
        for (QueryDocumentSnapshot document : db.collection("consultation_conversations")
                .whereEqualTo(participantField, userId).get().get(15, TimeUnit.SECONDS).getDocuments()) {
            String conversationId = document.getString("conversationId");
            if (conversationId == null || conversationId.isBlank()) continue;
            Date updatedAt = document.getDate("updatedAt");
            String farmerId = document.getString("farmerId");
            if (farmerId == null || farmerId.isBlank()) continue;
            conversations.put(conversationId, new ConsultationSummary(conversationId, farmerId,
                    document.getString("farmerName"), document.getString("lastMessage"), updatedAt));
        }
    }

    private void collectConsultations(String userId, boolean sent,
            Map<String, ConsultationSummary> conversations) throws Exception {
        String field = sent ? "senderId" : "receiverId";
        for (QueryDocumentSnapshot document : db.collection("consultation_messages")
                .whereEqualTo(field, userId).get().get(15, TimeUnit.SECONDS).getDocuments()) {
            String conversationId = document.getString("conversationId");
            if (conversationId == null || conversationId.isBlank()) continue;
            String farmerId = sent ? document.getString("receiverId") : document.getString("senderId");
            if (farmerId == null || farmerId.isBlank()) continue;
            Date updatedAt = document.getDate("createdAt");
            ConsultationSummary current = conversations.get(conversationId);
            if (current != null && current.updatedAt() != null && updatedAt != null
                    && current.updatedAt().after(updatedAt)) continue;
            String inboundName = sent ? null : document.getString("senderName");
            String farmerName = inboundName != null && !inboundName.isBlank()
                    && !"Nursery".equals(inboundName) ? inboundName
                    : current == null ? "Farmer" : current.farmerName();
            if (farmerName == null || farmerName.isBlank() || "Nursery".equals(farmerName)) {
                farmerName = "Farmer";
            }
            conversations.put(conversationId, new ConsultationSummary(conversationId,
                    farmerId, farmerName, document.getString("text"), updatedAt));
        }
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
        if (receiverId == null || receiverId.isBlank()) {
            throw new IllegalArgumentException("A receiver ID is required for the consultation inbox.");
        }
        return db.collection("consultation_messages").whereEqualTo("receiverId", receiverId)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) { onError.accept(error); return; }
                    if (snapshots == null) return;
                    boolean firstSnapshot = initialSnapshot.getAndSet(false);
                    List<QueryDocumentSnapshot> addedDocuments = new ArrayList<>();
                    for (DocumentChange change : snapshots.getDocumentChanges()) {
                        if (change.getType() != DocumentChange.Type.ADDED) continue;
                        addedDocuments.add(change.getDocument());
                    }
                    if (firstSnapshot && !addedDocuments.isEmpty()) {
                        // The first snapshot may already contain the farmer's first
                        // message. Process the latest one so Nursery can open and reply
                        // even when the network finishes the initial snapshot late.
                        addedDocuments.sort(Comparator.comparing(document -> {
                            Date date = document.getDate("createdAt");
                            return date == null ? new Date(0) : date;
                        }));
                        addedDocuments = new ArrayList<>(List.of(
                                addedDocuments.get(addedDocuments.size() - 1)));
                    }
                    for (QueryDocumentSnapshot document : addedDocuments) {
                        Date createdAt = document.getDate("createdAt");
                        onMessage.accept(new ConsultationMessage(document.getId(),
                                document.getString("conversationId"), document.getString("senderId"),
                                document.getString("senderName"), document.getString("receiverId"),
                                document.getString("text"), createdAt));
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
