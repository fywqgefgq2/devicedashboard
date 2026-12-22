package com.dashboard.domain;

public final class RssiThresholds {
    private int upper;
    private int lower;

    public RssiThresholds(int upper, int lower) {
        update(upper, lower);
    }

    public int getUpper() {
        return upper;
    }

    public int getLower() {
        return lower;
    }

    public PresenceState compare(int smoothed) {
        if (isPresent(smoothed)) {
            return PresenceState.PRESENT;
        }
        return isBelowCritical(smoothed) ? PresenceState.AWAY : PresenceState.TRANSITIONING;
    }

    public PresenceState compare(DeviceSnapshot snapshot) {
        return compare(snapshot.getRssi());
    }

    public boolean isBelowCritical(int rssi) {
        return rssi <= lower;
    }

    public boolean isPresent(int rssi) {
        return rssi >= upper;
    }

    public boolean isFarFromPc(int rssi) {
        return rssi <= lower;
    }

    public boolean validate(int upper, int lower) {
        return upper >= -127 && upper <= 20 && lower >= -127 && lower <= 20 && lower < upper;
    }

    public void update(int upper, int lower) {
        if (!validate(upper, lower)) {
            throw new IllegalArgumentException("Порог «рядом» должен быть выше порога «далеко».");
        }
        this.upper = upper;
        this.lower = lower;
    }
}
