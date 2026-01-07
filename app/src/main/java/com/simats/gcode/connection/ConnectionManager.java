package com.simats.gcode.connection;

import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.hardware.usb.UsbDevice;

public class ConnectionManager {
    private static ConnectionManager instance;
    private CNCConnection activeConnection;
    private JobState jobState;

    private ConnectionManager() {
        jobState = new JobState();
    }

    public static synchronized ConnectionManager getInstance() {
        if (instance == null) instance = new ConnectionManager();
        return instance;
    }

    public void connectBluetooth(BluetoothDevice device) throws Exception {
        disconnect(); // Close existing
        activeConnection = new BluetoothConnectionImpl(device);
        activeConnection.connect();
    }

    public void connectUSB(Context context, UsbDevice device) throws Exception {
        disconnect();
        activeConnection = new USBConnectionImpl(context, device);
        activeConnection.connect();
    }
    
    public void disconnect() {
        if (activeConnection != null) {
            activeConnection.disconnect();
            activeConnection = null;
        }
    }

    public CNCConnection getConnection() {
        return activeConnection;
    }
    
    public JobState getJobState() {
        return jobState;
    }
    
    public boolean isConnected() {
        return activeConnection != null && activeConnection.isConnected();
    }

    public void saveJobState(Context context) {
        android.content.SharedPreferences prefs = context.getSharedPreferences("CNC_JOB_STATE", Context.MODE_PRIVATE);
        prefs.edit()
                .putInt("currentLineIndex", jobState.currentLineIndex)
                .putLong("startTime", jobState.startTime)
                .putInt("totalLines", jobState.totalLines)
                .apply();
    }

    public void restoreJobState(Context context) {
        android.content.SharedPreferences prefs = context.getSharedPreferences("CNC_JOB_STATE", Context.MODE_PRIVATE);
        jobState.currentLineIndex = prefs.getInt("currentLineIndex", 0);
        jobState.startTime = prefs.getLong("startTime", 0);
        jobState.totalLines = prefs.getInt("totalLines", 0);
    }
}

