package com.service;

import java.awt.Desktop;
import java.net.URI;

/** Opens the shared WebRTC room directly in the system browser. */
public final class CallWindow {
    private CallWindow() { }

    public static void openRoom(String roomName, String type) {
        try {
            if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                throw new IllegalStateException("No system browser is available.");
            }
            String encodedRoom = java.net.URLEncoder.encode(roomName, java.nio.charset.StandardCharsets.UTF_8);
            String url = "https://meet.jit.si/" + encodedRoom
                    + ("voice".equalsIgnoreCase(type)
                            ? "#config.startWithVideoMuted=true" : "#config.startWithVideoMuted=false");
            Desktop.getDesktop().browse(URI.create(url));
        } catch (Exception error) {
            throw new IllegalStateException("Could not open the WebRTC call in your browser.", error);
        }
    }
}
