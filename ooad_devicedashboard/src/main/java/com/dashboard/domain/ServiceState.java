package com.dashboard.domain;

import java.util.Objects;

public final class ServiceState {
    private ServiceStatus status;

    public ServiceState(ServiceStatus status) {
        setStatus(status);
    }

    public ServiceStatus getStatus() {
        return status;
    }

    public void setStatus(ServiceStatus status) {
        this.status = Objects.requireNonNull(status, "status");
    }
}
