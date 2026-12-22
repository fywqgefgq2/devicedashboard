package com.dashboard.ui;

import com.dashboard.automation.MicrophoneController;
import com.dashboard.domain.AudioDevice;
import com.dashboard.persistence.DataAccessException;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.util.List;

public final class MicrophoneSettingsForm extends JPanel {
    private final JComboBox<AudioDevice> awayMicrophone = new JComboBox<>();
    private final JLabel status = new JLabel("Выберите микрофон для использования, когда пользователь далеко.");

    public MicrophoneSettingsForm(MicrophoneController microphone) {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        List<AudioDevice> devices;
        try {
            devices = microphone.listAvailableMicrophones();
        } catch (IllegalStateException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(),
                    "Не удалось получить список микрофонов", JOptionPane.ERROR_MESSAGE);
            devices = List.of();
        }

        for (AudioDevice device : devices) {
            awayMicrophone.addItem(device);
        }
        awayMicrophone.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(javax.swing.JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setText(value instanceof AudioDevice device ? device.name() : "");
                return this;
            }
        });

        AudioDevice saved = microphone.getAwayMicrophone();
        if (saved != null) {
            for (int index = 0; index < awayMicrophone.getItemCount(); index++) {
                if (awayMicrophone.getItemAt(index).id().equals(saved.id())) {
                    awayMicrophone.setSelectedIndex(index);
                    break;
                }
            }
        }

        JPanel selection = new JPanel(new BorderLayout(8, 8));
        selection.add(new JLabel("Микрофон при отсутствии:"), BorderLayout.WEST);
        selection.add(awayMicrophone, BorderLayout.CENTER);
        JButton save = new JButton("Сохранить");
        save.setEnabled(!devices.isEmpty());
        save.addActionListener(event -> saveSelection(microphone));

        add(selection, BorderLayout.NORTH);
        add(status, BorderLayout.CENTER);
        add(save, BorderLayout.SOUTH);
    }

    private void saveSelection(MicrophoneController microphone) {
        AudioDevice selected = (AudioDevice) awayMicrophone.getSelectedItem();
        if (selected == null) {
            status.setText("Нет доступных устройств записи.");
            return;
        }
        try {
            if (microphone.setAwayMicrophone(selected)) {
                status.setText("При отсутствии будет использоваться: " + selected.name());
            } else {
                status.setText("Windows не смогла переключить микрофон.");
            }
        } catch (IllegalArgumentException | IllegalStateException | DataAccessException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(),
                    "Не удалось сохранить микрофон", JOptionPane.ERROR_MESSAGE);
        }
    }
}
