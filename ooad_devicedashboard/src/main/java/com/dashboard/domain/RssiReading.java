package com.dashboard.domain;

import java.util.ArrayDeque;
import java.util.Deque;

public final class RssiReading {
    private static final int SAMPLE_LIMIT = 8;
    private final Deque<Integer> samples = new ArrayDeque<>();

    public synchronized void addSample(int rssi) {
        if (rssi < -127 || rssi > 20) {
            throw new IllegalArgumentException("RSSI must be between -127 and 20 dBm");
        }
        if (samples.size() == SAMPLE_LIMIT) {
            samples.removeFirst();
        }
        samples.addLast(rssi);
    }

    public synchronized int getSmoothed() {
        if (samples.isEmpty()) {
            return 0;
        }
        return (int) Math.round(samples.stream().mapToInt(Integer::intValue).average().orElse(0));
    }

    public synchronized int getLatest() {
        return samples.isEmpty() ? 0 : samples.getLast();
    }

    public synchronized void update(DeviceSnapshot snapshot) {
        addSample(snapshot.getRssi());
    }
}
