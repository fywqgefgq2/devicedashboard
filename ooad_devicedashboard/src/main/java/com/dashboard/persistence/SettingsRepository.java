package com.dashboard.persistence;

import com.dashboard.domain.RssiThresholds;
import com.dashboard.domain.AudioDevice;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;

public final class SettingsRepository {
    private final SqliteDatabase database;

    public SettingsRepository(SqliteDatabase database) {
        this.database = database;
    }

    public RssiThresholds load() {
        return database.execute(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT upper_threshold, lower_threshold FROM settings WHERE id = 1");
                 ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new IllegalStateException("RSSI settings row is missing");
                }
                return new RssiThresholds(result.getInt("upper_threshold"), result.getInt("lower_threshold"));
            }
        });
    }

    public void save(RssiThresholds thresholds) {
        database.execute(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE settings SET upper_threshold = ?, lower_threshold = ? WHERE id = 1")) {
                statement.setInt(1, thresholds.getUpper());
                statement.setInt(2, thresholds.getLower());
                if (statement.executeUpdate() != 1) {
                    throw new java.sql.SQLException("RSSI settings row is missing");
                }
            }
            return null;
        });
    }

    public Optional<AudioDevice> loadAwayMicrophone() {
        return database.execute(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT away_device_id, away_device_name FROM microphone_settings WHERE id = 1");
                 ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new IllegalStateException("Microphone settings row is missing");
                }
                String id = result.getString("away_device_id");
                String name = result.getString("away_device_name");
                return id == null || name == null ? Optional.empty() : Optional.of(new AudioDevice(id, name));
            }
        });
    }

    public void saveAwayMicrophone(AudioDevice device) {
        database.execute(connection -> {
            try (PreparedStatement statement = connection.prepareStatement("""
                    UPDATE microphone_settings
                    SET away_device_id = ?, away_device_name = ?
                    WHERE id = 1
                    """)) {
                statement.setString(1, device.id());
                statement.setString(2, device.name());
                if (statement.executeUpdate() != 1) {
                    throw new java.sql.SQLException("Microphone settings row is missing");
                }
            }
            return null;
        });
    }
}
