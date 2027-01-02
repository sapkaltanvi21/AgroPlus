package com.controller;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.json.JSONObject;

public class AuthController {

    // ==========================================
    // FIREBASE CONFIGURATION
    // ==========================================

    private static final String API_KEY =
            "AIzaSyCB9emRIMOGGHtwOo_jxzl82yh9NFFcC00";

    private static final String PROJECT_ID =
            "krushinext-15d2c";

    private static final String SIGN_UP_URL =
            "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=";

    private static final String SIGN_IN_URL =
            "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=";

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .build();

    // ==========================================
    // USER SESSION VARIABLES
    // ==========================================

    private String idToken;
    private String localId;
    private String userEmail;
    private String userName;
    private String authDisplayName;
    private String errorMessage;
    private String userRole;

    // ==========================================
    // SIGN UP
    // ==========================================

    public boolean signUp(String email, String password) {

        try {

            clearSession();

            JSONObject payload = new JSONObject();

            payload.put("email", email.trim());
            payload.put("password", password);
            payload.put("returnSecureToken", true);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SIGN_UP_URL + API_KEY))
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(
                            payload.toString()))
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString());

            JSONObject result = new JSONObject(response.body());

            System.out.println("SIGN UP STATUS: " + response.statusCode());
            System.out.println("SIGN UP RESPONSE: " + response.body());

            if (response.statusCode() == 200) {

                idToken = result.getString("idToken");
                localId = result.getString("localId");
                userEmail = result.getString("email");
                authDisplayName = result.optString("displayName", "").trim();

                errorMessage = null;

                return true;
            }

            setFirebaseError(result);

            return false;

        } catch (Exception e) {

            e.printStackTrace();

            errorMessage = "Unable to register: " + e.getMessage();

            return false;
        }
    }

    // ==========================================
    // SIGN IN
    // ==========================================

    public boolean signIn(String email, String password) {

        try {

            clearSession();

            JSONObject payload = new JSONObject();

            payload.put("email", email.trim());
            payload.put("password", password);
            payload.put("returnSecureToken", true);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(SIGN_IN_URL + API_KEY))
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(
                            payload.toString()))
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString());

            JSONObject result = new JSONObject(response.body());

            if (response.statusCode() == 200) {

                idToken = result.getString("idToken");
                localId = result.getString("localId");
                userEmail = result.getString("email");

                errorMessage = null;

                return true;
            }

            setFirebaseError(result);

            return false;

        } catch (java.net.http.HttpTimeoutException e) {
            errorMessage = "Firebase login timed out. Check your internet connection and try again.";
            return false;
        } catch (java.io.IOException e) {
            errorMessage = "Could not connect to Firebase Authentication. Check your internet connection and try again.";
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            errorMessage = "Firebase login was interrupted. Please try again.";
            return false;
        } catch (Exception e) {
            errorMessage = "Firebase login could not process the response ("
                    + e.getClass().getSimpleName() + "). Please try again.";
            return false;
        }
    }

    // ==========================================
    // SAVE COMMON USER PROFILE
    // FARMER / ADMIN / DELIVERY / NURSERY
    // ==========================================

    public boolean saveUserProfile(
            String name,
            String mobile,
            String email,
            String role) {

        return saveProfile(
                name,
                mobile,
                email,
                role,
                null
        );
    }

    // ==========================================
    // SAVE NURSERY PROFILE
    // ==========================================

    public boolean saveNurseryProfile(
            String ownerName,
            String nurseryName,
            String mobile,
            String email) {

        return saveProfile(
                ownerName,
                mobile,
                email,
                "nursery",
                nurseryName
        );
    }

    // ==========================================
    // COMMON FIRESTORE PROFILE SAVING
    // ==========================================

    private boolean saveProfile(
            String name,
            String mobile,
            String email,
            String role,
            String nurseryName) {

        try {

            if (idToken == null || localId == null) {

                errorMessage = "Please register or login first.";

                return false;
            }

            if (!isValidRole(role)) {

                errorMessage = "Invalid user role.";

                return false;
            }

            JSONObject fields = new JSONObject();

            fields.put(
                    "name",
                    new JSONObject().put("stringValue", name)
            );

            fields.put(
                    "mobile",
                    new JSONObject().put("stringValue", mobile)
            );

            fields.put(
                    "email",
                    new JSONObject().put("stringValue", email)
            );

            fields.put(
                    "role",
                    new JSONObject().put(
                            "stringValue",
                            role.toLowerCase()
                    )
            );

            fields.put(
                    "uid",
                    new JSONObject().put("stringValue", localId)
            );

            // SAVE NURSERY NAME SEPARATELY

            if (nurseryName != null && !nurseryName.isBlank()) {

                fields.put(
                        "nurseryName",
                        new JSONObject().put(
                                "stringValue",
                                nurseryName
                        )
                );
            }

            JSONObject document = new JSONObject();

            document.put("fields", fields);

            String url =
                    "https://firestore.googleapis.com/v1/projects/"
                    + PROJECT_ID
                    + "/databases/(default)/documents/users/"
                    + URLEncoder.encode(
                            localId,
                            StandardCharsets.UTF_8
                    );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + idToken)
                    .method(
                            "PATCH",
                            HttpRequest.BodyPublishers.ofString(
                                    document.toString()
                            )
                    )
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() == 200) {

                errorMessage = null;

                return true;
            }

            JSONObject result = new JSONObject(response.body());

            setFirebaseError(result);

            return false;

        } catch (Exception e) {

            e.printStackTrace();

            errorMessage = "Unable to save profile: " + e.getMessage();

            return false;
        }
    }

    // ==========================================
    // GET USER ROLE FROM FIRESTORE
    // ==========================================

    public String getUserRole() {

        try {

            if (idToken == null || localId == null) {

                errorMessage = "Please login first.";

                return null;
            }

            String url =
                    "https://firestore.googleapis.com/v1/projects/"
                    + PROJECT_ID
                    + "/databases/(default)/documents/users/"
                    + URLEncoder.encode(
                            localId,
                            StandardCharsets.UTF_8
                    );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(30))
                    .header("Authorization", "Bearer " + idToken)
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() == 200) {

                JSONObject result = new JSONObject(response.body());

                JSONObject fields = result.optJSONObject("fields");

                if (fields != null) {

                    userName = findUserName(fields);

                    JSONObject roleField =
                            fields.optJSONObject("role");

                    if (roleField != null) {

                        userRole = roleField.optString(
                                "stringValue",
                                ""
                        );

                        if (!userRole.isEmpty()) {

                            errorMessage = null;

                            return userRole;
                        }
                    }
                }

                errorMessage = "User role not found.";

                return null;
            }

            JSONObject result = new JSONObject(response.body());

            setFirebaseError(result);

            return null;

        } catch (Exception e) {

            errorMessage = "Unable to retrieve user role.";

            return null;
        }
    }

    // ==========================================
    // VERIFY USER ROLE
    // ==========================================

    public boolean verifyUserRole(String expectedRole) {

        String actualRole = getUserRole();

        if (actualRole == null) {

            return false;
        }

        if (actualRole.equalsIgnoreCase(expectedRole)) {

            return true;
        }

        errorMessage =
                "You are not authorized to access this account.";

        return false;
    }

    // ==========================================
    // VALIDATE ROLE
    // ==========================================

    private boolean isValidRole(String role) {

        if (role == null) {

            return false;
        }

        switch (role.toLowerCase()) {

            case "admin":
            case "nursery":
            case "farmer":
            case "delivery":

                return true;

            default:

                return false;
        }
    }

    // ==========================================
    // FIREBASE ERROR HANDLING
    // ==========================================

    private void setFirebaseError(JSONObject result) {

    System.out.println("\n========== FIREBASE ERROR ==========");
    System.out.println(result.toString(2));
    System.out.println("====================================");

    JSONObject error = result.optJSONObject("error");

    String firebaseError = "";

    if (error != null) {

        firebaseError = error.optString(
                "message",
                ""
        );

        System.out.println("Firebase Message: " + firebaseError);
    }

    if (firebaseError.startsWith("WEAK_PASSWORD")) {

        errorMessage = "Password must contain at least 6 characters.";
        return;
    }

    switch (firebaseError) {

        case "API_KEY_INVALID":
            errorMessage = "Invalid Firebase API configuration.";
            break;

        case "EMAIL_EXISTS":
            errorMessage = "This email is already registered.";
            break;

        case "INVALID_EMAIL":
            errorMessage = "Please enter a valid email address.";
            break;

        case "INVALID_LOGIN_CREDENTIALS":
        case "EMAIL_NOT_FOUND":
        case "INVALID_PASSWORD":
            errorMessage = "Email or password is incorrect. Check the account details and try again.";
            break;

        case "PERMISSION_DENIED":
        case "PERMISSION_DENIED: Missing or insufficient permissions.":
            errorMessage = "Firestore permission denied. Check security rules.";
            break;

        default:
            errorMessage = firebaseError.isEmpty()
                    ? "Unknown Firebase error."
                    : firebaseError;
            break;
    }
}

    // ==========================================
    // CLEAR SESSION
    // ==========================================

    public void clearSession() {

        idToken = null;

        localId = null;

        userEmail = null;

        userName = null;

        authDisplayName = null;

        userRole = null;

        errorMessage = null;
    }

    // ==========================================
    // GETTERS
    // ==========================================

    public String getIdToken() {

        return idToken;
    }

    public String getLocalId() {

        return localId;
    }

    public String getUserEmail() {

        return userEmail;
    }

    public String getUserName() {
        if (authDisplayName != null && !authDisplayName.isBlank()) {
            return authDisplayName;
        }
        if (userName != null && !userName.isBlank()) {
            return userName;
        }
        if (userEmail != null && userEmail.contains("@")) {
            return userEmail.substring(0, userEmail.indexOf('@'));
        }
        return "Admin";
    }

    private String findUserName(JSONObject fields) {
        String[] acceptedNames = {
                "name", "fullName", "userName", "username",
                "displayName", "adminName"
        };
        for (String fieldName : fields.keySet()) {
            String normalizedFieldName = fieldName.replaceAll("[^A-Za-z0-9]", "");
            for (String acceptedName : acceptedNames) {
                if (normalizedFieldName.equalsIgnoreCase(
                        acceptedName.replaceAll("[^A-Za-z0-9]", ""))) {
                    JSONObject value = fields.optJSONObject(fieldName);
                    if (value != null) {
                        String name = value.optString("stringValue", "").trim();
                        if (!name.isBlank()) return name;
                    }
                }
            }
        }
        return "";
    }

    public String getUserRoleValue() {

        return userRole;
    }

    public String getErrorMessage() {

        return errorMessage;
    }
}
