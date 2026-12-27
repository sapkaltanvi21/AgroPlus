package com.service;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicBoolean;

public final class TextToSpeechService {

    private static final String POWERSHELL_SCRIPT =
            "$ErrorActionPreference = 'Stop'; "
            + "try { "
            + "Add-Type -AssemblyName System.Speech; "
            + "$language = [Console]::In.ReadLine(); "
            + "$text = [Text.Encoding]::UTF8.GetString("
            + "[Convert]::FromBase64String([Console]::In.ReadToEnd())); "
            + "$synth = New-Object System.Speech.Synthesis.SpeechSynthesizer; "
            + "$voice = $synth.GetInstalledVoices() | "
            + "Where-Object { $_.Enabled -and "
            + "$_.VoiceInfo.Culture.Name.StartsWith($language) } | "
            + "Select-Object -First 1; "
            + "if ($null -eq $voice) { "
            + "throw ('No installed speech voice supports language: ' + $language) "
            + "}; "
            + "$synth.SelectVoice($voice.VoiceInfo.Name); "
            + "$synth.Speak($text); "
            + "} catch { "
            + "[Console]::Error.WriteLine($_.Exception.Message); "
            + "exit 1 "
            + "}";

    public Playback createPlayback(String text, String language) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("There is no AI response to read.");
        }

        String languageCode = switch (language) {
            case "English" -> "en";
            case "Marathi" -> "mr";
            case "Hindi" -> "hi";
            default -> throw new IllegalArgumentException("Unsupported speech language.");
        };

        return new Playback(text, languageCode);
    }

    public static final class Playback {
        private final String text;
        private final String languageCode;
        private final AtomicBoolean stopped = new AtomicBoolean();
        private volatile Process process;

        private Playback(String text, String languageCode) {
            this.text = text;
            this.languageCode = languageCode;
        }

        public void speak() throws IOException, InterruptedException {
            if (stopped.get()) {
                return;
            }

            String encodedScript = Base64.getEncoder().encodeToString(
                    POWERSHELL_SCRIPT.getBytes(StandardCharsets.UTF_16LE));
            Process currentProcess = new ProcessBuilder(
                    "powershell.exe",
                    "-NoProfile",
                    "-NonInteractive",
                    "-EncodedCommand",
                    encodedScript)
                    .redirectErrorStream(true)
                    .start();
            process = currentProcess;

            try {
                if (stopped.get()) {
                    currentProcess.destroyForcibly();
                    return;
                }

                byte[] encodedText = Base64.getEncoder()
                        .encode(text.getBytes(StandardCharsets.UTF_8));
                try (OutputStream input = currentProcess.getOutputStream()) {
                    input.write((languageCode + System.lineSeparator())
                            .getBytes(StandardCharsets.US_ASCII));
                    input.write(encodedText);
                }

                String output = new String(
                        currentProcess.getInputStream().readAllBytes(),
                        StandardCharsets.UTF_8).trim();
                int exitCode = currentProcess.waitFor();
                if (stopped.get()) {
                    return;
                }
                if (exitCode != 0) {
                    throw new IllegalStateException(output.isBlank()
                            ? "Unable to read the AI response aloud."
                            : output);
                }
            } catch (IOException | InterruptedException exception) {
                currentProcess.destroyForcibly();
                throw exception;
            } finally {
                process = null;
            }
        }

        public void stop() {
            stopped.set(true);
            Process currentProcess = process;
            if (currentProcess != null && currentProcess.isAlive()) {
                currentProcess.destroyForcibly();
            }
        }

        public boolean wasStopped() {
            return stopped.get();
        }
    }
}
