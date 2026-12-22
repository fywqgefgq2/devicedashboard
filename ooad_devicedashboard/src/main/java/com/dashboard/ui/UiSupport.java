package com.dashboard.ui;

import com.dashboard.persistence.DataAccessException;

import javax.swing.JOptionPane;
import java.awt.Component;

final class UiSupport {
    private UiSupport() {
    }

    static void run(Component parent, Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException | SecurityException | DataAccessException exception) {
            JOptionPane.showMessageDialog(parent, exception.getMessage(), "Не удалось выполнить действие",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
