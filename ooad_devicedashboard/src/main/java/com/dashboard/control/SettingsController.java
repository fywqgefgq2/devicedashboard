package com.dashboard.control;

import com.dashboard.domain.RssiThresholds;
import com.dashboard.persistence.SettingsRepository;

public final class SettingsController {
    private final SettingsRepository settings;

    public SettingsController(SettingsRepository settings) {
        this.settings = settings;
    }

    public RssiThresholds getThresholds() {
        return settings.load();
    }

    public boolean saveThresholds(int upper, int lower) {
        RssiThresholds thresholds = new RssiThresholds(upper, lower);
        settings.save(thresholds);
        return true;
    }
}
