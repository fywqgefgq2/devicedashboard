package com.dashboard.domain;

import org.mindrot.jbcrypt.BCrypt;

import java.util.Objects;

public final class User {
    private final long id;
    private final String login;
    private final String passwordHash;
    private Role role;

    public User(long id, String login, String passwordHash, Role role) {
        if (id < 0) {
            throw new IllegalArgumentException("User id cannot be negative");
        }
        this.id = id;
        this.login = requireText(login, "login");
        this.passwordHash = requireText(passwordHash, "password hash");
        this.role = Objects.requireNonNull(role, "role");
    }

    public static String hashPassword(String password) {
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Пароль должен содержать не менее 8 символов.");
        }
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }

    public long getId() {
        return id;
    }

    public String getLogin() {
        return login;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public boolean validatePassword(String password) {
        return password != null && BCrypt.checkpw(password, passwordHash);
    }

    public void setRole(Role role) {
        this.role = Objects.requireNonNull(role, "role");
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " cannot be blank");
        }
        return value;
    }
}
