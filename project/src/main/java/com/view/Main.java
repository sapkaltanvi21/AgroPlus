package com.view;

import com.config.FirebaseConfig;

import javafx.application.Application;

public class Main {

    public static void main(String[] args) {
        try {
            FirebaseConfig.getFirebaseConfig();
        } catch (Exception e) {
            // Firebase-backed features can report their own connection errors.
            // Keep the JavaFX application available when credentials are missing.
            System.err.println("Firebase unavailable: " + e.getMessage());
        }
        System.out.println("KrushiNext");


        Application.launch(SplashScreen.class, args);

    }
}
