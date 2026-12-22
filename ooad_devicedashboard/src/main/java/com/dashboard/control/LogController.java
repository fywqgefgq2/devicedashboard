package com.dashboard.control;

import com.dashboard.domain.LogEntry;
import com.dashboard.domain.Session;
import com.dashboard.persistence.LogRepository;

import java.util.List;

public final class LogController {
    private final AuthController auth;
    private final LogRepository logs;

    public LogController(AuthController auth, LogRepository logs) {
        this.auth = auth;
        this.logs = logs;
    }

    public List<LogEntry> getLogs() {
        Session session = auth.getCurrentSession()
                .orElseThrow(() -> new SecurityException("Требуется авторизация."));
        if (!session.isAdmin()) {
            throw new SecurityException("Просмотр журнала доступен только администратору.");
        }
        return logs.findAll();
    }
}
