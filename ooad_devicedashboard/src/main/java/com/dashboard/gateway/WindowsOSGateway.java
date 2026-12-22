package com.dashboard.gateway;

import com.dashboard.domain.AudioDevice;

import java.util.List;

public final class WindowsOSGateway extends OSGateway {
    private final WindowsAudioDeviceCmdlets audioDevices = new WindowsAudioDeviceCmdlets();
    private AudioDevice defaultMicrophone;

    public WindowsOSGateway() {
        defaultMicrophone = audioDevices.getDefaultRecordingDevice();
        super.setDefaultMicrophone(defaultMicrophone);
    }

    @Override
    public synchronized List<AudioDevice> listMicrophones() {
        return audioDevices.listRecordingDevices();
    }

    @Override
    public synchronized AudioDevice getDefaultMicrophone() {
        return defaultMicrophone;
    }

    @Override
    public synchronized boolean setDefaultMicrophone(AudioDevice device) {
        if (device == null) {
            throw new IllegalArgumentException("Microphone device is required");
        }
        AudioDevice available = listMicrophones().stream()
                .filter(candidate -> candidate.id().equals(device.id()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "The selected recording device is no longer available: " + device.name()));
        audioDevices.setDefaultRecordingDevice(available);
        defaultMicrophone = available;
        return super.setDefaultMicrophone(available);
    }
}
