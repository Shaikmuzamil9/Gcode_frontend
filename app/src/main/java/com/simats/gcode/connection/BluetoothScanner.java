package com.simats.gcode.connection;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.List;

public class BluetoothScanner {
    
    public interface OnDeviceFoundListener {
        void onDeviceFound(BluetoothDevice device);
        void onScanFinished();
    }

    private BluetoothAdapter bluetoothAdapter;
    private OnDeviceFoundListener listener;
    private Context context;
    private boolean isScanning = false;
    private Handler handler = new Handler(Looper.getMainLooper());
    private static final long SCAN_PERIOD = 10000; // 10 seconds

    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                // Filter logic
                if (device != null) {
                    // Removed filter to allow ALL devices as requested
                    // String name = device.getName().toUpperCase();
                    // if (name.contains("HC") || name.contains("ESP") || name.contains("CNC")) {
                        listener.onDeviceFound(device);
                    // }
                }
            } else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED.equals(action)) {
                isScanning = false;
                listener.onScanFinished();
            }
        }
    };

    public BluetoothScanner(Context context, OnDeviceFoundListener listener) {
        this.context = context;
        this.listener = listener;
        this.bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
    }

    public void startScan() {
        if (bluetoothAdapter == null || isScanning) return;

        IntentFilter filter = new IntentFilter(BluetoothDevice.ACTION_FOUND);
        context.registerReceiver(receiver, filter);
        context.registerReceiver(receiver, new IntentFilter(BluetoothAdapter.ACTION_DISCOVERY_FINISHED));

        isScanning = true;
        bluetoothAdapter.startDiscovery();

        // Stop scanning after a pre-defined scan period.
        handler.postDelayed(() -> stopScan(), SCAN_PERIOD);
    }

    public void stopScan() {
        if (isScanning && bluetoothAdapter != null) {
            bluetoothAdapter.cancelDiscovery();
        }
        try {
            if (isScanning) context.unregisterReceiver(receiver);
        } catch (IllegalArgumentException e) {
            // Receiver not registered
        }
        isScanning = false;
        if (listener != null) listener.onScanFinished();
    }
}
