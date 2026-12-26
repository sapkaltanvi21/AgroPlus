
package com.service;

import java.io.File;
import java.io.IOException;
import java.net.URI;
//import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import org.json.JSONObject;

public class CloudinaryService {

    private static final String CLOUD_NAME = "qpzzhvbd";
    private static final String UPLOAD_PRESET = "KrushiNext";

    private final HttpClient client = HttpClient.newHttpClient();

    public String uploadImage(File imageFile) throws IOException, InterruptedException {

        if (imageFile == null || !imageFile.exists()) {
            throw new IOException("Image file not found.");
        }

        String boundary = "----KrushiNextBoundary12345";

        String fileName = imageFile.getName();

        String mimeType = java.nio.file.Files.probeContentType(
                imageFile.toPath()
        );

        if (mimeType == null || !mimeType.startsWith("image/")) {
            throw new IOException("Please select a valid image.");
        }

        String bodyPrefix =
                "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"upload_preset\"\r\n\r\n"
                + UPLOAD_PRESET + "\r\n"
                + "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"file\"; filename=\""
                + fileName + "\"\r\n"
                + "Content-Type: " + mimeType + "\r\n\r\n";

        String bodySuffix = "\r\n--" + boundary + "--\r\n";

        byte[] prefixBytes = bodyPrefix.getBytes(StandardCharsets.UTF_8);
        byte[] fileBytes = java.nio.file.Files.readAllBytes(imageFile.toPath());
        byte[] suffixBytes = bodySuffix.getBytes(StandardCharsets.UTF_8);

        byte[] requestBody = new byte[
                prefixBytes.length + fileBytes.length + suffixBytes.length
        ];

        System.arraycopy(prefixBytes, 0, requestBody, 0, prefixBytes.length);
        System.arraycopy(fileBytes, 0, requestBody, prefixBytes.length, fileBytes.length);
        System.arraycopy(suffixBytes, 0, requestBody,
                prefixBytes.length + fileBytes.length, suffixBytes.length);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        "https://api.cloudinary.com/v1_1/"
                        + CLOUD_NAME + "/image/upload"
                ))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(requestBody))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException("Cloudinary upload failed: " + response.body());
        }

        JSONObject json = new JSONObject(response.body());

        return json.getString("secure_url");
    }
}

