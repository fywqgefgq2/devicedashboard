package com.dashboard.domain;

import java.time.LocalDateTime;
import java.util.Objects;

public final class LogEntry {
    private final LocalDateTime timestamp;
    private final String type;
    private final String message;

    public LogEntry(LocalDateTime timestamp, String type, String message) {
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
        this.type = requireText(type, "type");
        this.message = requireText(message, "message");
    }

    public static LogEntry create(String event) {
        return new LogEntry(LocalDateTime.now(), "INFO", event);
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " cannot be blank");
        }
        return value;
    }
}
