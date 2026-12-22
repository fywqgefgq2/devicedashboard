package com.dashboard.ui;

import com.dashboard.control.LogController;
import com.dashboard.domain.LogEntry;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.util.List;

public final class SystemLogForm extends JPanel {
    private final LogController controller;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Время", "Тип", "Сообщение"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public SystemLogForm(LogController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);
        JButton refresh = new JButton("Обновить");
        refresh.addActionListener(event -> UiSupport.run(this, this::loadLogs));
        add(refresh, BorderLayout.SOUTH);
        loadLogs();
    }

    private void loadLogs() {
        List<LogEntry> logs = controller.getLogs();
        tableModel.setRowCount(0);
        for (LogEntry entry : logs) {
            tableModel.addRow(new Object[]{entry.getTimestamp(), entry.getType(), entry.getMessage()});
        }
    }
}
