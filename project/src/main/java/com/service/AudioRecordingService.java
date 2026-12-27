package com.service;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

public class AudioRecordingService {

    private TargetDataLine microphone;
    private Thread recordingThread;
    private File audioFile;

    private volatile boolean recording = false;

    // Start microphone recording
    public void startRecording() throws Exception {

        AudioFormat format = new AudioFormat(
                16000,
                16,
                1,
                true,
                false
        );

        DataLine.Info info = new DataLine.Info(
                TargetDataLine.class,
                format
        );

        if (!AudioSystem.isLineSupported(info)) {
            throw new IllegalStateException(
                    "Microphone recording format is not supported."
            );
        }

        microphone = (TargetDataLine) AudioSystem.getLine(info);

        microphone.open(format);
        microphone.start();

        audioFile = File.createTempFile(
                "krushinext_voice_",
                ".wav"
        );

        recording = true;

        recordingThread = new Thread(() -> {

            try (AudioInputStream audioStream =
                         new AudioInputStream(microphone)) {

                AudioSystem.write(
                        audioStream,
                        AudioFileFormat.Type.WAVE,
                        audioFile
                );

            } catch (IOException e) {

                if (recording) {
                    e.printStackTrace();
                }
            }

        }, "microphone-recording");

        recordingThread.setDaemon(true);
        recordingThread.start();
    }

    // Stop recording
    public File stopRecording() throws Exception {

        if (microphone == null || !recording) {
            throw new IllegalStateException(
                    "Recording has not started."
            );
        }

        recording = false;

        microphone.stop();
        microphone.close();

        recordingThread.join(5000);

        if (recordingThread.isAlive()) {
            throw new IllegalStateException(
                    "Unable to finish audio recording."
            );
        }

        if (audioFile == null
                || !audioFile.exists()
                || audioFile.length() == 0) {

            throw new IllegalStateException(
                    "No audio was recorded."
            );
        }

        return audioFile;
    }

    public boolean isRecording() {
        return recording;
    }
}