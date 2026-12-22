package com.dashboard;

import com.dashboard.automation.AutoLockController;
import com.dashboard.automation.AudioRouter;
import com.dashboard.automation.AutomationController;
import com.dashboard.automation.MicrophoneController;
import com.dashboard.automation.RssiMonitor;
import com.dashboard.automation.WebcamController;
import com.dashboard.control.AuthController;
import com.dashboard.control.ServiceController;
import com.dashboard.control.UserAdminController;
import com.dashboard.domain.CalibrationPoint;
import com.dashboard.domain.CalibrationProfile;
import com.dashboard.domain.LogEntry;
import com.dashboard.domain.PresenceState;
import com.dashboard.domain.RssiReading;
import com.dashboard.domain.RssiThresholds;
import com.dashboard.domain.Role;
import com.dashboard.domain.User;
import com.dashboard.gateway.OSGateway;
import com.dashboard.gateway.BluetoothGateway;
import com.dashboard.persistence.LogRepository;
import com.dashboard.persistence.ProfileRepository;
import com.dashboard.persistence.SettingsRepository;
import com.dashboard.persistence.SqliteDatabase;
import com.dashboard.persistence.UserRepository;
import org.junit.Test;

import static org.junit.Assert.*;

public class AppTest {
    @Test
    public void thresholdsAndSignalSmoothingUseConfiguredBounds() {
        RssiThresholds thresholds = new RssiThresholds(-55, -75);
        assertEquals(PresenceState.PRESENT, thresholds.compare(-50));
        assertEquals(PresenceState.TRANSITIONING, thresholds.compare(-60));
        assertEquals(PresenceState.AWAY, thresholds.compare(-80));
        assertTrue(thresholds.isBelowCritical(-80));
        assertFalse(thresholds.isBelowCritical(-70));
        assertFalse(thresholds.validate(-75, -55));

        RssiReading reading = new RssiReading();
        reading.addSample(-50);
        reading.addSample(-70);
        assertEquals(-60, reading.getSmoothed());
    }

    @Test
    public void repositoriesPersistSettingsCalibrationLogsAndBcryptUsers() {
        try (SqliteDatabase database = new SqliteDatabase("jdbc:sqlite::memory:")) {
            UserRepository users = new UserRepository(database);
            SettingsRepository settings = new SettingsRepository(database);
            ProfileRepository profiles = new ProfileRepository(database);
            LogRepository logs = new LogRepository(database);

            User user = new User(0, "alice", User.hashPassword("secure-password"), Role.ADMIN);
            users.save(user);
            User loadedUser = users.findByLogin("alice").orElseThrow();
            assertTrue(loadedUser.validatePassword("secure-password"));
            assertFalse(loadedUser.validatePassword("wrong-password"));

            settings.save(new RssiThresholds(-52, -78));
            assertEquals(-52, settings.load().getUpper());
            assertEquals(-78, settings.load().getLower());

            CalibrationProfile profile = new CalibrationProfile();
            profile.setReference(CalibrationPoint.DESK, -48);
            profile.setReference(CalibrationPoint.AWAY, -86);
            profiles.save(profile);
            assertEquals(Integer.valueOf(-48), profiles.load().getDeskRssi());
            assertEquals(Integer.valueOf(-86), profiles.load().getAwayRssi());

            logs.save(LogEntry.create("test event"));
            assertEquals("test event", logs.findAll().get(0).getMessage());
        }
    }

    @Test
    public void adminCanManageRolesAndLogoutInvalidatesSession() {
        try (SqliteDatabase database = new SqliteDatabase("jdbc:sqlite::memory:")) {
            UserRepository users = new UserRepository(database);
            AuthController auth = new AuthController(users);
            auth.createInitialAdmin("admin", "secure-password");
            users.save(new User(0, "operator", User.hashPassword("operator-password"), Role.USER));
            auth.authorize("admin", "secure-password");

            UserAdminController admin = new UserAdminController(auth, users);
            assertEquals(2, admin.getUsers().size());
            assertTrue(admin.setRole(users.findByLogin("operator").orElseThrow().getId(), Role.ADMIN));
            assertEquals(Role.ADMIN, users.findByLogin("operator").orElseThrow().getRole());
            assertTrue(admin.setRole(users.findByLogin("admin").orElseThrow().getId(), Role.USER));
            assertThrows(SecurityException.class, admin::getUsers);
            assertTrue(auth.logout());
            assertTrue(auth.getCurrentSession().isEmpty());
            assertThrows(SecurityException.class, admin::getUsers);
        }
    }

    @Test
    public void automationControllersApplyDeviceStateThroughOsGateway() {
        try (SqliteDatabase database = new SqliteDatabase("jdbc:sqlite::memory:")) {
            SettingsRepository settings = new SettingsRepository(database);
            LogRepository logs = new LogRepository(database);
            OSGateway gateway = new OSGateway();

            assertTrue(new AutoLockController(settings, gateway, logs).handleRssi(-80));
            assertTrue(gateway.requestDeviceStates().isWorkstationLocked());
            assertTrue(new WebcamController(settings, gateway, logs).handlePresence(-80));
            assertFalse(gateway.requestDeviceStates().isWebcamEnabled());
            MicrophoneController microphone = new MicrophoneController(settings, gateway, logs);
            assertTrue(microphone.setAwayMicrophone(gateway.listMicrophones().get(1)));
            assertEquals("headset-microphone", settings.loadAwayMicrophone().orElseThrow().id());
            assertTrue(microphone.handlePresence(-80));
            assertEquals("Микрофон гарнитуры", gateway.requestDeviceStates().getMicrophoneInput());
            assertFalse(gateway.requestDeviceStates().isMicMuted());
            assertTrue(microphone.handlePresence(-45));
            assertEquals("Микрофон компьютера", gateway.requestDeviceStates().getMicrophoneInput());
            assertTrue(new AudioRouter(settings, gateway, logs).handleDistance(-80));
            assertEquals("Беспроводная гарнитура", gateway.requestDeviceStates().getAudioOutput());
        }
    }

    @Test
    public void serviceStartsAndStopsRssiProcessingAndAutomation() {
        try (SqliteDatabase database = new SqliteDatabase("jdbc:sqlite::memory:")) {
            SettingsRepository settings = new SettingsRepository(database);
            LogRepository logs = new LogRepository(database);
            OSGateway osGateway = new OSGateway();
            BluetoothGateway bluetooth = new BluetoothGateway();
            RssiMonitor monitor = new RssiMonitor(settings, osGateway);
            ServiceController service = new ServiceController(bluetooth, monitor,
                    new AutomationController(logs),
                    new AutoLockController(settings, osGateway, logs),
                    new WebcamController(settings, osGateway, logs),
                    new MicrophoneController(settings, osGateway, logs),
                    new AudioRouter(settings, osGateway, logs));

            assertEquals(com.dashboard.domain.ServiceStatus.ACTIVE, service.startService().getStatus());
            bluetooth.onRssiUpdate(-45);
            assertEquals(PresenceState.PRESENT, monitor.getPresence());
            assertEquals(com.dashboard.domain.ServiceStatus.ACTIVE,
                    service.getDeviceState().getStatus());

            assertEquals(com.dashboard.domain.ServiceStatus.STOPPED, service.stopService().getStatus());
            assertFalse(monitor.isActive());
            assertEquals(com.dashboard.domain.ServiceStatus.STOPPED,
                    service.getDeviceState().getStatus());
        }
    }

    @Test
    public void serviceUsesSmoothedRssiAndStopsAllDeviceAutomation() {
        try (SqliteDatabase database = new SqliteDatabase("jdbc:sqlite::memory:")) {
            SettingsRepository settings = new SettingsRepository(database);
            LogRepository logs = new LogRepository(database);
            OSGateway osGateway = new OSGateway();
            BluetoothGateway bluetooth = new BluetoothGateway();
            RssiMonitor monitor = new RssiMonitor(settings, osGateway);
            MicrophoneController microphone = new MicrophoneController(settings, osGateway, logs);
            assertTrue(microphone.setAwayMicrophone(osGateway.listMicrophones().get(1)));
            ServiceController service = new ServiceController(bluetooth, monitor,
                    new AutomationController(logs),
                    new AutoLockController(settings, osGateway, logs),
                    new WebcamController(settings, osGateway, logs),
                    microphone,
                    new AudioRouter(settings, osGateway, logs));

            service.startService();
            for (int i = 0; i < 8; i++) {
                bluetooth.onRssiUpdate(-60);
            }
            assertEquals(PresenceState.TRANSITIONING, monitor.getPresence());
            assertEquals("Микрофон компьютера",
                    osGateway.requestDeviceStates().getMicrophoneInput());

            for (int i = 0; i < 8; i++) {
                bluetooth.onRssiUpdate(-80);
            }
            assertEquals(PresenceState.AWAY, monitor.getPresence());
            assertEquals("Микрофон гарнитуры",
                    osGateway.requestDeviceStates().getMicrophoneInput());
            assertEquals("Беспроводная гарнитура",
                    osGateway.requestDeviceStates().getAudioOutput());

            for (int i = 0; i < 8; i++) {
                bluetooth.onRssiUpdate(-60);
            }
            assertEquals(PresenceState.TRANSITIONING, monitor.getPresence());
            assertEquals("Микрофон гарнитуры",
                    osGateway.requestDeviceStates().getMicrophoneInput());
            assertEquals("Беспроводная гарнитура",
                    osGateway.requestDeviceStates().getAudioOutput());

            for (int i = 0; i < 8; i++) {
                bluetooth.onRssiUpdate(-50);
            }
            assertEquals(PresenceState.PRESENT, monitor.getPresence());
            assertEquals("Микрофон компьютера",
                    osGateway.requestDeviceStates().getMicrophoneInput());
            assertEquals("Динамики компьютера",
                    osGateway.requestDeviceStates().getAudioOutput());

            for (int i = 0; i < 8; i++) {
                bluetooth.onRssiUpdate(-80);
            }
            assertEquals(PresenceState.AWAY, monitor.getPresence());
            service.stopService();
            bluetooth.onRssiUpdate(-45);
            assertEquals("Микрофон гарнитуры",
                    osGateway.requestDeviceStates().getMicrophoneInput());
            assertEquals("Беспроводная гарнитура",
                    osGateway.requestDeviceStates().getAudioOutput());
        }
    }

    @Test
    public void rssiAdjustmentChangesOnlySubsequentIncomingSamples() {
        try (SqliteDatabase database = new SqliteDatabase("jdbc:sqlite::memory:")) {
            SettingsRepository settings = new SettingsRepository(database);
            LogRepository logs = new LogRepository(database);
            OSGateway osGateway = new OSGateway();
            BluetoothGateway bluetooth = new BluetoothGateway() {
                @Override
                public synchronized void start() {
                }

                @Override
                public void stop() {
                }
            };
            RssiMonitor monitor = new RssiMonitor(settings, osGateway);
            ServiceController service = new ServiceController(bluetooth, monitor,
                    new AutomationController(logs),
                    new AutoLockController(settings, osGateway, logs),
                    new WebcamController(settings, osGateway, logs),
                    new MicrophoneController(settings, osGateway, logs),
                    new AudioRouter(settings, osGateway, logs));

            service.startService();
            bluetooth.onRssiUpdate(-55);
            assertEquals(-55, monitor.getLatestRssi());

            service.setRssiAdjustmentDb(-20);
            assertEquals(-55, monitor.getLatestRssi());

            bluetooth.onRssiUpdate(-55);
            assertEquals(-75, monitor.getLatestRssi());

            service.setRssiAdjustmentDb(0);
            bluetooth.onRssiUpdate(-55);
            assertEquals(-55, monitor.getLatestRssi());

            assertThrows(IllegalArgumentException.class, () -> service.setRssiAdjustmentDb(-31));
            service.stopService();
        }
    }
}
