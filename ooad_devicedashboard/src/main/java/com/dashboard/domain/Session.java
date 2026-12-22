package com.dashboard.domain;

import java.time.LocalDateTime;
import java.util.Objects;

public final class Session {
    private final User user;
    private final LocalDateTime startedAt;
    private boolean active = true;

    public Session(User user) {
        this.user = Objects.requireNonNull(user, "user");
        this.startedAt = LocalDateTime.now();
    }

    public static Session create(User user) {
        return new Session(user);
    }

    public User getUser() {
        return user;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public boolean isAdmin() {
        return active && user.getRole() == Role.ADMIN;
    }

    public boolean isActive() {
        return active;
    }

    public void invalidate() {
        active = false;
    }
}
