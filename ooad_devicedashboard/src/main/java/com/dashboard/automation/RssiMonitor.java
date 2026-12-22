package com.dashboard.automation;

import com.dashboard.domain.PresenceState;
import com.dashboard.domain.DeviceSnapshot;
import com.dashboard.domain.RssiReading;
import com.dashboard.domain.RssiThresholds;
import com.dashboard.gateway.OSGateway;
import com.dashboard.persistence.SettingsRepository;

import java.util.Objects;

public final class RssiMonitor implements IRssiListener {
    private final SettingsRepository settingsRepository;
    private final OSGateway osGateway;
    private final RssiReading reading = new RssiReading();
    private volatile boolean active;
    private volatile PresenceState presence = PresenceState.PRESENT;

    public RssiMonitor(SettingsRepository settingsRepository, OSGateway osGateway) {
        this.settingsRepository = Objects.requireNonNull(settingsRepository);
        this.osGateway = Objects.requireNonNull(osGateway);
    }

    public synchronized PresenceState processRssi(int rssi) {
        reading.addSample(rssi);
        int smoothed = reading.getSmoothed();
        RssiThresholds thresholds = settingsRepository.load();
        DeviceSnapshot snapshot = osGateway.requestDeviceStates();
        snapshot.setRssi(smoothed);
        presence = thresholds.compare(snapshot);
        osGateway.setObservedRssi(smoothed);
        return presence;
    }

    @Override
    public void onRssiUpdate(int rssi) {
        if (active) {
            processRssi(rssi);
        }
    }

    public void resume() {
        active = true;
    }

    public void pause() {
        active = false;
    }

    public PresenceState getPresence() {
        return presence;
    }

    public int getSmoothedRssi() {
        return reading.getSmoothed();
    }

    public int getLatestRssi() {
        return reading.getLatest();
    }

    public RssiReading getReading() {
        return reading;
    }

    public boolean isActive() {
        return active;
    }
}
