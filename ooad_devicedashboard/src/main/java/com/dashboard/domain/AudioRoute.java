package com.dashboard.domain;

public final class AudioRoute {
    private AudioDevice current;
    private AudioDevice previous;

    public synchronized AudioDevice select(boolean far) {
        AudioDevice next = far
                ? new AudioDevice("headphones", "Беспроводная гарнитура")
                : new AudioDevice("speakers", "Динамики компьютера");
        if (current == null || !current.equals(next)) {
            previous = current;
            current = next;
        }
        return current;
    }

    public synchronized AudioDevice getCurrent() {
        return current;
    }

    public synchronized AudioDevice getPrevious() {
        return previous;
    }
}
