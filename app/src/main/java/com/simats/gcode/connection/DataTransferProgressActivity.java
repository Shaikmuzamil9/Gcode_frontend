package com.simats.gcode.connection;

import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.simats.gcode.R;
import com.simats.gcode.gcode.GCodeRepository;

import java.io.IOException;
import java.util.Arrays;

public class DataTransferProgressActivity extends AppCompatActivity implements GCodeTransferManager.TransferListener {
    private static final String TAG = "DataTransferActivity";

    private ProgressBar progressBar;
    private TextView progressText;
    private TextView statusText;
    private UsbSerialManager usbSerialManager;
    private GCodeTransferManager transferManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_data_transfer_progress);

        Toolbar toolbar = findViewById(R.id.toolbar_data_transfer);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        progressBar = findViewById(R.id.progress_bar);
        progressText = findViewById(R.id.progress_text);
        statusText = findViewById(R.id.status_text); // Assuming this ID exists or matching layout

        UsbDevice device = getIntent().getParcelableExtra(UsbManager.EXTRA_DEVICE);
        if (device != null) {
            startUsbTransfer(device);
        } else {
            Toast.makeText(this, "No USB device found", Toast.LENGTH_SHORT).show();
            finish();
        }

        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void startUsbTransfer(UsbDevice device) {
        String gcode = GCodeRepository.getInstance().getGCode();
        if (gcode == null || gcode.isEmpty()) {
            Toast.makeText(this, "No G-Code to transfer", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        new Thread(() -> {
            try {
                UsbManager usbManager = (UsbManager) getSystemService(USB_SERVICE);
                usbSerialManager = new UsbSerialManager(usbManager, device);
                usbSerialManager.connect();

                transferManager = new GCodeTransferManager(
                        usbSerialManager.getOutputStream(),
                        usbSerialManager.getInputStream(),
                        Arrays.asList(gcode.split("\n")),
                        this
                );
                
                transferManager.startTransfer();
                
            } catch (IOException e) {
                Log.e(TAG, "USB Connection/Transfer failed", e);
                runOnUiThread(() -> {
                    Toast.makeText(this, "USB Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    finish();
                });
            }
        }).start();
    }

    @Override
    public void onProgressUpdate(int currentLine, int totalLines, String currentGCode) {
        int percent = (int) ((currentLine / (float) totalLines) * 100);
        progressBar.setProgress(percent);
        progressText.setText(percent + "%");
        // Update "Sending..." status if needed
    }

    @Override
    public void onTransferComplete() {
        Toast.makeText(this, "USB Transfer Complete!", Toast.LENGTH_LONG).show();
        finish();
    }

    @Override
    public void onTransferPaused() {}

    @Override
    public void onTransferResumed() {}

    @Override
    public void onTransferError(String error) {
        Toast.makeText(this, "Transfer Error: " + error, Toast.LENGTH_LONG).show();
        finish();
    }

    @Override
    public void onEmergencyStop() {
        Toast.makeText(this, "Emergency Stop!", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (transferManager != null) transferManager.stopTransfer();
        if (usbSerialManager != null) usbSerialManager.close();
    }
}
