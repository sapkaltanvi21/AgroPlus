package com.config;
import java.io.FileInputStream;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;

public class FirebaseConfig {
    // static {
    //     getFirebaseConfig();
    // }
    public static void getFirebaseConfig(){
        try{
            FileInputStream serviceAccount =
            new FileInputStream("project/src/main/resources/krushinext-15d2c-firebase-adminsdk-fbsvc-5312dd0203.json");
            FirebaseOptions options = new FirebaseOptions.Builder()
            .setCredentials(GoogleCredentials.fromStream(serviceAccount))
            .build();
            FirebaseApp.initializeApp(options);
            System.out.println("Connected Firebase Succesfully");
        }
        catch(Exception e){
            System.out.println("Not connected Firebase Succesfully");
            e.printStackTrace();
        }
    }
    public static Firestore getFirestore(){
        return FirestoreClient.getFirestore();
    }
    
    
}