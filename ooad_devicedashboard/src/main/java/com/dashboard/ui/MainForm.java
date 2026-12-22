package com.dashboard.ui;

import com.dashboard.control.AuthController;
import com.dashboard.control.CalibrationController;
import com.dashboard.control.DeviceModeController;
import com.dashboard.control.LogController;
import com.dashboard.automation.MicrophoneController;
import com.dashboard.control.ServiceController;
import com.dashboard.control.SettingsController;
import com.dashboard.control.StatusController;
import com.dashboard.control.UserAdminController;
import com.dashboard.domain.Session;
import com.dashboard.gateway.BluetoothGateway;
import com.dashboard.persistence.SqliteDatabase;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public final class MainForm extends JFrame {
    private final SqliteDatabase database;
    private final AuthController auth;
    private final ServiceController service;
    private final StatusController status;
    private final SettingsController settings;
    private final CalibrationController calibration;
    private final DeviceModeController deviceMode;
    private final UserAdminController userAdmin;
    private final LogController logs;
    private final BluetoothGateway bluetooth;
    private final MicrophoneController microphone;

    public MainForm(SqliteDatabase database, AuthController auth, ServiceController service,
                    StatusController status, SettingsController settings, CalibrationController calibration,
                    DeviceModeController deviceMode, UserAdminController userAdmin, LogController logs,
                    BluetoothGateway bluetooth, MicrophoneController microphone) {
        super("Панель управления устройствами");
        this.database = database;
        this.auth = auth;
        this.service = service;
        this.status = status;
        this.settings = settings;
        this.calibration = calibration;
        this.deviceMode = deviceMode;
        this.userAdmin = userAdmin;
        this.logs = logs;
        this.bluetooth = bluetooth;
        this.microphone = microphone;

        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setSize(900, 600);
        setLocationByPlatform(true);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                service.close();
                bluetooth.close();
                database.close();
                dispose();
            }
        });
        showLogin();
    }

    private void showLogin() {
        setTitle("Панель управления устройствами — вход");
        setContentPane(new LoginForm(auth, this::showDashboard));
        revalidate();
        repaint();
    }

    private void showDashboard(Session session) {
        setTitle("Панель управления устройствами — " + session.getUser().getLogin());
        JPanel root = new JPanel(new BorderLayout(8, 8));
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 10));
        header.add(new JLabel("Пользователь: " + session.getUser().getLogin()
                + " (" + session.getUser().getRole() + ")"), BorderLayout.WEST);
        JButton logout = new JButton("Выйти");
        logout.addActionListener(event -> {
            auth.logout();
            showLogin();
        });
        header.add(logout, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Состояние", new StatusForm(status, service, bluetooth));
        tabs.addTab("Управление службой", new ControlPanelForm(service));
        tabs.addTab("Пороги RSSI", new ThresholdSettingsForm(settings));
        tabs.addTab("Калибровка", new CalibrationWizard(calibration));
        tabs.addTab("Режим устройств", new DeviceModeForm(deviceMode));
        tabs.addTab("Микрофон", new MicrophoneSettingsForm(microphone));
        if (session.isAdmin()) {
            tabs.addTab("Пользователи", new UserManagementForm(userAdmin));
            tabs.addTab("Системный журнал", new SystemLogForm(logs));
        }
        root.add(tabs, BorderLayout.CENTER);

        setContentPane(root);
        revalidate();
        repaint();
    }
}
