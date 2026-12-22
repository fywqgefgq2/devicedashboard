package com.dashboard.automation;

import com.dashboard.domain.LogEntry;
import com.dashboard.domain.RssiThresholds;
import com.dashboard.gateway.IOSGateway;
import com.dashboard.persistence.LogRepository;
import com.dashboard.persistence.SettingsRepository;

public final class WebcamController implements IRssiListener {
    private final SettingsRepository settings;
    private final IOSGateway osGateway;
    private final LogRepository logs;
    private Boolean lastEnabled;

    public WebcamController(SettingsRepository settings, IOSGateway osGateway, LogRepository logs) {
        this.settings = settings;
        this.osGateway = osGateway;
        this.logs = logs;
    }

    public synchronized boolean handlePresence(int rssi) {
        RssiThresholds thresholds = settings.load();
        boolean enabled = thresholds.isPresent(rssi);
        if (lastEnabled == null || lastEnabled != enabled) {
            if (!osGateway.setWebcamEnabled(enabled)) {
                return false;
            }
            lastEnabled = enabled;
            logs.save(LogEntry.create("Веб-камера " + (enabled ? "включена" : "отключена") + "."));
        }
        return true;
    }

    @Override
    public void onRssiUpdate(int rssi) {
        handlePresence(rssi);
    }
}
