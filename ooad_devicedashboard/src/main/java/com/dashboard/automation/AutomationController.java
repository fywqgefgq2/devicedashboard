package com.dashboard.automation;

import com.dashboard.domain.LogEntry;
import com.dashboard.persistence.LogRepository;

public final class AutomationController implements IRssiListener {
    private final LogRepository logs;

    public AutomationController(LogRepository logs) {
        this.logs = logs;
    }

    @Override
    public void onRssiUpdate(int rssi) {
        if (rssi < -127 || rssi > 20) {
            logs.save(new LogEntry(java.time.LocalDateTime.now(), "WARN",
                    "Bluetooth gateway reported invalid RSSI: " + rssi));
        }
    }
}
