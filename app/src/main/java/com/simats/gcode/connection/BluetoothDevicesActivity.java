package com.simats.gcode.connection;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.simats.gcode.R;

import java.util.ArrayList;
import java.util.List;

public class BluetoothDevicesActivity extends AppCompatActivity implements BluetoothDeviceAdapter.OnDeviceConnectListener {

    private BluetoothDeviceAdapter deviceAdapter;
    private final List<BluetoothDeviceModel> discoveredDevices = new ArrayList<>();

    private final ActivityResultLauncher<String[]> requestPermissionsLauncher = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), permissions -> {
        if (Boolean.TRUE.equals(permissions.get(Manifest.permission.BLUETOOTH_SCAN)) &&
            Boolean.TRUE.equals(permissions.get(Manifest.permission.BLUETOOTH_CONNECT)) &&
            Boolean.TRUE.equals(permissions.get(Manifest.permission.ACCESS_FINE_LOCATION))) {
            startDiscovery();
        } else {
            Toast.makeText(this, "Bluetooth permissions are required.", Toast.LENGTH_LONG).show();
            // finish(); // Don't finish for now, to allow viewing the UI with mock data
            startDiscovery(); // Force mock data even if permissions denied for UI demo
        }
    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bluetooth_devices);

        Toolbar toolbar = findViewById(R.id.toolbar_bluetooth_devices);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        RecyclerView recyclerView = findViewById(R.id.bluetooth_devices_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        deviceAdapter = new BluetoothDeviceAdapter(discoveredDevices, this);
        recyclerView.setAdapter(deviceAdapter);

        // Make refresh button clickable to reload mock data
        View refreshBtn = findViewById(R.id.refresh_button_card); 
        // Note: ID was updated in layout to refresh_button_card
        if (refreshBtn != null) {
             refreshBtn.setOnClickListener(v -> startDiscovery());
        }

        checkPermissionsAndStartDiscovery();
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void checkPermissionsAndStartDiscovery() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            
            requestPermissionsLauncher.launch(new String[]{
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.ACCESS_FINE_LOCATION
            });
        } else {
            startDiscovery();
        }
    }

    private void startDiscovery() {
        // Mock data generation to match reference image
        discoveredDevices.clear();
        discoveredDevices.add(new BluetoothDeviceModel("CNC Machine X1", "00:11:22:33:44:55", "Strong"));
        discoveredDevices.add(new BluetoothDeviceModel("CNC Controller Pro", "AA:BB:CC:DD:EE:FF", "Medium"));
        discoveredDevices.add(new BluetoothDeviceModel("Workshop CNC", "12:34:56:78:90:AB", "Weak"));
        
        deviceAdapter.notifyDataSetChanged();
        
        findViewById(R.id.scan_text).postDelayed(() -> {
             // Optional: Stop animation or change text after some time
        }, 3000);
    }


    @Override
    public void onDeviceConnect(BluetoothDeviceModel device) {
        Intent intent = new Intent(this, BluetoothPairingActivity.class);
        // Pass device details to the next activity
        intent.putExtra("device_address", device.getAddress());
        intent.putExtra("device_name", device.getName());
        startActivity(intent);
    }

}
