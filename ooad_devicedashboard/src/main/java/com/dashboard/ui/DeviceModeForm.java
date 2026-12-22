package com.dashboard.ui;

import com.dashboard.control.DeviceModeController;
import com.dashboard.domain.DeviceMode;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.FlowLayout;

public final class DeviceModeForm extends JPanel {
    private final DeviceModeController controller;
    private final JComboBox<DeviceMode> mode = new JComboBox<>(DeviceMode.values());
    private final JLabel result = new JLabel();

    public DeviceModeForm(DeviceModeController controller) {
        this.controller = controller;
        setLayout(new FlowLayout(FlowLayout.LEFT, 10, 12));
        add(new JLabel("Режим:"));
        add(mode);
        JButton apply = new JButton("Применить");
        apply.addActionListener(event -> UiSupport.run(this, this::applyMode));
        add(apply);
        add(result);
    }

    private void applyMode() {
        DeviceMode selected = (DeviceMode) mode.getSelectedItem();
        boolean applied = controller.applyMode(selected);
        result.setText(applied ? "Режим применён" : "ОС отклонила команду");
    }
}
