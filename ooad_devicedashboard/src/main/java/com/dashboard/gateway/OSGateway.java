package com.dashboard.gateway;

import com.dashboard.domain.DeviceMode;
import com.dashboard.domain.DeviceSnapshot;
import com.dashboard.domain.AudioDevice;

import java.util.List;

public class OSGateway implements IOSGateway {
    private boolean locked;
    private boolean webcamEnabled = true;
    private boolean microphoneMuted;
    private AudioDevice microphoneInput = new AudioDevice("computer-microphone", "Микрофон компьютера");
    private String audioOutput = "Динамики компьютера";
    private int rssi;

    @Override
    public synchronized boolean lockWorkstation() {
        locked = true;
        return true;
    }

    @Override
    public synchronized boolean setWebcamEnabled(boolean enabled) {
        webcamEnabled = enabled;
        return true;
    }

    @Override
    public synchronized boolean setMicrophoneMuted(boolean muted) {
        microphoneMuted = muted;
        return true;
    }

    @Override
    public synchronized List<AudioDevice> listMicrophones() {
        return List.of(
                new AudioDevice("computer-microphone", "Микрофон компьютера"),
                new AudioDevice("headset-microphone", "Микрофон гарнитуры"));
    }

    @Override
    public synchronized AudioDevice getDefaultMicrophone() {
        return microphoneInput;
    }

    @Override
    public synchronized boolean setDefaultMicrophone(AudioDevice device) {
        if (device == null) {
            throw new IllegalArgumentException("Microphone device is required");
        }
        microphoneInput = device;
        return true;
    }

    @Override
    public synchronized boolean setDefaultAudio(String device) {
        if (device == null || device.isBlank()) {
            throw new IllegalArgumentException("Audio device name is required");
        }
        audioOutput = device;
        return true;
    }

    @Override
    public synchronized DeviceSnapshot requestDeviceStates() {
        return new DeviceSnapshot(microphoneMuted, webcamEnabled, audioOutput,
                microphoneInput.name(), rssi, locked);
    }

    @Override
    public synchronized boolean sendCommand(DeviceMode mode) {
        return switch (mode) {
            case MIC_OFF -> setMicrophoneMuted(true);
            case WEBCAM_OFF -> setWebcamEnabled(false);
            case HEADPHONES -> setDefaultAudio("Беспроводная гарнитура");
        };
    }

    public synchronized void setObservedRssi(int rssi) {
        this.rssi = rssi;
    }
}
