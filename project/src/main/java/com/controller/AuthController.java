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

            if (response.statusCode() == 200) {

                idToken = result.getString("idToken");
                localId = result.getString("localId");
                userEmail = result.getString("email");

                errorMessage = null;

                return true;
            }

            setFirebaseError(result);

            return false;

        } catch (Exception e) {

            errorMessage = "Unable to register. Please try again.";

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

        } catch (Exception e) {

            errorMessage = "Unable to login. Please try again.";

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

            errorMessage = "Unable to save user profile.";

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

        JSONObject error = result.optJSONObject("error");

        String firebaseError = "";

        if (error != null) {

            firebaseError = error.optString(
                    "message",
                    ""
            );
        }

        if (firebaseError.startsWith("WEAK_PASSWORD")) {

            errorMessage =
                    "Password must contain at least 6 characters.";

            return;
        }

        switch (firebaseError) {

            case "API_KEY_INVALID":

                errorMessage =
                        "Invalid Firebase API configuration.";

                break;

            case "EMAIL_EXISTS":

                errorMessage =
                        "This email is already registered.";

                break;

            case "INVALID_EMAIL":

                errorMessage =
                        "Please enter a valid email address.";

                break;

            case "INVALID_LOGIN_CREDENTIALS":
            case "INVALID_PASSWORD":
            case "EMAIL_NOT_FOUND":

                errorMessage =
                        "Invalid email or password.";

                break;

            case "TOO_MANY_ATTEMPTS_TRY_LATER":

                errorMessage =
                        "Too many attempts. Please try again later.";

                break;

            case "PERMISSION_DENIED":
            case "PERMISSION_DENIED: Missing or insufficient permissions.":

                errorMessage =
                        "Firestore permission denied. Check your security rules.";

                break;

            case "NOT_FOUND":

                errorMessage =
                        "Requested Firestore document was not found.";

                break;

            default:

                errorMessage =
                        "Something went wrong. Please try again.";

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

    public String getUserRoleValue() {

        return userRole;
    }

    public String getErrorMessage() {

        return errorMessage;
    }
}