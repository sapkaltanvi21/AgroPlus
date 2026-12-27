package com.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;

public class FirebaseConfig {
    // public static synchronized void getFirebaseConfig() {
    //     if (!FirebaseApp.getApps().isEmpty()) {
    //         return;
    //     }

    //     String credentialPath = System.getenv("GOOGLE_APPLICATION_CREDENTIALS");
    //     try (InputStream serviceAccount = openCredentials(credentialPath)) {
    //         FirebaseOptions options = new FirebaseOptions.Builder()
    //                 .setCredentials(GoogleCredentials.fromStream(serviceAccount))
    //                 .build();
    //         FirebaseApp.initializeApp(options);
    //         System.out.println("Connected Firebase Successfully");
    //     } catch (Exception e) {
    //         throw new IllegalStateException(
    //                 "Firebase initialization failed. Set GOOGLE_APPLICATION_CREDENTIALS "
    //                         + "to the service-account JSON path or provide backend.json in the classpath.",
    //                 e);
    //     }
    // }

    public static synchronized void getFirebaseConfig() {
        
        FileInputStream serviceAccount;
        FirebaseOptions options;
        try {
            serviceAccount = new FileInputStream("src\\main\\resources\\krushinext.json");

        
            options = new FirebaseOptions.Builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();
            FirebaseApp.initializeApp(options);
            System.out.println("Connected Firebase Successfully");
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }

    // private static InputStream openCredentials(String credentialPath) throws Exception {
    //     if (credentialPath != null && !credentialPath.isBlank()) {
    //         Path path = Path.of(credentialPath);
    //         if (!Files.isRegularFile(path)) {
    //             throw new IllegalStateException("Firebase credential file was not found: " + path);
    //         }
    //         return new FileInputStream(path.toFile());
    //     }

    //     InputStream classpathCredentials = FirebaseConfig.class.getClassLoader()
    //             .getResourceAsStream("krushinext.json");
    //     if (classpathCredentials != null) {
    //         return classpathCredentials;
    //     }

    //     String serviceAccountFile = "krushinext-15d2c-firebase-adminsdk-fbsvc-5312dd0203.json";
    //     classpathCredentials = FirebaseConfig.class.getClassLoader()
    //             .getResourceAsStream(serviceAccountFile);
    //     if (classpathCredentials != null) {
    //         return classpathCredentials;
    //     }

    //     Path localCredentials = Path.of("project", "src", "main", "resources", "krushinext.json");
    //     if (Files.isRegularFile(localCredentials)) {
    //         return new FileInputStream(localCredentials.toFile());
    //     }

    //     localCredentials = Path.of("project", "src", "main", "resources", serviceAccountFile);
    //     if (Files.isRegularFile(localCredentials)) {
    //         return new FileInputStream(localCredentials.toFile());
    //     }

    //     throw new IllegalStateException("Firebase service-account JSON was not found.");
    // }

    public static Firestore getFirestore() {
        return FirestoreClient.getFirestore();
    }
}
