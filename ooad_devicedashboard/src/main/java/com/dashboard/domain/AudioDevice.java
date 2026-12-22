package com.dashboard.domain;

public record AudioDevice(String id, String name) {
    public AudioDevice {
        if (id == null || id.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Audio device id and name are required");
        }
    }
}
