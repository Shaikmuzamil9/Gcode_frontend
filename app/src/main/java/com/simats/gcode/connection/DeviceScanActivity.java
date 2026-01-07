package com.simats.gcode.connection;

import android.Manifest;
import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.hardware.usb.UsbDevice;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.simats.gcode.R;

import java.util.ArrayList;
import java.util.List;

public class DeviceScanActivity extends AppCompatActivity implements BluetoothScanner.OnDeviceFoundListener {

    private ListView devicesListView;
    private ProgressBar progressBar;
    private Button scanButton;
    private TextView statusText;

    private DeviceAdapter deviceAdapter;
    private BluetoothScanner bluetoothScanner;
    private USBScanner usbScanner;
    private List<Object> discoveredDevices = new ArrayList<>(); // Object can be BluetoothDevice or UsbDevice

    private static final int PERMISSION_REQUEST_CODE = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_device_scan); // Assuming a layout exists, or I will create one

        devicesListView = findViewById(R.id.devicesList);
        progressBar = findViewById(R.id.progressBar);
        scanButton = findViewById(R.id.scanButton);
        statusText = findViewById(R.id.statusText);

        deviceAdapter = new DeviceAdapter(this, discoveredDevices);
        devicesListView.setAdapter(deviceAdapter);

        bluetoothScanner = new BluetoothScanner(this, this);
        usbScanner = new USBScanner(this);
        
        // Auto-check permissions and scan
        checkPermissionsAndStartScan();
        
        scanButton.setOnClickListener(v -> checkPermissionsAndStartScan());

        devicesListView.setOnItemClickListener((parent, view, position, id) -> {
            Object device = discoveredDevices.get(position);
            connectToDevice(device);
        });
    }

    private void checkPermissionsAndStartScan() {
        if (!hasBtPermissions()) {
            requestAllBluetoothPermissions();
            return;
        }

        ensureBluetoothAndLocationEnabled();
    }

    private boolean hasBtPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
                   ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED &&
                   ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_ADVERTISE) == PackageManager.PERMISSION_GRANTED;
        } else {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        }
    }

    private void requestAllBluetoothPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.BLUETOOTH_ADVERTISE
            }, PERMISSION_REQUEST_CODE);
        } else {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION
            }, PERMISSION_REQUEST_CODE);
        }
    }

    private void ensureBluetoothAndLocationEnabled() {
        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
        if (adapter == null) {
            Toast.makeText(this, "Bluetooth not supported", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!adapter.isEnabled()) {
            Intent intent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED) {
                 startActivityForResult(intent, 1);
            } else {
                 // Should be covered by hasBtPermissions, but safety check
                 requestAllBluetoothPermissions();
            }
            return;
        }

        // Check Location
        android.location.LocationManager lm = (android.location.LocationManager) getSystemService(Context.LOCATION_SERVICE);
        boolean locationEnabled = false;
        try {
            locationEnabled = lm.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER);
        } catch(Exception ex) {}

        if (!locationEnabled) {
            Toast.makeText(this, "Location is required for Bluetooth scanning", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            startActivity(intent);
            return;
        }

        // If all good, start scan
        startScan();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (hasBtPermissions()) {
                ensureBluetoothAndLocationEnabled();
            } else {
                Toast.makeText(this, "Permissions required to scan", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void startScan() {
        discoveredDevices.clear();
        deviceAdapter.notifyDataSetChanged();
        
        statusText.setText("Scanning for CNC Devices...");
        progressBar.setVisibility(View.VISIBLE);
        scanButton.setEnabled(false);

        // DEBUG LOGGING AS REQUESTED
        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
        android.location.LocationManager lm = (android.location.LocationManager) getSystemService(Context.LOCATION_SERVICE);
        boolean locOn = false;
        try { locOn = lm.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER); } catch(Exception e){}
        
        android.util.Log.d("BT",
          "Enabled=" + (adapter != null && adapter.isEnabled()) +
          " ScanPerm=" + hasBtPermissions() +
          " LocationON=" + locOn
        );

        // Scan Bluetooth
        bluetoothScanner.startScan();
        
        // Scan USB (Instant)
        List<UsbDevice> usbDevices = usbScanner.scan();
        for (UsbDevice usbd : usbDevices) {
            discoveredDevices.add(usbd);
        }
        deviceAdapter.notifyDataSetChanged();
    }

    @Override
    public void onDeviceFound(BluetoothDevice device) {
        // Dedup logic could follow, but for now just add
        if (!discoveredDevices.contains(device)) {
            discoveredDevices.add(device);
            deviceAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onScanFinished() {
        progressBar.setVisibility(View.GONE);
        scanButton.setEnabled(true);
        if (discoveredDevices.isEmpty()) {
            statusText.setText("No devices found. Ensure Bluetooth/USB connected.");
        } else {
            statusText.setText("Select a device to connect:");
        }
    }
    
    // Unified Connect logic
    private void connectToDevice(Object device) {
        ConnectionManager cm = ConnectionManager.getInstance();
        statusText.setText("Connecting...");
        
        new Thread(() -> {
            try {
                if (device instanceof BluetoothDevice) {
                    if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED) {
                         cm.connectBluetooth((BluetoothDevice) device);
                    }
                } else if (device instanceof UsbDevice) {
                    cm.connectUSB(this, (UsbDevice) device);
                }
                
                // Connection Success
                runOnUiThread(() -> {
                    Toast.makeText(this, "Connected!", Toast.LENGTH_SHORT).show();
                    // Launch Control Activity
                    Intent intent = new Intent(DeviceScanActivity.this, BluetoothConnectionActivity.class);
                     // Allow back button to return to main, but maybe clear intermediate
                    startActivity(intent);
                    finish(); 
                });
                
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Connection Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    statusText.setText("Connection Failed");
                });
            }
        }).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        bluetoothScanner.stopScan();
    }


    // Standard adapter for displaying generic devices
    class DeviceAdapter extends ArrayAdapter<Object> {
        public DeviceAdapter(Context context, List<Object> devices) {
            super(context, 0, devices);
        }

        @NonNull
        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
            }

            Object item = getItem(position);
            TextView line1 = convertView.findViewById(android.R.id.text1);
            TextView line2 = convertView.findViewById(android.R.id.text2);

            if (item instanceof BluetoothDevice) {
                BluetoothDevice bt = (BluetoothDevice) item;
                if (ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED) {
                    if (bt.getName() != null) {
                        line1.setText("🔵 " + bt.getName());
                    } else {
                        line1.setText("🔵 Unknown Device");
                    }
                    line2.setText(bt.getAddress());
                } else {
                    line1.setText("🔵 Bluetooth Device");
                }
            } else if (item instanceof UsbDevice) {
                UsbDevice usb = (UsbDevice) item;
                line1.setText("🔌 USB Serial Device");
                line2.setText("Vendor: " + usb.getVendorId() + " Product: " + usb.getProductId());
            }

            return convertView;
        }
    }
}
