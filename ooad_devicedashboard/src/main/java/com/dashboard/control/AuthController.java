package com.dashboard.control;

import com.dashboard.domain.Role;
import com.dashboard.domain.Session;
import com.dashboard.domain.User;
import com.dashboard.persistence.UserRepository;

import java.util.Objects;
import java.util.Optional;

public final class AuthController {
    private final UserRepository users;
    private volatile Session currentSession;

    public AuthController(UserRepository users) {
        this.users = Objects.requireNonNull(users);
    }

    public synchronized Session authorize(String login, String password) {
        if (login == null || login.isBlank() || password == null) {
            throw new IllegalArgumentException("Введите логин и пароль.");
        }
        User user = users.findByLogin(login.trim())
                .orElseThrow(() -> new IllegalArgumentException("Неверный логин или пароль."));
        if (!user.validatePassword(password)) {
            throw new IllegalArgumentException("Неверный логин или пароль.");
        }
        if (currentSession != null) {
            currentSession.invalidate();
        }
        currentSession = Session.create(user);
        return currentSession;
    }

    public synchronized User createInitialAdmin(String login, String password) {
        if (!users.findAll().isEmpty()) {
            throw new IllegalStateException("Первоначальный администратор уже создан.");
        }
        String normalizedLogin = login == null ? "" : login.trim();
        if (normalizedLogin.length() < 3) {
            throw new IllegalArgumentException("Логин должен содержать не менее 3 символов.");
        }
        User admin = new User(0, normalizedLogin, User.hashPassword(password), Role.ADMIN);
        users.save(admin);
        return users.findByLogin(normalizedLogin)
                .orElseThrow(() -> new IllegalStateException("Созданный администратор не найден."));
    }

    public synchronized boolean logout() {
        if (currentSession == null || !currentSession.isActive()) {
            currentSession = null;
            return false;
        }
        currentSession.invalidate();
        currentSession = null;
        return true;
    }

    public Optional<Session> getCurrentSession() {
        Session session = currentSession;
        if (session == null || !session.isActive()) {
            return Optional.empty();
        }
        users.findById(session.getUser().getId()).ifPresent(user -> session.getUser().setRole(user.getRole()));
        return Optional.of(session);
    }

    public boolean hasUsers() {
        return !users.findAll().isEmpty();
    }
}
