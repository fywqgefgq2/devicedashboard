package com.dashboard.domain;

public final class DeviceSnapshot {
    private boolean micMuted;
    private boolean webcamEnabled;
    private String audioOutput;
    private String microphoneInput;
    private int rssi;
    private boolean workstationLocked;

    public DeviceSnapshot(boolean micMuted, boolean webcamEnabled, String audioOutput) {
        this(micMuted, webcamEnabled, audioOutput, 0, false);
    }

    public DeviceSnapshot(boolean micMuted, boolean webcamEnabled, String audioOutput,
                          int rssi, boolean workstationLocked) {
        this(micMuted, webcamEnabled, audioOutput, "Микрофон компьютера", rssi, workstationLocked);
    }

    public DeviceSnapshot(boolean micMuted, boolean webcamEnabled, String audioOutput,
                          String microphoneInput, int rssi, boolean workstationLocked) {
        this.micMuted = micMuted;
        this.webcamEnabled = webcamEnabled;
        this.audioOutput = audioOutput == null ? "Default" : audioOutput;
        this.microphoneInput = microphoneInput == null ? "Default" : microphoneInput;
        this.rssi = rssi;
        this.workstationLocked = workstationLocked;
    }

    public boolean isMicMuted() {
        return micMuted;
    }

    public void setMicMuted(boolean micMuted) {
        this.micMuted = micMuted;
    }

    public boolean isWebcamEnabled() {
        return webcamEnabled;
    }

    public void setWebcamEnabled(boolean webcamEnabled) {
        this.webcamEnabled = webcamEnabled;
    }

    public String getAudioOutput() {
        return audioOutput;
    }

    public void setAudioOutput(String audioOutput) {
        if (audioOutput == null || audioOutput.isBlank()) {
            throw new IllegalArgumentException("Audio output cannot be blank");
        }
        this.audioOutput = audioOutput;
    }

    public String getMicrophoneInput() {
        return microphoneInput;
    }

    public void setMicrophoneInput(String microphoneInput) {
        if (microphoneInput == null || microphoneInput.isBlank()) {
            throw new IllegalArgumentException("Microphone input cannot be blank");
        }
        this.microphoneInput = microphoneInput;
    }

    public int getRssi() {
        return rssi;
    }

    public void setRssi(int rssi) {
        this.rssi = rssi;
    }

    public boolean isWorkstationLocked() {
        return workstationLocked;
    }

    public void setWorkstationLocked(boolean workstationLocked) {
        this.workstationLocked = workstationLocked;
    }
}
