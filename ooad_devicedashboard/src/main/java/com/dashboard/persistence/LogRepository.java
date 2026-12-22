package com.dashboard.persistence;

import com.dashboard.domain.LogEntry;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public final class LogRepository {
    private final SqliteDatabase database;

    public LogRepository(SqliteDatabase database) {
        this.database = database;
    }

    public void save(LogEntry entry) {
        database.execute(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO system_logs(timestamp, type, message) VALUES (?, ?, ?)")) {
                statement.setString(1, entry.getTimestamp().toString());
                statement.setString(2, entry.getType());
                statement.setString(3, entry.getMessage());
                statement.executeUpdate();
            }
            return null;
        });
    }

    public List<LogEntry> findAll() {
        return database.execute(connection -> {
            List<LogEntry> entries = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT timestamp, type, message FROM system_logs ORDER BY id DESC");
                 ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    entries.add(new LogEntry(java.time.LocalDateTime.parse(result.getString("timestamp")),
                            result.getString("type"), result.getString("message")));
                }
            }
            return List.copyOf(entries);
        });
    }
}
