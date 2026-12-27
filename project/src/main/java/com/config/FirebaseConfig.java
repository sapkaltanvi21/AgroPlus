package com.config;
import java.io.FileInputStream;

import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;

public class FirebaseConfig {
    // static {
    //     getFirebaseConfig();
    // }
    // public static void getFirebaseConfig(){
    //     try{
    //         FileInputStream serviceAccount =
    //         new FileInputStream("project/src/main/resources/krushinext-15d2c-firebase-adminsdk-fbsvc-5312dd0203.json");
    //         FirebaseOptions options = new FirebaseOptions.Builder()
    //         .setCredentials(GoogleCredentials.fromStream(serviceAccount))
    //         .build();
    //         FirebaseApp.initializeApp(options);
    //         System.out.println("Connected Firebase Succesfully");
    //     }
    //     catch(Exception e){
    //         System.out.println("Not connected Firebase Succesfully");
    //         e.printStackTrace();
    //     }
    // }
    // public static Firestore getFirestore(){
    //     return FirestoreClient.getFirestore();
    // }
        

    public static synchronized void getFirebaseConfig() {
        if (!FirebaseApp.getApps().isEmpty()) {
            return;
        }

        String credentialPath = System.getenv("GOOGLE_APPLICATION_CREDENTIALS");
        try (InputStream serviceAccount = openCredentials(credentialPath)) {
            FirebaseOptions options = new FirebaseOptions.Builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();
            FirebaseApp.initializeApp(options);
            System.out.println("Connected Firebase Successfully");
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Firebase initialization failed. Set GOOGLE_APPLICATION_CREDENTIALS "
                            + "to the service-account JSON path or provide backend.json in the classpath.",
                    e);
        }
    }

    private static InputStream openCredentials(String credentialPath) throws Exception {
        if (credentialPath != null && !credentialPath.isBlank()) {
            Path path = Path.of(credentialPath);
            if (!Files.isRegularFile(path)) {
                throw new IllegalStateException("Firebase credential file was not found: " + path);
            }
            return new FileInputStream(path.toFile());
        }

        InputStream classpathCredentials = FirebaseConfig.class.getClassLoader()
                .getResourceAsStream("backend.json");
        if (classpathCredentials != null) {
            return classpathCredentials;
        }

        Path localCredentials = Path.of("project", "src", "main", "resources", "backend.json");
        if (Files.isRegularFile(localCredentials)) {
            return new FileInputStream(localCredentials.toFile());
        }

        throw new IllegalStateException("Firebase service-account JSON was not found.");
    }

    public static Firestore getFirestore() {
        return FirestoreClient.getFirestore();
    }
}
