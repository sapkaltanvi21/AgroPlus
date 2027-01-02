package com.config;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;

/** Initializes Firebase from an external service-account JSON file. */
public final class FirebaseConfig {
    private static final String CREDENTIALS_PROPERTY = "firebase.credentials.path";
    private static final String CREDENTIALS_ENVIRONMENT_VARIABLE = "GOOGLE_APPLICATION_CREDENTIALS";
    private static final List<String> FIREBASE_SCOPES = List.of("https://www.googleapis.com/auth/cloud-platform");

    private static Firestore firestore;

    private FirebaseConfig() {
    }

    /** Initializes the default Firebase app once and validates its credentials. */
    public static synchronized void getFirebaseConfig2() {
        FileInputStream serviceAccount;
        FirebaseOptions options;
        try {
            serviceAccount = new FileInputStream("src\\main\\resources\\krushinext.json");

            options = new FirebaseOptions.Builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();
            FirebaseApp.initializeApp(options);
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }

    // public static synchronized void getFirebaseConfig() {
    // if (hasDefaultApp()) {
    // return;
    // }

    // Path credentialsPath = resolveCredentialsPath();
    // ServiceAccountCredentials serviceAccount =
    // readServiceAccount(credentialsPath);
    // GoogleCredentials scopedCredentials =
    // serviceAccount.createScoped(FIREBASE_SCOPES);

    // try {
    // // Validate the key with Google's token endpoint before creating the app.
    // // This catches expired, revoked, malformed, or mismatched service-account
    // keys.
    // scopedCredentials.refreshAccessToken();
    // } catch (IOException e) {
    // throw new IllegalStateException(
    // "Firebase service-account JSON was read, but Google rejected its credentials.
    // "
    // + "Download a fresh, unmodified service-account key for project "
    // + serviceAccount.getProjectId() + " and update " + credentialsPath + ".",
    // e);
    // }

    // FirebaseOptions.Builder optionsBuilder = new FirebaseOptions.Builder()
    // .setCredentials(scopedCredentials);
    // if (serviceAccount.getProjectId() != null &&
    // !serviceAccount.getProjectId().isBlank()) {
    // optionsBuilder.setProjectId(serviceAccount.getProjectId());
    // }

    // try {
    // FirebaseApp.initializeApp(optionsBuilder.build());
    // } catch (RuntimeException e) {
    // throw new IllegalStateException("Firebase authentication succeeded, but the
    // default Firebase app "
    // + "could not be initialized for project " + serviceAccount.getProjectId() +
    // ".", e);
    // }
    // }

    /**
     * Returns the single Firestore client associated with the default Firebase app.
     */
    public static synchronized Firestore getFirestore1() {
        if (firestore == null) {
            try {
                firestore = FirestoreClient.getFirestore();
            } catch (RuntimeException e) {
                throw new IllegalStateException(
                        "Firebase authentication succeeded, but the Firestore client could not be initialized.", e);
            }
        }
        return firestore;
    }

    // private static Path resolveCredentialsPath() {
    // String configuredPath = System.getProperty(CREDENTIALS_PROPERTY);
    // if (configuredPath == null || configuredPath.isBlank()) {
    // configuredPath = System.getenv(CREDENTIALS_ENVIRONMENT_VARIABLE);
    // }

    // if (configuredPath == null || configuredPath.isBlank()) {
    // throw new IllegalStateException("Firebase service-account JSON path is not
    // configured. Set "
    // + CREDENTIALS_ENVIRONMENT_VARIABLE + " to the full path of the JSON file, or
    // start Java with "
    // + "-D" + CREDENTIALS_PROPERTY + "=<full-path>. Keep the file outside
    // src/main/resources.");
    // }

    // final Path path;
    // try {
    // path = Path.of(configuredPath).toAbsolutePath().normalize();
    // } catch (InvalidPathException e) {
    // throw new IllegalStateException("Firebase service-account path is invalid: "
    // + configuredPath, e);
    // }

    // if (!Files.exists(path)) {
    // throw new IllegalStateException("Firebase service-account JSON file does not
    // exist: " + path);
    // }
    // if (!Files.isRegularFile(path)) {
    // throw new IllegalStateException("Firebase service-account path is not a file:
    // " + path);
    // }
    // if (!Files.isReadable(path)) {
    // throw new IllegalStateException("Firebase service-account JSON file is not
    // readable: " + path);
    // }
    // return path;
    // }

    // private static ServiceAccountCredentials readServiceAccount(Path path) {
    // try (InputStream input = Files.newInputStream(path)) {
    // GoogleCredentials credentials = GoogleCredentials.fromStream(input);
    // if (!(credentials instanceof ServiceAccountCredentials serviceAccount)) {
    // throw new IllegalStateException("The JSON file is not a Google
    // service-account key: " + path);
    // }
    // if (serviceAccount.getProjectId() == null ||
    // serviceAccount.getProjectId().isBlank()) {
    // throw new IllegalStateException("The service-account JSON has no project_id:
    // " + path);
    // }
    // return serviceAccount;
    // } catch (IllegalStateException e) {
    // throw e;
    // } catch (IOException | RuntimeException e) {
    // throw new IllegalStateException("Could not read or parse Firebase
    // service-account JSON at " + path
    // + ". Check that it is the complete, valid Google service-account JSON file.",
    // e);
    // }
    // }

    // private static boolean hasDefaultApp() {
    // return FirebaseApp.getApps().stream()
    // .anyMatch(app -> FirebaseApp.DEFAULT_APP_NAME.equals(app.getName()));
    
// public class FirebaseConfig {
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
