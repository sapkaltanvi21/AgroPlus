package com.controller;

public class TestFirebase {

    public static void main(String[] args) {

        AuthController auth = new AuthController();

        boolean registered = auth.signUp(
            "test@example.com",
            "Test@12345"
        );

        if (registered) {
            System.out.println("Registration Successful!");
        } else {
            System.out.println(auth.getErrorMessage());
        }

        boolean loggedIn = auth.signIn(
            "test@example.com",
            "Test@12345"
        );

        if (loggedIn) {
            System.out.println("Login Successful!");
        } else {
            System.out.println(auth.getErrorMessage());
        }
    }
}
