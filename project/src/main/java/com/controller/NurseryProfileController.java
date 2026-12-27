package com.controller;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.ListenerRegistration;
import com.google.firebase.cloud.FirestoreClient;

/** Reads and updates the existing users/{nurseryUid} registration document. */
public final class NurseryProfileController {
    private final DocumentReference profileReference;
    private final ExecutorService writes = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "nursery-profile-writes");
        thread.setDaemon(true);
        return thread;
    });

    public NurseryProfileController(String nurseryUid) {
        if (nurseryUid == null || nurseryUid.isBlank()) {
            throw new IllegalArgumentException("A logged-in nursery UID is required.");
        }
        Firestore firestore = FirestoreClient.getFirestore();
        profileReference = firestore.collection("users").document(nurseryUid);
    }

    public ListenerRegistration listen(BiConsumer<DocumentSnapshot, Throwable> listener) {
        return profileReference.addSnapshotListener((snapshot, error) ->
                listener.accept(snapshot, error));
    }

    public void update(Map<String, Object> changes, Consumer<Throwable> completion) {
        writes.execute(() -> {
            Throwable failure = null;
            try {
                profileReference.update(changes).get();
            } catch (Exception error) {
                failure = error;
            }
            completion.accept(failure);
        });
    }

    public void close() {
        writes.shutdownNow();
    }
}
