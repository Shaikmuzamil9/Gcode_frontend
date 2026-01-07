package com.simats.gcode.connection;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.simats.gcode.R;
import com.simats.gcode.gcode.GCodeRepository;

import java.io.IOException;
import java.util.Arrays;
import java.util.UUID;

public class BluetoothConnectionActivity extends AppCompatActivity implements GCodeTransferManager.TransferListener {
    private static final String TAG = "BTConnectionActivity";
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    private BluetoothSocket bluetoothSocket;
    private GCodeTransferManager transferManager;
    private Button transferButton;
    private TextView statusTextView;
    private String deviceAddress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bluetooth_connection);

        deviceAddress = getIntent().getStringExtra("device_address");
        String deviceName = getIntent().getStringExtra("device_name");

        Toolbar toolbar = findViewById(R.id.toolbar_connection);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TextView deviceNameTextView = findViewById(R.id.device_name_text); // Assuming this ID or similar exists
        if (deviceNameTextView != null) deviceNameTextView.setText(deviceName != null ? deviceName : "CNC Machine");

        statusTextView = findViewById(R.id.connection_status_text); // Assuming this ID or similar exists

        transferButton = findViewById(R.id.transfer_gcode_button);
        transferButton.setOnClickListener(v -> startGCodeTransfer());

        connectToDevice();

        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void connectToDevice() {
        ConnectionManager cm = ConnectionManager.getInstance();
        if (cm.isConnected()) {
             // Already connected via DeviceScanActivity
             if (statusTextView != null) statusTextView.setText("Connected");
             Toast.makeText(this, "Connected to " + cm.getConnection().getConnectionName(), Toast.LENGTH_SHORT).show();
             return;
        }

        if (deviceAddress == null) {
            Toast.makeText(this, "No device address provided", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
                BluetoothDevice device = adapter.getRemoteDevice(deviceAddress);
                bluetoothSocket = device.createRfcommSocketToServiceRecord(SPP_UUID);
                bluetoothSocket.connect();

                runOnUiThread(() -> {
                    Toast.makeText(this, "Connected to " + device.getName(), Toast.LENGTH_SHORT).show();
                    if (statusTextView != null) statusTextView.setText("Connected");
                });
            } catch (IOException e) {
                Log.e(TAG, "Connection failed", e);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Connection failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    finish();
                });
            }
        }).start();
    }

    private void startGCodeTransfer() {
        String gcode = GCodeRepository.getInstance().getGCode();
        if (gcode == null || gcode.isEmpty()) {
            Toast.makeText(this, "No G-Code to transfer", Toast.LENGTH_SHORT).show();
            return;
        }

        ConnectionManager cm = ConnectionManager.getInstance();
        if (!cm.isConnected()) {
            Toast.makeText(this, "Not connected to CNC", Toast.LENGTH_SHORT).show();
             // Maybe try to reconnect or show status
            return;
        }

        // Launch the Visual Transfer Screen
        android.content.Intent intent = new android.content.Intent(this, TransferProgressActivity.class);
        startActivity(intent);
    }

    @Override
    public void onProgressUpdate(int currentLine, int totalLines, String currentGCode) {
        if (statusTextView != null) {
            statusTextView.setText(String.format("Sending line %d/%d", currentLine, totalLines));
        }
    }

    @Override
    public void onTransferComplete() {
        Toast.makeText(this, "Transfer Complete!", Toast.LENGTH_LONG).show();
        transferButton.setEnabled(true);
        transferButton.setText("Transfer G-Code Again");
        if (statusTextView != null) statusTextView.setText("Done");
    }

    @Override
    public void onTransferPaused() {}

    @Override
    public void onTransferResumed() {}

    @Override
    public void onTransferError(String error) {
        Toast.makeText(this, "Transfer Error: " + error, Toast.LENGTH_LONG).show();
        transferButton.setEnabled(true);
        transferButton.setText("Retry Transfer");
    }

    @Override
    public void onEmergencyStop() {
        Toast.makeText(this, "Emergency Stop!", Toast.LENGTH_SHORT).show();
        transferButton.setEnabled(true);
        transferButton.setText("Restart Transfer");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (transferManager != null) transferManager.stopTransfer();
        try {
            if (bluetoothSocket != null) bluetoothSocket.close();
        } catch (IOException e) {
            Log.e(TAG, "Error closing socket", e);
        }
    }
}

