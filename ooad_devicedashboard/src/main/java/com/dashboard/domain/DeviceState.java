package com.dashboard.domain;

import java.util.Objects;

public final class DeviceState {
    private ServiceStatus status;
    private DeviceMode mode = DeviceMode.HEADPHONES;

    public DeviceState(ServiceStatus status) {
        setStatus(status);
    }

    public ServiceStatus getStatus() {
        return status;
    }

    public void setStatus(ServiceStatus status) {
        this.status = Objects.requireNonNull(status, "status");
    }

    public DeviceMode getMode() {
        return mode;
    }

    public void setMode(DeviceMode mode) {
        this.mode = Objects.requireNonNull(mode, "mode");
    }
}
