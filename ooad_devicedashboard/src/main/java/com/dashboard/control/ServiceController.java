package com.dashboard.control;

import com.dashboard.automation.AutoLockController;
import com.dashboard.automation.AudioRouter;
import com.dashboard.automation.AutomationController;
import com.dashboard.automation.IRssiListener;
import com.dashboard.automation.MicrophoneController;
import com.dashboard.automation.RssiMonitor;
import com.dashboard.automation.WebcamController;
import com.dashboard.domain.ServiceState;
import com.dashboard.domain.ServiceStatus;
import com.dashboard.domain.DeviceState;
import com.dashboard.gateway.IBluetoothGateway;

import java.util.List;

public final class ServiceController implements AutoCloseable, IRssiListener {
    private final RssiMonitor monitor;
    private final IBluetoothGateway bluetooth;
    private final List<IRssiListener> automationListeners;
    private final Object lifecycleLock = new Object();
    private final ServiceState state = new ServiceState(ServiceStatus.STOPPED);
    private final DeviceState deviceState = new DeviceState(ServiceStatus.STOPPED);
    private boolean active;
    private int callbacksInFlight;
    private volatile int rssiAdjustmentDb;

    public ServiceController(IBluetoothGateway bluetooth, RssiMonitor monitor,
                             AutomationController automation, AutoLockController autoLock,
                             WebcamController webcam, MicrophoneController microphone,
                             AudioRouter audioRouter) {
        this.bluetooth = bluetooth;
        this.monitor = monitor;
        automationListeners = List.of(automation, autoLock, webcam, microphone, audioRouter);
        bluetooth.subscribe(this);
    }

    public synchronized ServiceState startService() {
        synchronized (lifecycleLock) {
            if (active) {
                return state;
            }
            active = true;
        }
        monitor.resume();
        try {
            bluetooth.start();
        } catch (RuntimeException exception) {
            synchronized (lifecycleLock) {
                active = false;
            }
            monitor.pause();
            try {
                bluetooth.stop();
            } catch (RuntimeException stopException) {
                exception.addSuppressed(stopException);
            }
            try {
                awaitCallbacks();
            } catch (RuntimeException callbackException) {
                exception.addSuppressed(callbackException);
            }
            throw exception;
        }
        state.setStatus(ServiceStatus.ACTIVE);
        deviceState.setStatus(ServiceStatus.ACTIVE);
        return state;
    }

    public synchronized ServiceState stopService() {
        synchronized (lifecycleLock) {
            active = false;
        }
        monitor.pause();
        RuntimeException failure = null;
        try {
            bluetooth.stop();
        } catch (RuntimeException exception) {
            failure = exception;
        }
        try {
            awaitCallbacks();
        } catch (RuntimeException exception) {
            if (failure == null) {
                failure = exception;
            } else {
                failure.addSuppressed(exception);
            }
        } finally {
            state.setStatus(ServiceStatus.STOPPED);
            deviceState.setStatus(ServiceStatus.STOPPED);
        }
        if (failure != null) {
            throw failure;
        }
        return state;
    }

    @Override
    public void onRssiUpdate(int rssi) {
        synchronized (lifecycleLock) {
            if (!active) {
                return;
            }
            callbacksInFlight++;
        }

        try {
            int adjustedRssi = Math.max(-127, Math.min(20, rssi + rssiAdjustmentDb));
            monitor.onRssiUpdate(adjustedRssi);
            int smoothedRssi = monitor.getSmoothedRssi();
            for (IRssiListener listener : automationListeners) {
                synchronized (lifecycleLock) {
                    if (!active) {
                        break;
                    }
                }
                listener.onRssiUpdate(smoothedRssi);
            }
        } finally {
            synchronized (lifecycleLock) {
                callbacksInFlight--;
                lifecycleLock.notifyAll();
            }
        }
    }

    public void setRssiAdjustmentDb(int adjustmentDb) {
        if (adjustmentDb < -30 || adjustmentDb > 30) {
            throw new IllegalArgumentException("RSSI test adjustment must be between -30 and 30 dB.");
        }
        rssiAdjustmentDb = adjustmentDb;
    }

    private void awaitCallbacks() {
        synchronized (lifecycleLock) {
            while (callbacksInFlight > 0) {
                try {
                    lifecycleLock.wait();
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Interrupted while waiting for RSSI callbacks to finish.",
                            exception);
                }
            }
        }
    }

    public DeviceState getDeviceState() {
        return deviceState;
    }

    @Override
    public void close() {
        stopService();
    }
}
