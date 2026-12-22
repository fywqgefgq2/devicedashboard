package com.dashboard;

import com.dashboard.automation.AutoLockController;
import com.dashboard.automation.AudioRouter;
import com.dashboard.automation.AutomationController;
import com.dashboard.automation.MicrophoneController;
import com.dashboard.automation.RssiMonitor;
import com.dashboard.automation.WebcamController;
import com.dashboard.control.AuthController;
import com.dashboard.control.CalibrationController;
import com.dashboard.control.DeviceModeController;
import com.dashboard.control.LogController;
import com.dashboard.control.ServiceController;
import com.dashboard.control.SettingsController;
import com.dashboard.control.StatusController;
import com.dashboard.control.UserAdminController;
import com.dashboard.gateway.OSGateway;
import com.dashboard.gateway.WindowsOSGateway;
import com.dashboard.gateway.BluetoothGateway;
import com.dashboard.gateway.SimpleJavaBluetoothGateway;
import com.dashboard.persistence.LogRepository;
import com.dashboard.persistence.ProfileRepository;
import com.dashboard.persistence.SettingsRepository;
import com.dashboard.persistence.SqliteDatabase;
import com.dashboard.persistence.UserRepository;
import com.dashboard.ui.MainForm;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.nio.file.Path;
import java.util.logging.Logger;

public final class App {
    private static final Logger LOGGER = Logger.getLogger(App.class.getName());

    private App() {
    }

    public static void main(String[] args) {
        Path databasePath = Path.of(System.getProperty("user.home"), ".deviceDashboard", "panel.db");
        try {
            OSGateway osGateway = System.getProperty("os.name").startsWith("Windows")
                    ? new WindowsOSGateway()
                    : new OSGateway();
            SqliteDatabase database = new SqliteDatabase(databasePath);
            UserRepository users = new UserRepository(database);
            SettingsRepository settings = new SettingsRepository(database);
            ProfileRepository profiles = new ProfileRepository(database);
            LogRepository logs = new LogRepository(database);
            SimpleJavaBluetoothGateway simpleJavaBluetooth = new SimpleJavaBluetoothGateway();
            BluetoothGateway bluetooth = simpleJavaBluetooth.isNativeAvailable()
                    ? simpleJavaBluetooth
                    : new BluetoothGateway();
            if (bluetooth instanceof SimpleJavaBluetoothGateway) {
                LOGGER.info("Using the detected Bluetooth adapter for real BLE RSSI scanning.");
            } else {
                LOGGER.warning("No usable Bluetooth adapter was detected; using simulated RSSI.");
            }

            AuthController auth = new AuthController(users);
            RssiMonitor monitor = new RssiMonitor(settings, osGateway);
            AutomationController automation = new AutomationController(logs);
            AutoLockController autoLock = new AutoLockController(settings, osGateway, logs);
            WebcamController webcam = new WebcamController(settings, osGateway, logs);
            MicrophoneController microphone = new MicrophoneController(settings, osGateway, logs);
            AudioRouter audioRouter = new AudioRouter(settings, osGateway, logs);
            ServiceController service = new ServiceController(bluetooth, monitor, automation, autoLock,
                    webcam, microphone, audioRouter);
            StatusController status = new StatusController(osGateway, monitor);
            SettingsController settingController = new SettingsController(settings);
            CalibrationController calibration = new CalibrationController(monitor, monitor.getReading(), profiles);
            DeviceModeController deviceMode = new DeviceModeController(osGateway, status);
            UserAdminController userAdmin = new UserAdminController(auth, users);
            LogController logController = new LogController(auth, logs);

            SwingUtilities.invokeLater(() -> new MainForm(database, auth, service, status,
                    settingController, calibration, deviceMode, userAdmin, logController, bluetooth,
                    microphone).setVisible(true));
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(null,
                    "Не удалось запустить панель управления:\n" + exception.getMessage(),
                    "Ошибка запуска", JOptionPane.ERROR_MESSAGE);
            throw exception;
        }
    }
}
