package com.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Base64;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import javafx.application.Platform;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import org.json.JSONObject;

public final class TextToSpeechService {

    private static final String API_URL = "https://api.sarvam.ai/text-to-speech";
    private static final String MODEL_ID = "bulbul:v3";
    // Paste your Sarvam API key here.
    private static final String API_KEY = "sk_6k1y6bhw_5a7aWl2EDadTh8apDwWrEmv3";
    private static final int MAX_TEXT_LENGTH = 2500;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .build();

    public Playback createPlayback(String text, String language) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("There is no AI response to read.");
        }

        String languageCode = switch (language) {
            case "English" -> "en-IN";
            case "Marathi" -> "mr-IN";
            case "Hindi" -> "hi-IN";
            default -> throw new IllegalArgumentException("Unsupported speech language.");
        };
        return new Playback(text, languageCode);
    }

    public final class Playback {
        private final String text;
        private final String languageCode;
        private final AtomicBoolean stopped = new AtomicBoolean();
        private volatile MediaPlayer mediaPlayer;
        private volatile CountDownLatch playbackFinished;

        private Playback(String text, String languageCode) {
            this.text = text;
            this.languageCode = languageCode;
        }

        public void speak() throws Exception {
            if (stopped.get()) {
                return;
            }
            if (API_KEY.startsWith("PASTE_")) {
                throw new IllegalStateException(
                        "Paste your Sarvam API key into TextToSpeechService.java first.");
            }
            for (String part : splitText(text)) {
                if (stopped.get()) {
                    return;
                }
                synthesizeAndPlay(part);
            }
        }

        private void synthesizeAndPlay(String part) throws Exception {
            HttpRequest request = HttpRequest.newBuilder(URI.create(API_URL))
                    .timeout(Duration.ofSeconds(120))
                    .header("api-subscription-key", API_KEY)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(new JSONObject()
                            .put("text", part)
                            .put("language_code", languageCode)
                            .put("model", MODEL_ID)
                            .put("speaker", speakerForLanguage())
                            .put("output_audio_codec", "mp3")
                            .toString()))
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException(apiError(response));
            }
            if (stopped.get()) {
                return;
            }

            JSONObject result = new JSONObject(response.body());
            if (result.optJSONArray("audios") == null
                    || result.getJSONArray("audios").isEmpty()) {
                throw new IllegalStateException("Sarvam returned no speech audio.");
            }
            byte[] audio = Base64.getDecoder().decode(
                    result.getJSONArray("audios").getString(0));
            Path audioFile = Files.createTempFile("krushinext-speech-", ".mp3");
            try {
                Files.write(audioFile, audio);
                playAudio(audioFile);
            } finally {
                Files.deleteIfExists(audioFile);
            }
        }

        private List<String> splitText(String value) {
            List<String> parts = new ArrayList<>();
            String remaining = value.strip();
            while (remaining.length() > MAX_TEXT_LENGTH) {
                int end = MAX_TEXT_LENGTH;
                int boundary = Math.max(remaining.lastIndexOf('\n', end),
                        Math.max(remaining.lastIndexOf(". ", end),
                        Math.max(remaining.lastIndexOf("? ", end),
                        Math.max(remaining.lastIndexOf("! ", end),
                                remaining.lastIndexOf(' ', end)))));
                if (boundary >= MAX_TEXT_LENGTH / 2) {
                    end = boundary + (remaining.charAt(boundary) == ' ' ? 1 : 0);
                }
                if (end > 0 && end < remaining.length()
                        && Character.isHighSurrogate(remaining.charAt(end - 1))
                        && Character.isLowSurrogate(remaining.charAt(end))) {
                    end--;
                }
                parts.add(remaining.substring(0, end).strip());
                remaining = remaining.substring(end).strip();
            }
            if (!remaining.isEmpty()) {
                parts.add(remaining);
            }
            return parts;
        }

        private String speakerForLanguage() {
            return switch (languageCode) {
                case "en-IN" -> "ishita";
                case "mr-IN" -> "ritu";
                case "hi-IN" -> "priya";
                default -> throw new IllegalStateException("Unsupported speech language.");
            };
        }

        private String apiError(HttpResponse<String> response) {
            try {
                String message = new JSONObject(response.body())
                        .optJSONObject("error")
                        .optString("message", "");
                if (!message.isBlank()) {
                    return "Sarvam TTS failed: " + message;
                }
            } catch (RuntimeException ignored) {
                // Use a concise status message if the API did not return its usual JSON error.
            }
            return "Sarvam TTS request failed (HTTP " + response.statusCode() + ").";
        }

        private void playAudio(Path audioFile) throws InterruptedException {
            CountDownLatch finished = new CountDownLatch(1);
            AtomicReference<String> playbackError = new AtomicReference<>();
            playbackFinished = finished;
            Platform.runLater(() -> {
                if (stopped.get()) {
                    finished.countDown();
                    return;
                }
                try {
                    MediaPlayer player = new MediaPlayer(
                            new Media(audioFile.toUri().toString()));
                    mediaPlayer = player;
                    player.setOnEndOfMedia(() -> {
                        player.dispose();
                        mediaPlayer = null;
                        finished.countDown();
                    });
                    player.setOnError(() -> {
                        playbackError.set(player.getError() == null
                                ? "JavaFX could not play the generated speech audio."
                                : player.getError().getMessage());
                        player.dispose();
                        mediaPlayer = null;
                        finished.countDown();
                    });
                    player.play();
                } catch (RuntimeException exception) {
                    playbackError.set(exception.getMessage());
                    finished.countDown();
                }
            });
            finished.await();
            if (!stopped.get() && playbackError.get() != null) {
                throw new IllegalStateException(playbackError.get());
            }
        }

        public void stop() {
            stopped.set(true);
            MediaPlayer currentPlayer = mediaPlayer;
            if (currentPlayer != null) {
                Platform.runLater(() -> {
                    currentPlayer.stop();
                    currentPlayer.dispose();
                    mediaPlayer = null;
                    CountDownLatch finished = playbackFinished;
                    if (finished != null) {
                        finished.countDown();
                    }
                });
            }
        }

        public boolean wasStopped() {
            return stopped.get();
        }
    }
}
