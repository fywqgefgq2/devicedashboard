package com.dashboard.persistence;

import com.dashboard.domain.CalibrationProfile;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

public final class ProfileRepository {
    private final SqliteDatabase database;

    public ProfileRepository(SqliteDatabase database) {
        this.database = database;
    }

    public void save(CalibrationProfile profile) {
        database.execute(connection -> {
            try (PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO calibration(id, desk_rssi, away_rssi) VALUES (1, ?, ?)
                    ON CONFLICT(id) DO UPDATE SET desk_rssi = excluded.desk_rssi,
                                                  away_rssi = excluded.away_rssi
                    """)) {
                setNullableInteger(statement, 1, profile.getDeskRssi());
                setNullableInteger(statement, 2, profile.getAwayRssi());
                statement.executeUpdate();
            }
            return null;
        });
    }

    public CalibrationProfile load() {
        return database.execute(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT desk_rssi, away_rssi FROM calibration WHERE id = 1");
                 ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? new CalibrationProfile(nullableInteger(result, "desk_rssi"),
                        nullableInteger(result, "away_rssi"))
                        : new CalibrationProfile();
            }
        });
    }

    private static void setNullableInteger(PreparedStatement statement, int index, Integer value)
            throws java.sql.SQLException {
        if (value == null) {
            statement.setNull(index, java.sql.Types.INTEGER);
        } else {
            statement.setInt(index, value);
        }
    }

    private static Integer nullableInteger(ResultSet result, String column) throws java.sql.SQLException {
        int value = result.getInt(column);
        return result.wasNull() ? null : value;
    }
}
