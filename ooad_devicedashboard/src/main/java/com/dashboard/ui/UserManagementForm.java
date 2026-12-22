package com.dashboard.ui;

import com.dashboard.control.UserAdminController;
import com.dashboard.domain.Role;
import com.dashboard.domain.User;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

public final class UserManagementForm extends JPanel {
    private final UserAdminController controller;
    private final DefaultTableModel tableModel = new DefaultTableModel(new Object[]{"ID", "Логин", "Роль"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JComboBox<Role> role = new JComboBox<>(Role.values());

    public UserManagementForm(UserAdminController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refresh = new JButton("Обновить");
        refresh.addActionListener(event -> UiSupport.run(this, this::loadUsers));
        JButton updateRole = new JButton("Изменить роль");
        updateRole.addActionListener(event -> UiSupport.run(this, this::changeRole));
        actions.add(refresh);
        actions.add(new JLabel("Новая роль:"));
        actions.add(role);
        actions.add(updateRole);
        add(actions, BorderLayout.SOUTH);
        loadUsers();
    }

    private void loadUsers() {
        List<User> users = controller.getUsers();
        tableModel.setRowCount(0);
        for (User user : users) {
            tableModel.addRow(new Object[]{user.getId(), user.getLogin(), user.getRole()});
        }
    }

    private void changeRole() {
        int row = table.getSelectedRow();
        if (row < 0) {
            throw new IllegalStateException("Сначала выберите пользователя.");
        }
        long userId = ((Number) tableModel.getValueAt(row, 0)).longValue();
        controller.setRole(userId, (Role) role.getSelectedItem());
        loadUsers();
    }
}
