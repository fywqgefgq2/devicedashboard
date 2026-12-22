package com.dashboard.ui;

import com.dashboard.control.ServiceController;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.FlowLayout;

public final class ControlPanelForm extends JPanel {
    private final ServiceController service;
    private final JLabel status = new JLabel();

    public ControlPanelForm(ServiceController service) {
        this.service = service;
        setLayout(new FlowLayout(FlowLayout.LEFT, 12, 12));
        JButton start = new JButton("Запустить службу");
        JButton stop = new JButton("Остановить службу");
        start.addActionListener(event -> UiSupport.run(this, () -> {
            status.setText(service.startService().getStatus().name());
        }));
        stop.addActionListener(event -> UiSupport.run(this, () -> {
            status.setText(service.stopService().getStatus().name());
        }));
        add(start);
        add(stop);
        add(new JLabel("Состояние:"));
        add(status);
        status.setText("STOPPED");
    }
}
