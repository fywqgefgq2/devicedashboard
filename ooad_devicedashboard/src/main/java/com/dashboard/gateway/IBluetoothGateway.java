package com.dashboard.gateway;

import com.dashboard.automation.IRssiListener;

public interface IBluetoothGateway {
    void onTimer();

    void onRssiUpdate(int rssi);

    void subscribe(IRssiListener listener);

    void start();

    void stop();
}
