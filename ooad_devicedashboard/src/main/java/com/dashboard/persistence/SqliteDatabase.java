package com.dashboard.persistence;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class SqliteDatabase implements AutoCloseable {
    @FunctionalInterface
    public interface SqlWork<T> {
        T execute(Connection connection) throws SQLException;
    }

    private final Connection connection;

    public SqliteDatabase(Path path) {
        try {
            Path parent = path.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            connection = DriverManager.getConnection("jdbc:sqlite:" + path.toAbsolutePath());
            initializeSchema();
        } catch (IOException | SQLException exception) {
            throw new DataAccessException("Could not open SQLite database at " + path, exception);
        }
    }

    public SqliteDatabase(String jdbcUrl) {
        try {
            connection = DriverManager.getConnection(jdbcUrl);
            initializeSchema();
        } catch (SQLException exception) {
            throw new DataAccessException("Could not open SQLite database", exception);
        }
    }

    public synchronized <T> T execute(SqlWork<T> work) {
        try {
            return work.execute(connection);
        } catch (SQLException exception) {
            throw new DataAccessException("SQLite operation failed: " + exception.getMessage(), exception);
        }
    }

    private void initializeSchema() throws SQLException {
        synchronized (this) {
            try (Statement statement = connection.createStatement()) {
                statement.execute("""
                        CREATE TABLE IF NOT EXISTS users (
                          id INTEGER PRIMARY KEY AUTOINCREMENT,
                          login TEXT NOT NULL UNIQUE,
                          password_hash TEXT NOT NULL,
                          role TEXT NOT NULL CHECK (role IN ('USER', 'ADMIN'))
                        )
                        """);
                statement.execute("""
                        CREATE TABLE IF NOT EXISTS settings (
                          id INTEGER PRIMARY KEY CHECK (id = 1),
                          upper_threshold INTEGER NOT NULL,
                          lower_threshold INTEGER NOT NULL
                        )
                        """);
                statement.execute("""
                        INSERT OR IGNORE INTO settings(id, upper_threshold, lower_threshold)
                        VALUES (1, -55, -75)
                        """);
                statement.execute("""
                        CREATE TABLE IF NOT EXISTS microphone_settings (
                          id INTEGER PRIMARY KEY CHECK (id = 1),
                          away_device_id TEXT,
                          away_device_name TEXT
                        )
                        """);
                statement.execute("""
                        INSERT OR IGNORE INTO microphone_settings(id, away_device_id, away_device_name)
                        VALUES (1, NULL, NULL)
                        """);
                statement.execute("""
                        CREATE TABLE IF NOT EXISTS calibration (
                          id INTEGER PRIMARY KEY CHECK (id = 1),
                          desk_rssi INTEGER,
                          away_rssi INTEGER
                        )
                        """);
                statement.execute("""
                        CREATE TABLE IF NOT EXISTS system_logs (
                          id INTEGER PRIMARY KEY AUTOINCREMENT,
                          timestamp TEXT NOT NULL,
                          type TEXT NOT NULL,
                          message TEXT NOT NULL
                        )
                        """);
            }
        }
    }

    @Override
    public synchronized void close() {
        try {
            connection.close();
        } catch (SQLException exception) {
            throw new DataAccessException("Could not close SQLite database", exception);
        }
    }
}
