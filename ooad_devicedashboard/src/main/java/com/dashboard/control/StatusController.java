package com.dashboard.control;

import com.dashboard.automation.RssiMonitor;
import com.dashboard.domain.DeviceState;
import com.dashboard.domain.DeviceSnapshot;
import com.dashboard.domain.PresenceState;
import com.dashboard.domain.ServiceStatus;
import com.dashboard.gateway.IOSGateway;

public final class StatusController {
    private final IOSGateway osGateway;
    private final RssiMonitor monitor;
    private final DeviceState state = new DeviceState(ServiceStatus.STOPPED);
    private volatile DeviceSnapshot snapshot = new DeviceSnapshot(false, true, "Динамики компьютера");

    public StatusController(IOSGateway osGateway, RssiMonitor monitor) {
        this.osGateway = osGateway;
        this.monitor = monitor;
    }

    public synchronized DeviceState getStatus() {
        snapshot = osGateway.requestDeviceStates();
        state.setStatus(monitor.isActive() ? ServiceStatus.ACTIVE : ServiceStatus.STOPPED);
        return state;
    }

    public DeviceSnapshot getSnapshot() {
        return snapshot;
    }

    public synchronized void setMode(com.dashboard.domain.DeviceMode mode) {
        state.setMode(mode);
    }

    public int getSmoothedRssi() {
        return monitor.getSmoothedRssi();
    }

    public PresenceState getPresence() {
        return monitor.getPresence();
    }
}
