package com.dashboard.automation;

import com.dashboard.domain.AudioDevice;
import com.dashboard.domain.AudioRoute;
import com.dashboard.domain.LogEntry;
import com.dashboard.domain.PresenceState;
import com.dashboard.domain.RssiThresholds;
import com.dashboard.gateway.IOSGateway;
import com.dashboard.persistence.LogRepository;
import com.dashboard.persistence.SettingsRepository;

public final class AudioRouter implements IRssiListener {
    private final SettingsRepository settings;
    private final IOSGateway osGateway;
    private final LogRepository logs;
    private final AudioRoute route = new AudioRoute();
    private AudioDevice lastRouted;
    private boolean away;

    public AudioRouter(SettingsRepository settings, IOSGateway osGateway, LogRepository logs) {
        this.settings = settings;
        this.osGateway = osGateway;
        this.logs = logs;
    }

    public synchronized boolean handleDistance(int rssi) {
        RssiThresholds thresholds = settings.load();
        PresenceState presence = thresholds.compare(rssi);
        if (presence == PresenceState.AWAY) {
            away = true;
        } else if (presence == PresenceState.PRESENT) {
            away = false;
        }
        AudioDevice selected = route.select(away);
        if (selected.equals(lastRouted)) {
            return true;
        }
        if (!osGateway.setDefaultAudio(selected.name())) {
            return false;
        }
        lastRouted = selected;
        logs.save(LogEntry.create("Выбран аудиовыход: " + selected.name() + "."));
        return true;
    }

    public AudioRoute getRoute() {
        return route;
    }

    @Override
    public void onRssiUpdate(int rssi) {
        handleDistance(rssi);
    }
}
