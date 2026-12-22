package com.dashboard.control;

import com.dashboard.automation.RssiMonitor;
import com.dashboard.domain.CalibrationPoint;
import com.dashboard.domain.CalibrationProfile;
import com.dashboard.domain.RssiReading;
import com.dashboard.persistence.ProfileRepository;

public final class CalibrationController {
    private final RssiMonitor monitor;
    private final RssiReading reading;
    private final ProfileRepository profiles;

    public CalibrationController(RssiMonitor monitor, RssiReading reading, ProfileRepository profiles) {
        this.monitor = monitor;
        this.reading = reading;
        this.profiles = profiles;
    }

    public CalibrationProfile calibrate(CalibrationPoint point) {
        if (!monitor.isActive() || reading.getSmoothed() == 0) {
            throw new IllegalStateException("Сначала запустите службу и дождитесь измерения RSSI.");
        }
        CalibrationProfile profile = profiles.load();
        profile.setReference(point, reading.getSmoothed());
        profiles.save(profile);
        return profile;
    }
}
