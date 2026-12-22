package com.dashboard.ui;

import com.dashboard.control.CalibrationController;
import com.dashboard.domain.CalibrationPoint;
import com.dashboard.domain.CalibrationProfile;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.FlowLayout;

public final class CalibrationWizard extends JPanel {
    private final CalibrationController controller;
    private final JComboBox<CalibrationPoint> point = new JComboBox<>(CalibrationPoint.values());
    private final JLabel result = new JLabel();

    public CalibrationWizard(CalibrationController controller) {
        this.controller = controller;
        setLayout(new FlowLayout(FlowLayout.LEFT, 10, 12));
        add(new JLabel("Точка калибровки:"));
        add(point);
        JButton calibrate = new JButton("Сохранить текущее измерение");
        calibrate.addActionListener(event -> UiSupport.run(this, this::calibrate));
        add(calibrate);
        add(result);
    }

    private void calibrate() {
        CalibrationProfile profile = controller.calibrate((CalibrationPoint) point.getSelectedItem());
        result.setText("Стол: " + profile.getDeskRssi() + " dBm; далеко: " + profile.getAwayRssi() + " dBm");
    }
}
