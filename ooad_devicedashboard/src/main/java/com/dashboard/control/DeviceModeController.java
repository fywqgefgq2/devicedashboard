package com.dashboard.control;

import com.dashboard.domain.DeviceMode;
import com.dashboard.gateway.IOSGateway;

public final class DeviceModeController {
    private final IOSGateway osGateway;
    private final StatusController status;

    public DeviceModeController(IOSGateway osGateway, StatusController status) {
        this.osGateway = osGateway;
        this.status = status;
    }

    public boolean applyMode(DeviceMode mode) {
        if (!osGateway.sendCommand(mode)) {
            return false;
        }
        status.setMode(mode);
        return true;
    }
}
