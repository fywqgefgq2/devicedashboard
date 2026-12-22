package com.dashboard.control;

import com.dashboard.domain.Role;
import com.dashboard.domain.Session;
import com.dashboard.domain.User;
import com.dashboard.persistence.UserRepository;

import java.util.List;

public final class UserAdminController {
    private final AuthController auth;
    private final UserRepository users;

    public UserAdminController(AuthController auth, UserRepository users) {
        this.auth = auth;
        this.users = users;
    }

    public List<User> getUsers() {
        requireAdmin();
        return users.findAll();
    }

    public boolean setRole(long userId, Role role) {
        requireAdmin();
        User user = users.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден."));
        if (user.getRole() == Role.ADMIN && role != Role.ADMIN) {
            long adminCount = users.findAll().stream().filter(candidate -> candidate.getRole() == Role.ADMIN).count();
            if (adminCount <= 1) {
                throw new IllegalStateException("Нельзя снять роль у последнего администратора.");
            }
        }
        user.setRole(role);
        users.save(user);
        return true;
    }

    private void requireAdmin() {
        Session session = auth.getCurrentSession()
                .orElseThrow(() -> new SecurityException("Требуется авторизация."));
        if (!session.isAdmin()) {
            throw new SecurityException("Действие доступно только администратору.");
        }
    }
}
