package com.dashboard.gateway;

import com.dashboard.automation.IRssiListener;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class BluetoothGateway implements IBluetoothGateway, AutoCloseable {
    private final List<IRssiListener> listeners = new CopyOnWriteArrayList<>();
    private final AtomicInteger sample = new AtomicInteger();
    private volatile ScheduledExecutorService scheduler;

    @Override
    public void onTimer() {
        int phase = sample.getAndIncrement() % 40;
        int rssi = phase < 20 ? -45 - phase : -65 - (phase - 20);
        onRssiUpdate(rssi);
    }

    @Override
    public void onRssiUpdate(int rssi) {
        for (IRssiListener listener : listeners) {
            listener.onRssiUpdate(rssi);
        }
    }

    @Override
    public void subscribe(IRssiListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    @Override
    public synchronized void start() {
        if (scheduler != null && !scheduler.isShutdown()) {
            return;
        }
        scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "device-dashboard-rssi-simulator");
            thread.setDaemon(true);
            return thread;
        });
        scheduler.scheduleAtFixedRate(this::onTimer, 0, 1, TimeUnit.SECONDS);
    }

    @Override
    public void stop() {
        ScheduledExecutorService current;
        synchronized (this) {
            current = scheduler;
            scheduler = null;
            if (current != null) {
                current.shutdownNow();
            }
        }
        if (current != null) {
            try {
                if (!current.awaitTermination(2, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Bluetooth RSSI simulator did not stop in time.");
                }
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while stopping Bluetooth RSSI simulator.", exception);
            }
        }
    }

    @Override
    public void close() {
        stop();
    }
}
