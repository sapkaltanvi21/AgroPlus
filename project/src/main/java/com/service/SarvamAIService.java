package com.service;

import com.model.ChatMessage;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/** Sarvam chat completion service used by the farmer's AI chat. */
public final class SarvamAIService {

    private static final URI CHAT_COMPLETIONS_URI =
            URI.create("https://api.sarvam.ai/v2/chat/completions");
    private static final String MODEL = "sarvam-105b-conversations";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .build();

    public String ask(List<ChatMessage> conversation, String language) throws Exception {
        String apiKey = TextToSpeechService.sarvamApiKey();
        if (apiKey == null || apiKey.isBlank() || apiKey.startsWith("PASTE_")) {
            throw new IllegalStateException(
                    "Sarvam API key is missing. Configure SARVAM_API_KEY and restart the app.");
        }

        JSONArray messages = new JSONArray()
                .put(new JSONObject().put("role", "system").put("content", systemPrompt(language)));
        for (ChatMessage message : conversation) {
            messages.put(new JSONObject()
                    .put("role", message.role())
                    .put("content", message.content()));
        }

        JSONObject payload = new JSONObject()
                .put("model", MODEL)
                .put("messages", messages)
                .put("temperature", 0.4)
                .put("max_tokens", 900);
        HttpRequest request = HttpRequest.newBuilder(CHAT_COMPLETIONS_URI)
                .timeout(Duration.ofSeconds(90))
                .header("api-subscription-key", apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString(), StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = httpClient.send(
                request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        JSONObject result;
        try {
            result = new JSONObject(response.body());
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Sarvam returned an unreadable response (HTTP "
                    + response.statusCode() + "). Please try again.");
        }
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException(apiError(response.statusCode(), result));
        }

        JSONArray choices = result.optJSONArray("choices");
        if (choices == null || choices.isEmpty()) {
            throw new IllegalStateException("Sarvam returned an empty response. Please try again.");
        }
        String answer = choices.getJSONObject(0).getJSONObject("message")
                .optString("content", "").trim();
        if (answer.isEmpty()) {
            throw new IllegalStateException("Sarvam returned an empty response. Please try again.");
        }
        return answer;
    }

    private String systemPrompt(String language) {
        String responseLanguage = switch (language == null ? "" : language) {
            case "Marathi" -> "Marathi, written in Devanagari script";
            case "Hindi" -> "Hindi, written in Devanagari script";
            case "English" -> "English";
            default -> "the same language and script used by the farmer";
        };
        return "You are KrushiNext, a practical farming assistant for farmers in India. "
                + "Always answer in " + responseLanguage + ". Give clear, concise, actionable farming advice. "
                + "Use plain text and readable short paragraphs or numbered steps. Ask for missing crop, "
                + "location, soil, or symptom details when needed. For pesticide or fertilizer advice, "
                + "do not invent exact doses; advise following the product label and local agricultural guidance. "
                + "For severe crop disease or financial/legal scheme eligibility, state uncertainty and suggest "
                + "a local agriculture officer or official source. Do not claim to have checked live weather, "
                + "prices, or government records unless provided in chat.";
    }

    private String apiError(int statusCode, JSONObject result) {
        JSONObject error = result.optJSONObject("error");
        String details = error == null ? "" : error.optString("message", "");
        return switch (statusCode) {
            case 401, 403 -> "Sarvam rejected the API key. Check SARVAM_API_KEY and restart the app.";
            case 429 -> "Sarvam request limit reached. Please wait a moment and try again.";
            case 400 -> "Sarvam could not process this request. Please shorten your message and try again.";
            default -> details.isBlank()
                    ? "Sarvam request failed (HTTP " + statusCode + "). Please try again."
                    : "Sarvam request failed: " + details;
        };
    }
}
