package com.service;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.util.UUID;

import org.json.JSONObject;

public class SpeechToTextService {

    private static final String API_URL =
            "https://api.groq.com/openai/v1/audio/transcriptions";

    private static final String MODEL = "whisper-large-v3";

    private final HttpClient httpClient = HttpClient.newHttpClient();

    public String transcribe(File audioFile, String language) throws Exception {

        String apiKey = System.getenv("GROQ_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("GROQ_API_KEY environment variable is missing.");
        }

        String boundary = "----KrushiNext" + UUID.randomUUID();

        byte[] audioBytes = Files.readAllBytes(audioFile.toPath());

        byte[] body = createMultipartBody(
                boundary,
                audioBytes,
                language
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException(
                    "Speech API Error: " + response.statusCode()
                    + "\n" + response.body()
            );
        }

        JSONObject json = new JSONObject(response.body());

        return json.getString("text");
    }

    private byte[] createMultipartBody(
        String boundary,
        byte[] audioBytes,
        String language
) throws IOException {

    String line = "\r\n";

    ByteArrayOutputStream output = new ByteArrayOutputStream();

    // MODEL
    output.write((
            "--" + boundary + line +
            "Content-Disposition: form-data; name=\"model\"" + line +
            line +
            MODEL + line
    ).getBytes(StandardCharsets.UTF_8));

    // LANGUAGE
    output.write((
            "--" + boundary + line +
            "Content-Disposition: form-data; name=\"language\"" + line +
            line +
            language + line
    ).getBytes(StandardCharsets.UTF_8));

    // MARATHI FARMING PROMPT
    output.write((
            "--" + boundary + line +
            "Content-Disposition: form-data; name=\"prompt\"" + line +
            line +
            "शेती, शेतकरी, पीक, पिकांची लागवड, शिरूर, पुणे, महाराष्ट्र, जमीन, माती, पाणी, हवामान, खरीप, रब्बी, उत्पादन, बाजारभाव, मशरूम, केशर, व्हॅनिला, ड्रॅगन फ्रूट" + line
    ).getBytes(StandardCharsets.UTF_8));

    // AUDIO FILE
    output.write((
            "--" + boundary + line +
            "Content-Disposition: form-data; name=\"file\"; filename=\"recording.wav\"" + line +
            "Content-Type: audio/wav" + line +
            line
    ).getBytes(StandardCharsets.UTF_8));

    // AUDIO DATA
    output.write(audioBytes);

    // END BOUNDARY
    output.write((
            line + "--" + boundary + "--" + line
    ).getBytes(StandardCharsets.UTF_8));

    return output.toByteArray();
}
}