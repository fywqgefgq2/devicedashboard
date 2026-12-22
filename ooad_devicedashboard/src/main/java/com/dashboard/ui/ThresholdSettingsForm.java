package com.dashboard.ui;

import com.dashboard.control.SettingsController;
import com.dashboard.domain.RssiThresholds;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.FlowLayout;

public final class ThresholdSettingsForm extends JPanel {
    private final SettingsController controller;
    private final JTextField upper = new JTextField(5);
    private final JTextField lower = new JTextField(5);
    private final JLabel result = new JLabel();

    public ThresholdSettingsForm(SettingsController controller) {
        this.controller = controller;
        setLayout(new FlowLayout(FlowLayout.LEFT, 10, 12));
        add(new JLabel("Порог «рядом», dBm:"));
        add(upper);
        add(new JLabel("Порог «далеко», dBm:"));
        add(lower);
        JButton load = new JButton("Загрузить");
        load.addActionListener(event -> UiSupport.run(this, this::load));
        JButton save = new JButton("Сохранить");
        save.addActionListener(event -> UiSupport.run(this, this::save));
        add(load);
        add(save);
        add(result);
        load();
    }

    private void load() {
        RssiThresholds thresholds = controller.getThresholds();
        upper.setText(Integer.toString(thresholds.getUpper()));
        lower.setText(Integer.toString(thresholds.getLower()));
    }

    private void save() {
        boolean saved = controller.saveThresholds(Integer.parseInt(upper.getText().trim()),
                Integer.parseInt(lower.getText().trim()));
        result.setText(saved ? "Сохранено" : "Не удалось сохранить");
    }
}
