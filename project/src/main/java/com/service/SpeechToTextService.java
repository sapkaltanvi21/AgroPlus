package com.service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONObject;

/** Transcribes farmer voice questions with Sarvam Saaras. */
public final class SpeechToTextService {

    private static final URI API_URI = URI.create("https://api.sarvam.ai/speech-to-text");
    private static final String MODEL = "saaras:v4";
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .build();

    public String transcribe(File audioFile, String language) throws Exception {
        if (audioFile == null || !audioFile.isFile()) {
            throw new IllegalArgumentException("The voice recording could not be found. Please record again.");
        }
        String apiKey = TextToSpeechService.sarvamApiKey();
        if (apiKey == null || apiKey.isBlank() || apiKey.startsWith("PASTE_")) {
            throw new IllegalStateException(
                    "Sarvam API key is missing. Configure SARVAM_API_KEY and restart the app.");
        }

        String boundary = "----KrushiNext" + UUID.randomUUID();
        byte[] body = createMultipartBody(boundary, Files.readAllBytes(audioFile.toPath()),
                languageCode(language));
        HttpRequest request = HttpRequest.newBuilder(API_URI)
                .timeout(Duration.ofSeconds(90))
                .header("api-subscription-key", apiKey)
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                .build();
        HttpResponse<String> response = httpClient.send(
                request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        JSONObject result;
        try {
            result = new JSONObject(response.body());
        } catch (RuntimeException exception) {
            throw new IOException("Sarvam speech recognition returned an unreadable response (HTTP "
                    + response.statusCode() + "). Please try again.");
        }
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException(apiError(response.statusCode(), result));
        }
        String transcript = result.optString("transcript", "").trim();
        if (transcript.isEmpty()) {
            throw new IOException("I couldn't recognize the question. Please try speaking again.");
        }
        return transcript;
    }

    private String languageCode(String language) {
        return switch (language == null ? "" : language) {
            case "mr", "mr-IN", "Marathi" -> "mr-IN";
            case "hi", "hi-IN", "Hindi" -> "hi-IN";
            case "en", "en-IN", "English" -> "en-IN";
            default -> "unknown";
        };
    }

    private byte[] createMultipartBody(String boundary, byte[] audioBytes, String languageCode)
            throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        addField(output, boundary, "model", MODEL);
        addField(output, boundary, "mode", "transcribe");
        addField(output, boundary, "language_code", languageCode);
        addField(output, boundary, "keyterms", new JSONArray()
                .put("शेती").put("शेतकरी").put("पीक").put("लागवड")
                .put("माती").put("पाणी").put("खत").put("फसल")
                .put("मिट्टी").put("सिंचाई").put("crop").put("soil")
                .put("fertilizer").put("pest").toString());

        String line = "\r\n";
        output.write(("--" + boundary + line
                + "Content-Disposition: form-data; name=\"file\"; filename=\"recording.wav\"" + line
                + "Content-Type: audio/wav" + line + line).getBytes(StandardCharsets.UTF_8));
        output.write(audioBytes);
        output.write((line + "--" + boundary + "--" + line).getBytes(StandardCharsets.UTF_8));
        return output.toByteArray();
    }

    private void addField(ByteArrayOutputStream output, String boundary, String name, String value)
            throws IOException {
        String line = "\r\n";
        output.write(("--" + boundary + line
                + "Content-Disposition: form-data; name=\"" + name + "\"" + line + line
                + value + line).getBytes(StandardCharsets.UTF_8));
    }

    private String apiError(int statusCode, JSONObject result) {
        JSONObject error = result.optJSONObject("error");
        String details = error == null ? "" : error.optString("message", "");
        return switch (statusCode) {
            case 401, 403 -> "Sarvam rejected the API key. Check SARVAM_API_KEY and restart the app.";
            case 429 -> "Sarvam request limit reached. Please wait a moment and try again.";
            case 400 -> "Sarvam could not process this recording. Please record a clear question under 30 seconds.";
            default -> details.isBlank()
                    ? "Sarvam speech recognition failed (HTTP " + statusCode + "). Please try again."
                    : "Sarvam speech recognition failed: " + details;
        };
    }
}
