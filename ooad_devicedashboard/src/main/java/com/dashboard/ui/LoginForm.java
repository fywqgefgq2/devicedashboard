package com.dashboard.ui;

import com.dashboard.control.AuthController;
import com.dashboard.domain.Session;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;

public final class LoginForm extends JPanel {
    private final AuthController auth;
    private final Consumer<Session> onLogin;
    private final JTextField login = new JTextField(20);
    private final JPasswordField password = new JPasswordField(20);

    public LoginForm(AuthController auth, Consumer<Session> onLogin) {
        this.auth = auth;
        this.onLogin = onLogin;
        setLayout(new GridBagLayout());

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(6, 8, 6, 8);
        constraints.anchor = GridBagConstraints.WEST;
        addRow(new JLabel("Логин"), login, constraints, 0);
        addRow(new JLabel("Пароль"), password, constraints, 1);

        JButton loginButton = new JButton("Войти");
        loginButton.addActionListener(event -> login());
        constraints.gridx = 1;
        constraints.gridy = 2;
        add(loginButton, constraints);
        password.addActionListener(event -> login());

        if (!auth.hasUsers()) {
            JButton setupButton = new JButton("Создать первого администратора");
            setupButton.addActionListener(event -> createInitialAdmin());
            constraints.gridy = 3;
            add(setupButton, constraints);
            constraints.gridx = 0;
            constraints.gridy = 4;
            constraints.gridwidth = 2;
            add(new JLabel("Первый запуск: создайте учётную запись администратора."), constraints);
        }
    }

    private void addRow(JLabel label, JTextField field, GridBagConstraints constraints, int row) {
        constraints.gridx = 0;
        constraints.gridy = row;
        add(label, constraints);
        constraints.gridx = 1;
        add(field, constraints);
    }

    private void login() {
        UiSupport.run(this, () -> {
            Session session = auth.authorize(login.getText(), new String(password.getPassword()));
            onLogin.accept(session);
        });
    }

    private void createInitialAdmin() {
        String enteredPassword = new String(password.getPassword());
        UiSupport.run(this, () -> {
            auth.createInitialAdmin(login.getText(), enteredPassword);
            Session session = auth.authorize(login.getText(), enteredPassword);
            JOptionPane.showMessageDialog(this, "Учётная запись администратора создана.");
            onLogin.accept(session);
        });
    }
}
