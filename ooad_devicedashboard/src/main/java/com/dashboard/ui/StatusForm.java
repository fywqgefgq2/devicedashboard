package com.dashboard.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.Timer;

import com.dashboard.control.ServiceController;
import com.dashboard.control.StatusController;
import com.dashboard.domain.DeviceSnapshot;
import com.dashboard.gateway.BluetoothGateway;
import com.dashboard.gateway.SimpleJavaBluetoothGateway;

public final class StatusForm extends JPanel {
    private final StatusController status;
    private final JLabel serviceValue = new JLabel();
    private final JLabel presenceValue = new JLabel();
    private final JLabel signalValue = new JLabel();
    private final JLabel cameraValue = new JLabel();
    private final JLabel microphoneValue = new JLabel();
    private final JLabel microphoneInputValue = new JLabel();
    private final JLabel audioValue = new JLabel();
    private final JLabel adapterValue = new JLabel();

    public StatusForm(StatusController status, ServiceController service, BluetoothGateway bluetooth) {
        this.status = status;
        setLayout(new BorderLayout(8, 8));
        JPanel values = new JPanel(new GridLayout(0, 2, 8, 8));
        values.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        addValue(values, "Служба", serviceValue);
        addValue(values, "Присутствие", presenceValue);
        addValue(values, "RSSI (сглаженный)", signalValue);
        addValue(values, "Веб-камера", cameraValue);
        addValue(values, "Микрофон", microphoneValue);
        addValue(values, "Входной микрофон", microphoneInputValue);
        addValue(values, "Аудиовыход", audioValue);
        addValue(values, "Источник RSSI", adapterValue);
        adapterValue.setText(bluetooth instanceof SimpleJavaBluetoothGateway
                ? "SimpleJavaBLE — реальный сканер BLE"
                : "Встроенный симулятор RSSI");
        add(values, BorderLayout.NORTH);

        JPanel signalAdjustment = new JPanel(new BorderLayout(8, 4));
        signalAdjustment.setBorder(BorderFactory.createTitledBorder(
                "Смещение RSSI"));
        JLabel adjustmentValue = new JLabel("Текущее смещение RSSI : 0 dB");
        JSlider signal = new JSlider(-30, 30, 0);
        signal.setMajorTickSpacing(10);
        signal.setMinorTickSpacing(5);
        signal.setPaintTicks(true);
        signal.setPaintLabels(true);
        signal.addChangeListener(event -> {
            int adjustmentDb = signal.getValue();
            service.setRssiAdjustmentDb(adjustmentDb);
            adjustmentValue.setText("Текущее смещение RSSI : " + adjustmentDb + " dB");
        });
        signalAdjustment.add(adjustmentValue, BorderLayout.NORTH);
        signalAdjustment.add(signal, BorderLayout.CENTER);
        add(signalAdjustment, BorderLayout.CENTER);

        Timer timer = new Timer(800, event -> refresh());
        timer.start();
        refresh();
    }

    public void refresh() {
        var state = status.getStatus();
        DeviceSnapshot snapshot = status.getSnapshot();
        serviceValue.setText(state.getStatus().name());
        presenceValue.setText(snapshot.getRssi() == 0 ? "Ожидание сигнала" : switch (status.getPresence()) {
            case PRESENT -> "Рядом";
            case TRANSITIONING -> "Между порогами";
            case AWAY -> "Нет рядом";
        });
        signalValue.setText(snapshot.getRssi() + " dBm");
        cameraValue.setText(snapshot.isWebcamEnabled() ? "Включена" : "Отключена");
        microphoneValue.setText(snapshot.isMicMuted() ? "Выключен" : "Включён");
        microphoneInputValue.setText(snapshot.getMicrophoneInput());
        audioValue.setText(snapshot.getAudioOutput());
    }

    private static void addValue(JPanel panel, String label, JLabel value) {
        panel.add(new JLabel(label + ":"));
        panel.add(value);
    }
}
