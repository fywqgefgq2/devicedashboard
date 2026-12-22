package com.dashboard.domain;

import java.util.EnumMap;
import java.util.Map;

public final class CalibrationProfile {
    private final Map<CalibrationPoint, Integer> references = new EnumMap<>(CalibrationPoint.class);

    public CalibrationProfile() {
    }

    public CalibrationProfile(Integer deskRssi, Integer awayRssi) {
        if (deskRssi != null) {
            setReference(CalibrationPoint.DESK, deskRssi);
        }
        if (awayRssi != null) {
            setReference(CalibrationPoint.AWAY, awayRssi);
        }
    }

    public Integer getDeskRssi() {
        return references.get(CalibrationPoint.DESK);
    }

    public Integer getAwayRssi() {
        return references.get(CalibrationPoint.AWAY);
    }

    public void setReference(CalibrationPoint point, int rssi) {
        if (rssi < -127 || rssi > 20) {
            throw new IllegalArgumentException("RSSI must be between -127 and 20 dBm");
        }
        references.put(point, rssi);
    }
}
