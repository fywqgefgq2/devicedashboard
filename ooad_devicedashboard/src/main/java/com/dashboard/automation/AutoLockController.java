package com.dashboard.automation;

import com.dashboard.domain.LogEntry;
import com.dashboard.domain.RssiThresholds;
import com.dashboard.gateway.IOSGateway;
import com.dashboard.persistence.LogRepository;
import com.dashboard.persistence.SettingsRepository;

public final class AutoLockController implements IRssiListener {
    private final SettingsRepository settings;
    private final IOSGateway osGateway;
    private final LogRepository logs;
    private boolean lockedForAway;

    public AutoLockController(SettingsRepository settings, IOSGateway osGateway, LogRepository logs) {
        this.settings = settings;
        this.osGateway = osGateway;
        this.logs = logs;
    }

    public synchronized boolean handleRssi(int rssi) {
        RssiThresholds thresholds = settings.load();
        boolean away = thresholds.isBelowCritical(rssi);
        if (away && !lockedForAway) {
            boolean success = osGateway.lockWorkstation();
            if (success) {
                lockedForAway = true;
                logs.save(LogEntry.create("Рабочая станция заблокирована: пользователь далеко."));
            }
            return success;
        }
        if (!away) {
            lockedForAway = false;
        }
        return true;
    }

    @Override
    public void onRssiUpdate(int rssi) {
        handleRssi(rssi);
    }
}
