package com.service;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.time.Duration;
import java.util.Base64;
import java.util.Locale;

import org.json.JSONArray;
import org.json.JSONObject;

public final class CropHealthAIService {

    private static final URI CHAT_COMPLETIONS_URI =
            URI.create("https://api.sarvam.ai/v2/chat/completions");
    private static final String MODEL = "qwen38-27b";
    private static final long MAX_IMAGE_BYTES = 15L * 1024 * 1024;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .build();

    public String analyze(File imageFile, String language) throws Exception {
        if (imageFile == null || !imageFile.isFile() || !imageFile.canRead()) {
            throw new IllegalArgumentException("Choose a readable crop image first.");
        }

        String contentType = contentType(imageFile);
        long fileSize = Files.size(imageFile.toPath());
        if (fileSize <= 0 || fileSize > MAX_IMAGE_BYTES) {
            throw new IllegalArgumentException(
                    "Choose an image smaller than 15 MB.");
        }

        String apiKey = requireApiKey();
        byte[] imageBytes = Files.readAllBytes(imageFile.toPath());
        if (imageBytes.length > MAX_IMAGE_BYTES) {
            throw new IllegalArgumentException(
                    "Choose an image smaller than 15 MB.");
        }
        String imageUrl = "data:" + contentType + ";base64,"
                + Base64.getEncoder().encodeToString(imageBytes);

        JSONArray userContent = new JSONArray()
                .put(new JSONObject()
                        .put("type", "text")
                        .put("text", analysisPrompt(language)))
                .put(new JSONObject()
                        .put("type", "image_url")
                        .put("image_url", new JSONObject().put("url", imageUrl)));

        JSONArray messages = new JSONArray()
                .put(new JSONObject()
                        .put("role", "system")
                        .put("content", systemPrompt(language)))
                .put(new JSONObject()
                        .put("role", "user")
                        .put("content", userContent));

        return plainText(complete(messages, apiKey));
    }

    public String translate(String answer, String language) throws Exception {
        if (answer == null || answer.isBlank()) {
            throw new IllegalArgumentException("There is no crop analysis to translate.");
        }
        String targetLanguage = responseLanguage(language);
        JSONArray messages = new JSONArray()
                .put(new JSONObject()
                        .put("role", "system")
                        .put("content", "Translate the crop-health report into "
                                + targetLanguage + " faithfully. Preserve all findings, "
                                + "uncertainty, and safety advice. Do not add or remove "
                                + "recommendations. Return only the translated report in plain text. "
                                + "Do not use Markdown, asterisks, bold, italics, or code fences."))
                .put(new JSONObject()
                        .put("role", "user")
                        .put("content", answer));
        return plainText(complete(messages, requireApiKey()));
    }

    private String complete(JSONArray messages, String apiKey) throws Exception {
        JSONObject payload = new JSONObject()
                .put("model", MODEL)
                .put("messages", messages)
                .put("temperature", 0.2)
                .put("max_tokens", 2048)
                .put("reasoning_effort", "none")
                .put("stream", false);

        HttpRequest request = HttpRequest.newBuilder(CHAT_COMPLETIONS_URI)
                .timeout(Duration.ofSeconds(120))
                .header("api-subscription-key", apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString());
        JSONObject result = new JSONObject(response.body());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            JSONObject error = result.optJSONObject("error");
            String details = error == null ? "" : error.optString("message", "");
            throw new IllegalStateException(details.isBlank()
                    ? "Crop image analysis failed (HTTP " + response.statusCode() + ")."
                    : "Crop image analysis failed: " + details);
        }

        JSONArray choices = result.optJSONArray("choices");
        if (choices == null || choices.isEmpty()) {
            throw new IllegalStateException(
                    "The AI returned no crop analysis. Please try again.");
        }
        String answer = choices.getJSONObject(0)
                .getJSONObject("message")
                .optString("content", "")
                .trim();
        if (answer.isEmpty()) {
            throw new IllegalStateException(
                    "The AI returned no crop analysis. Please try again.");
        }
        return answer;
    }

    private String requireApiKey() {
        String apiKey = TextToSpeechService.sarvamApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "Sarvam API key is missing. Configure SARVAM_API_KEY and restart the app.");
        }
        return apiKey;
    }

    private String contentType(File imageFile) {
        String name = imageFile.getName().toLowerCase(Locale.ROOT);
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        if (name.endsWith(".png")) {
            return "image/png";
        }
        throw new IllegalArgumentException(
                "Choose a JPG, JPEG, or PNG crop image.");
    }

    private String systemPrompt(String language) {
        return "You are an agricultural crop-health assistant for farmers in India. "
                + "Analyze only what is visible in the uploaded image. State when the image "
                + "is unclear or the diagnosis is uncertain; do not present a guess as fact. "
                + "Give likely disease or pest causes, visible evidence, practical next steps, "
                + "and relevant fertilizer or nutrient guidance. Do not invent exact fertilizer "
                + "or pesticide doses; advise following product labels and local agricultural "
                + "guidance. Recommend a local agriculture officer for serious or uncertain cases. "
                + "Reply in " + responseLanguage(language) + ".";
    }

    private String analysisPrompt(String language) {
        return "Inspect this crop photo. Identify any visible disease, pest, or nutrient issue; "
                + "explain the evidence and confidence; suggest safe next steps and suitable "
                + "fertilizer or nutrient guidance. If the photo is insufficient, say what "
                + "additional image or crop details are needed. Use plain text with short numbered "
                + "section headings and simple bullet points. Do not use Markdown, asterisks, "
                + "bold, italics, or code fences. Reply in "
                + responseLanguage(language) + ".";
    }

    private String plainText(String answer) {
        if (answer == null || answer.isBlank()) return "";
        return answer
                .replace("\r\n", "\n")
                .replaceAll("(?m)^\\s*#{1,6}\\s*", "")
                .replaceAll("\\*\\*(.*?)\\*\\*", "$1")
                .replaceAll("__(.*?)__", "$1")
                .replaceAll("`{1,3}", "")
                .replaceAll("(?m)^\\s*\\*\\s+", "- ")
                .replaceAll("(?m)^\\s*[-+]\\s+", "- ")
                .replace("*", "")
                .replaceAll("(?m)^\\s*>\\s?", "")
                .replaceAll("\\n[ \\t]*\\n(?:[ \\t]*\\n)+", "\n\n")
                .trim();
    }

    private String responseLanguage(String language) {
        return switch (language) {
            case "English" -> "English";
            case "Marathi" -> "Marathi";
            case "Hindi" -> "Hindi";
            default -> throw new IllegalArgumentException(
                    "Unsupported crop analysis language.");
        };
    }
}
