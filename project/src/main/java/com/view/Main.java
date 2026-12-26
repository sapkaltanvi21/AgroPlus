package com.view;

import com.config.FirebaseConfig;

import javafx.application.Application;

public class Main {

    public static void main(String[] args) {
        try {
            FirebaseConfig.getFirebaseConfig();
        } catch (Exception e) {
            System.err.println("Not connected to Firebase: " + e.getMessage());
            return;
        }
        System.out.println("KrushiNext");


        Application.launch(SplashScreen.class, args);

    }
}
