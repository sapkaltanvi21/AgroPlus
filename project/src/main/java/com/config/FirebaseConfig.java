package com.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;

public class FirebaseConfig {
    private static final String SERVICE_ACCOUNT_RESOURCE = "./krushinext.json";

    public static synchronized void getFirebaseConfig() {
        if (hasDefaultApp()) {
            return;
        }

        try (InputStream serviceAccount = openServiceAccount()) {
            if (serviceAccount == null) {
                throw new IllegalStateException("Firebase service account credentials were not found. Add "
                        + "krushinext.json to src/main/resources or set GOOGLE_APPLICATION_CREDENTIALS.");
            }

            GoogleCredentials credentials = GoogleCredentials.fromStream(serviceAccount);
            if (credentials.createScopedRequired()) {
                credentials = credentials.createScoped(
                        List.of("https://www.googleapis.com/auth/cloud-platform"));
            }
            // Fail at startup with the actual credential error instead of leaving
            // Firestore snapshot listeners pending and the dashboard on "Loading".
            credentials.refreshAccessToken();
            FirebaseOptions.Builder optionsBuilder = new FirebaseOptions.Builder()
                    .setCredentials(credentials);
            if (credentials instanceof ServiceAccountCredentials serviceAccountCredentials
                    && serviceAccountCredentials.getProjectId() != null) {
                optionsBuilder.setProjectId(serviceAccountCredentials.getProjectId());
            }
            FirebaseOptions options = optionsBuilder.build();
            FirebaseApp.initializeApp(options);
            System.out.println("Connected Firebase Successfully");
        } catch (IOException e) {
            throw new IllegalStateException("Could not load Firebase service account credentials", e);
        }
    }

    private static InputStream openServiceAccount() throws IOException {
        String credentialsPath = System.getProperty("firebase.credentials.path");
        if (credentialsPath == null || credentialsPath.isBlank()) {
            credentialsPath = System.getenv("GOOGLE_APPLICATION_CREDENTIALS");
        }
        if (credentialsPath != null && !credentialsPath.isBlank()) {
            return Files.newInputStream(Path.of(credentialsPath));
        }

        InputStream classpathResource = FirebaseConfig.class.getResourceAsStream(SERVICE_ACCOUNT_RESOURCE);
        if (classpathResource != null) {
            return classpathResource;
        }

        Path developmentPath = Path.of("src", "main", "resources", "krushinext.json");
        return Files.exists(developmentPath) ? Files.newInputStream(developmentPath) : null;
    }

    public static Firestore getFirestore() {
        if (!hasDefaultApp()) {
            getFirebaseConfig();
        }
        return FirestoreClient.getFirestore();
    }

    private static boolean hasDefaultApp() {
        return FirebaseApp.getApps().stream()
                .anyMatch(app -> FirebaseApp.DEFAULT_APP_NAME.equals(app.getName()));
    }
}
