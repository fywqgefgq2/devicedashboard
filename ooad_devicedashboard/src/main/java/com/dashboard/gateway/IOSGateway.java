package com.dashboard.gateway;

import com.dashboard.domain.DeviceMode;
import com.dashboard.domain.DeviceSnapshot;
import com.dashboard.domain.AudioDevice;

import java.util.List;

public interface IOSGateway {
    boolean lockWorkstation();

    boolean setWebcamEnabled(boolean enabled);

    boolean setMicrophoneMuted(boolean muted);

    List<AudioDevice> listMicrophones();

    AudioDevice getDefaultMicrophone();

    boolean setDefaultMicrophone(AudioDevice device);

    boolean setDefaultAudio(String device);

    DeviceSnapshot requestDeviceStates();

    boolean sendCommand(DeviceMode mode);
}
