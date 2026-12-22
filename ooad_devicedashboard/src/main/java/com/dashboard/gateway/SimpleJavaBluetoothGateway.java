package com.dashboard.gateway;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.simplejavable.Adapter;
import org.simplejavable.Peripheral;

import com.dashboard.automation.IRssiListener;

public final class SimpleJavaBluetoothGateway extends BluetoothGateway {
    private static final Logger LOGGER = Logger.getLogger(SimpleJavaBluetoothGateway.class.getName());

    private final List<IRssiListener> listeners = new CopyOnWriteArrayList<>();
    private volatile Adapter adapter;
    private volatile ScheduledExecutorService rescan;

    @Override
    public void subscribe(IRssiListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    @Override
    public void onRssiUpdate(int rssi) {
        for (IRssiListener listener : listeners) {
            listener.onRssiUpdate(rssi);
        }
    }

    @Override
    public void onTimer() {
        if (adapter != null) {
            try {
                adapter.scanForAsync(5000);
            } catch (Exception ignored) {}
        }
    }

    @Override
    public synchronized void start() {
        if (rescan != null && !rescan.isShutdown()) {
            return;
        }
        try {
            List<Adapter> adapters = adapter == null ? Adapter.getAdapters() : List.of(adapter);
            if (adapters.isEmpty()) {
                LOGGER.warning("No Bluetooth adapters detected; BLE scanning cannot start.");
                throw new IllegalStateException("Bluetooth adapter not found");
            }
            adapter = adapters.get(0);
            LOGGER.info(() -> "Starting BLE scan with adapter: " + describe(adapter));
            adapter.setEventListener(new Adapter.EventListener() {
                @Override
                public void onScanFound(Peripheral peripheral) {
                    onRssiUpdate(peripheral.getRssi());
                }

                @Override
                public void onScanUpdated(Peripheral peripheral) {
                    onRssiUpdate(peripheral.getRssi());
                }
            });
            adapter.scanStart();
            rescan = Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, "simplejavable-rescan");
                thread.setDaemon(true);
                return thread;
            });
            rescan.scheduleAtFixedRate(this::onTimer, 5, 10, TimeUnit.SECONDS);
        } catch (RuntimeException | LinkageError exception) {
            LOGGER.log(Level.SEVERE, "SimpleJavaBLE could not start BLE scanning.", exception);
            throw new IllegalStateException("SimpleJavaBLE could not start: " + exception.getMessage(), exception);
        }
    }

    @Override
    public synchronized void stop() {
        ScheduledExecutorService current = rescan;
        rescan = null;
        if (current != null) {
            current.shutdownNow();
        }
        if (adapter != null) {
            try {
                adapter.scanStop();
            } catch (RuntimeException ignored) {
            }
        }
    }

    @Override
    public void close() {
        stop();
    }

    public boolean isNativeAvailable() {
        try {
            List<Adapter> adapters = Adapter.getAdapters();
            if (adapters.isEmpty()) {
                LOGGER.warning("No Bluetooth adapters detected; the application will use the RSSI simulator.");
                adapter = null;
                return false;
            }
            for (Adapter detected : adapters) {
                LOGGER.info(() -> "Detected Bluetooth adapter: " + describe(detected));
            }
            adapter = adapters.get(0);
            LOGGER.info(() -> "Selected Bluetooth adapter: " + describe(adapter));
            return true;
        } catch (RuntimeException | LinkageError exception) {
            LOGGER.log(Level.WARNING,
                    "Bluetooth adapter detection failed; the application will use the RSSI simulator.",
                    exception);
            adapter = null;
            return false;
        }
    }

    private static String describe(Adapter adapter) {
        String identifier = adapter.getIdentifier();
        String address = adapter.getAddress().toString();
        String name = identifier.isBlank() ? "Unnamed adapter" : identifier;
        String mac = address.isBlank() ? "address unavailable" : address;
        return name + " [address: " + mac + ", powered: " + adapter.isPowered() + "]";
    }
}
