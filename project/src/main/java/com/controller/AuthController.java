package com.controller;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.json.JSONArray;
import org.json.JSONObject;

import com.model.NotificationModel;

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
    private boolean registrationAccountCreated;
    private boolean userProfileMissing;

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
                registrationAccountCreated = true;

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

    /**
     * Creates an Auth account once, or signs in to an existing account when
     * Firebase reports EMAIL_EXISTS so its Firestore profile can be retried.
     */
    public boolean authenticateForRegistration(String email, String password) {
        registrationAccountCreated = false;
        if (signUp(email, password)) {
            registrationAccountCreated = true;
            return true;
        }

        if (!"This email is already registered.".equals(errorMessage)) {
            return false;
        }

        return signIn(email, password);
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
                null,
                registrationAccountCreated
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
                nurseryName,
                registrationAccountCreated
        );
    }

    /** Saves the expected role profile without replacing a different role. */
    public boolean saveRegistrationProfile(
            String name,
            String nurseryName,
            String mobile,
            String email,
            String role) {
        if (!isValidRole(role)) {
            errorMessage = "Invalid user role.";
            return false;
        }
        if (idToken == null || localId == null || localId.isBlank()) {
            errorMessage = "Please register or login first.";
            return false;
        }

        boolean isNewProfile = registrationAccountCreated;
        if (!registrationAccountCreated) {
            String existingRole = getUserRole();
            if (existingRole != null) {
                if (!existingRole.equalsIgnoreCase(role)) {
                    errorMessage = "This Firebase account already has a different user role. Its profile was not changed.";
                    return false;
                }
                errorMessage = null;
                return true;
            }
            if (existingRole == null && !isMissingProfileError(errorMessage)) {
                return false;
            }
            isNewProfile = userProfileMissing;
        }

        return saveProfile(name, mobile, email, role, nurseryName, isNewProfile);
    }

    private boolean isMissingProfileError(String error) {
        if (error == null) return false;
        String normalized = error.trim().toLowerCase();
        return normalized.equals("not_found")
                || normalized.equals("user role not found.")
                || normalized.contains("document not found");
    }

    // ==========================================
    // COMMON FIRESTORE PROFILE SAVING
    // ==========================================

    private boolean saveProfile(
            String name,
            String mobile,
            String email,
            String role,
            String nurseryName,
            boolean setCreatedAt) {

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
                            role.toLowerCase(Locale.ROOT)
                    )
            );

            fields.put(
                    "uid",
                    new JSONObject().put("stringValue", localId)
            );

            if (setCreatedAt
                    && ("farmer".equalsIgnoreCase(role)
                            || "nursery".equalsIgnoreCase(role)
                            || "delivery".equalsIgnoreCase(role))) {
                fields.put(
                        "accountStatus",
                        new JSONObject().put("stringValue", "Pending")
                );
            }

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

            HttpRequest request;
            if (setCreatedAt) {
                String documentName = "projects/" + PROJECT_ID
                        + "/databases/(default)/documents/users/" + localId;
                JSONArray fieldPaths = new JSONArray();
                for (String fieldName : fields.keySet()) fieldPaths.put(fieldName);

                JSONObject update = new JSONObject()
                        .put("name", documentName)
                        .put("fields", fields);
                JSONObject write = new JSONObject()
                        .put("update", update)
                        .put("updateMask", new JSONObject().put("fieldPaths", fieldPaths))
                        .put("updateTransforms", new JSONArray().put(
                                new JSONObject()
                                        .put("fieldPath", "createdAt")
                                        .put("setToServerValue", "REQUEST_TIME")));
                JSONObject commit = new JSONObject()
                        .put("writes", new JSONArray().put(write));
                request = HttpRequest.newBuilder()
                        .uri(URI.create("https://firestore.googleapis.com/v1/projects/"
                                + PROJECT_ID + "/databases/(default)/documents:commit"))
                        .timeout(Duration.ofSeconds(30))
                        .header("Content-Type", "application/json")
                        .header("Authorization", "Bearer " + idToken)
                        .POST(HttpRequest.BodyPublishers.ofString(commit.toString()))
                        .build();
            } else {
                JSONObject document = new JSONObject().put("fields", fields);
                String url = "https://firestore.googleapis.com/v1/projects/"
                        + PROJECT_ID
                        + "/databases/(default)/documents/users/"
                        + URLEncoder.encode(localId, StandardCharsets.UTF_8);
                request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .timeout(Duration.ofSeconds(30))
                        .header("Content-Type", "application/json")
                        .header("Authorization", "Bearer " + idToken)
                        .method("PATCH", HttpRequest.BodyPublishers.ofString(document.toString()))
                        .build();
            }

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() == 200) {

                errorMessage = null;
                if (setCreatedAt) saveAdminRegistrationNotification(role, name, localId, response.body());
                registrationAccountCreated = false;
                userProfileMissing = false;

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

    private void saveAdminRegistrationNotification(
            String role, String userName, String userId, String commitResponse) {
        String normalizedRole = role == null ? "" : role.trim().toLowerCase(Locale.ROOT);
        if (!"farmer".equals(normalizedRole)
                && !"nursery".equals(normalizedRole)
                && !"delivery".equals(normalizedRole)) return;

        String userType;
        if ("farmer".equals(normalizedRole)) {
            userType = "Farmer";
        } else if ("nursery".equals(normalizedRole)) {
            userType = "Nursery";
        } else {
            userType = "Delivery Partner";
        }
        String registeredAt = registrationDateTime(commitResponse);
        String safeName = userName == null || userName.isBlank() ? "A user" : userName.trim();
        NotificationModel notification = new NotificationModel();
        notification.setTitle("New " + userType + " Registration");
        notification.setMessage(safeName + " registered as a " + userType
                + " on " + registeredAt + ". Registration status: Registered successfully.");
        notification.setType("REGISTRATION_" + normalizedRole.toUpperCase(Locale.ROOT));
        notification.setRelatedUserId(userId);
        notification.setRead(false);
        String targetPage = "farmer".equals(normalizedRole) ? "Farmer Management"
                : "nursery".equals(normalizedRole) ? "Nursery Management" : "Admin Dashboard";
        notification.setTargetPage(targetPage);

        try {
            new NotificationController().saveRegistrationNotification(notification);
        } catch (RuntimeException error) {
            // The account write has already succeeded; notification failure must not undo registration.
            System.err.println("Could not save Admin registration notification: " + error.getMessage());
        }
    }

    private String registrationDateTime(String commitResponse) {
        String timestamp = null;
        try {
            JSONObject result = new JSONObject(commitResponse);
            JSONArray writes = result.optJSONArray("writeResults");
            if (writes != null && !writes.isEmpty()) {
                JSONObject write = writes.optJSONObject(0);
                JSONArray transforms = write == null ? null : write.optJSONArray("transformResults");
                if (transforms != null && !transforms.isEmpty()) {
                    JSONObject transform = transforms.optJSONObject(0);
                    if (transform != null) timestamp = transform.optString("timestampValue", null);
                }
            }
            if (timestamp == null || timestamp.isBlank()) timestamp = result.optString("commitTime", null);
            if (timestamp != null && !timestamp.isBlank()) {
                return DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm:ss a")
                        .withZone(ZoneId.systemDefault())
                        .format(Instant.parse(timestamp));
            }
        } catch (Exception ignored) {
            // Keep the account save successful even if an optional display timestamp is absent.
        }
        return "time unavailable";
    }

    // ==========================================
    // GET USER ROLE FROM FIRESTORE
    // ==========================================

    public String getUserRole() {
        userProfileMissing = false;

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
            userProfileMissing = response.statusCode() == 404;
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

        userRole = null;

        errorMessage = null;
        registrationAccountCreated = false;
        userProfileMissing = false;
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
