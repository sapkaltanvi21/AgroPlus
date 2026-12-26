package com.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.List;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;

public final class FirebaseConfig {
    private static final String DEFAULT_KEY_NAME =
            "krushinext-15d2c-firebase-adminsdk-fbsvc-5312dd0203.json";
    private static volatile boolean initialized;

    private FirebaseConfig() {}

    public static synchronized boolean getFirebaseConfig() {
        if (!FirebaseApp.getApps().isEmpty()) {
            initialized = true;
            return true;
        }

        try (InputStream serviceAccount = openServiceAccount()) {
            if (serviceAccount == null) {
                System.err.println("Firebase is not configured. Set FIREBASE_SERVICE_ACCOUNT to the service-account JSON path.");
                return false;
            }

            FirebaseOptions options = new FirebaseOptions.Builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();
            FirebaseApp.initializeApp(options);
            initialized = true;
            System.out.println("Connected to Firebase successfully");
            return true;
        } catch (Exception e) {
            System.err.println("Could not initialize Firebase: " + e.getMessage());
            return false;
        }
    }

    private static InputStream openServiceAccount() throws IOException {
        String configuredPath = System.getenv("FIREBASE_SERVICE_ACCOUNT");
        if (configuredPath != null && !configuredPath.isBlank()) {
            File file = Path.of(configuredPath).toFile();
            if (!file.isFile()) {
                throw new IOException("FIREBASE_SERVICE_ACCOUNT does not point to a file: " + file.getAbsolutePath());
            }
            return new FileInputStream(file);
        }

        InputStream bundled = FirebaseConfig.class.getClassLoader()
                .getResourceAsStream(DEFAULT_KEY_NAME);
        if (bundled != null) return bundled;

        List<Path> candidates = List.of(
                Path.of("src", "main", "resources", DEFAULT_KEY_NAME),
                Path.of("project", "src", "main", "resources", DEFAULT_KEY_NAME));
        for (Path candidate : candidates) {
            if (candidate.toFile().isFile()) return new FileInputStream(candidate.toFile());
        }
        return null;
    }

    public static Firestore getFirestore() {
        if (!initialized && !getFirebaseConfig()) {
            throw new IllegalStateException(
                    "Firebase is unavailable. Configure FIREBASE_SERVICE_ACCOUNT with your Firebase service-account JSON file.");
        }
        return FirestoreClient.getFirestore();
    }
}
