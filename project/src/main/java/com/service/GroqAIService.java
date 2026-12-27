package com.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import com.model.ChatMessage;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

/** Calls Groq's OpenAI-compatible chat completions API. */
public final class GroqAIService {

    private static final URI CHAT_COMPLETIONS_URI =
            URI.create("https://api.groq.com/openai/v1/chat/completions");
    private static final String MODEL = "openai/gpt-oss-120b";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .build();

    public String ask(List<ChatMessage> conversation, String language)
            throws Exception {
        String apiKey = System.getenv("GROQ_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "GROQ_API_KEY is not set. Add your Groq key to the environment and restart the app.");
        }

        JSONArray messages = new JSONArray();
        messages.put(new JSONObject()
                .put("role", "system")
                .put("content", systemPrompt(language)));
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
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString());

        JSONObject result = new JSONObject(response.body());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException(errorFor(response.statusCode(), result));
        }

        JSONArray choices = result.optJSONArray("choices");
        if (choices == null || choices.isEmpty()) {
            throw new IllegalStateException("Groq returned an empty response. Please try again.");
        }

        String answer = choices.getJSONObject(0)
                .getJSONObject("message")
                .optString("content", "")
                .trim();
        if (answer.isEmpty()) {
            throw new IllegalStateException("Groq returned an empty response. Please try again.");
        }
        return plainText(answer);
    }

    private String systemPrompt(String language) {
        String responseLanguage = language == null || language.isBlank()
                ? "the same language the farmer uses"
                : language;
        return "You are KrushiNext, a practical farming assistant for farmers in India. "
                + "Reply in " + responseLanguage + ". Use clear, concise, actionable advice. "
                + "Format replies as plain text with readable paragraphs and numbered or bulleted lists. "
                + "Do not use Markdown markers such as asterisks, hashes, backticks, or pipe tables. "
                + "Ask for missing crop, location, soil, or symptom details when needed. "
                + "For pesticide or fertilizer advice, avoid inventing exact doses; recommend "
                + "following the product label and local agricultural guidance. For severe crop "
                + "disease or financial/legal scheme eligibility, state uncertainty and suggest "
                + "a local agriculture officer or official source. Do not claim to have checked "
                + "live weather, prices, or government records unless they are provided in chat.";
    }

    private String plainText(String answer) {
        return answer
                .replaceAll("(?m)^\\s*\\|?\\s*:?-{3,}.*$", "")
                .replaceAll("\\*\\*|__|`", "")
                .replaceAll("(?m)^\\s*#{1,6}\\s*", "")
                .replaceAll("(?m)^\\s*[-*+]\\s+", "• ")
                .replaceAll("(?m)^\\s*>\\s?", "")
                .replaceAll("\\[([^\\]]+)\\]\\([^)]+\\)", "$1")
                .replaceAll("(?m)^\\s*\\|\\s*", "")
                .replaceAll("\\|\\s*(?=\\n|$)", "")
                .replace("|", " • ")
                .replace("*", "")
                .replaceAll("\\n[ \\t]*\\n(?:[ \\t]*\\n)+", "\n\n")
                .trim();
    }

    private String errorFor(int statusCode, JSONObject result) {
        JSONObject error = result.optJSONObject("error");
        String details = error == null ? "" : error.optString("message", "");
        return switch (statusCode) {
            case 401, 403 -> "Groq rejected the API key. Check GROQ_API_KEY and restart the app.";
            case 429 -> "Groq request limit reached. Please wait a moment and try again.";
            case 400 -> "Groq could not process this request. Please shorten your message and try again.";
            default -> details.isBlank()
                    ? "Groq request failed (HTTP " + statusCode + "). Please try again."
                    : "Groq request failed: " + details;
        };
    }

    public record ChatMessage(String role, String content) {
        public ChatMessage {
            if (!List.of("user", "assistant").contains(role)) {
                throw new IllegalArgumentException("Chat role must be user or assistant.");
            }
        }
    }
}
