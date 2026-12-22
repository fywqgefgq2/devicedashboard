package com.dashboard.persistence;

import com.dashboard.domain.Role;
import com.dashboard.domain.User;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class UserRepository {
    private final SqliteDatabase database;

    public UserRepository(SqliteDatabase database) {
        this.database = database;
    }

    public Optional<User> findByLogin(String login) {
        return database.execute(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT id, login, password_hash, role FROM users WHERE login = ?")) {
                statement.setString(1, login);
                try (ResultSet result = statement.executeQuery()) {
                    return result.next() ? Optional.of(readUser(result)) : Optional.empty();
                }
            }
        });
    }

    public Optional<User> findById(long userId) {
        return database.execute(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT id, login, password_hash, role FROM users WHERE id = ?")) {
                statement.setLong(1, userId);
                try (ResultSet result = statement.executeQuery()) {
                    return result.next() ? Optional.of(readUser(result)) : Optional.empty();
                }
            }
        });
    }

    public List<User> findAll() {
        return database.execute(connection -> {
            List<User> users = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT id, login, password_hash, role FROM users ORDER BY login");
                 ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    users.add(readUser(result));
                }
            }
            return List.copyOf(users);
        });
    }

    public void save(User user) {
        database.execute(connection -> {
            if (user.getId() == 0) {
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO users(login, password_hash, role) VALUES (?, ?, ?)")) {
                    statement.setString(1, user.getLogin());
                    statement.setString(2, user.getPasswordHash());
                    statement.setString(3, user.getRole().name());
                    statement.executeUpdate();
                }
            } else {
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE users SET password_hash = ?, role = ? WHERE id = ?")) {
                    statement.setString(1, user.getPasswordHash());
                    statement.setString(2, user.getRole().name());
                    statement.setLong(3, user.getId());
                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("No user found with id " + user.getId());
                    }
                }
            }
            return null;
        });
    }

    private static User readUser(ResultSet result) throws SQLException {
        return new User(result.getLong("id"), result.getString("login"),
                result.getString("password_hash"), Role.valueOf(result.getString("role")));
    }
}
