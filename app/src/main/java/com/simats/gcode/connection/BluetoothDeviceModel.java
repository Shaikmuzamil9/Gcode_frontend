package com.simats.gcode.connection;

public class BluetoothDeviceModel {
    private String name;
    private String address;
    private String signalStrength;
    private boolean isConnected;

    public BluetoothDeviceModel(String name, String address, String signalStrength) {
        this.name = name;
        this.address = address;
        this.signalStrength = signalStrength;
        this.isConnected = false;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getSignalStrength() {
        return signalStrength;
    }

    public boolean isConnected() {
        return isConnected;
    }

    public void setConnected(boolean connected) {
        isConnected = connected;
    }
}
