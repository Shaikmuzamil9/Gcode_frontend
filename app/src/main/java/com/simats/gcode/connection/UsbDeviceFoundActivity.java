package com.simats.gcode.connection;

import android.content.Intent;
import android.hardware.usb.UsbDevice;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.simats.gcode.R;

public class UsbDeviceFoundActivity extends AppCompatActivity {

    private UsbDevice device;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_usb_device_found);

        Toolbar toolbar = findViewById(R.id.toolbar_usb_device_found);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        device = getIntent().getParcelableExtra(android.hardware.usb.UsbManager.EXTRA_DEVICE);

        TextView deviceName = findViewById(R.id.device_name_text);
        TextView deviceType = findViewById(R.id.device_type_text);
        TextView deviceSpeed = findViewById(R.id.device_speed_text);

        if (device != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                String productName = device.getProductName();
                deviceName.setText(productName != null ? productName : "Unknown Device");
            } else {
                deviceName.setText(device.getDeviceName());
            }
            deviceType.setText("USB " + (device.getDeviceClass() == 0 ? "2.0/3.0" : "Device")); 
            deviceSpeed.setText("480 Mbps"); 
        } else {
            // Mock data for UI testing if no real device is passed
            deviceName.setText("CNC Machine X1");
            deviceType.setText("USB 3.0");
            deviceSpeed.setText("480 Mbps");
        }

        Button confirmButton = findViewById(R.id.confirm_connection_button);
        confirmButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(UsbDeviceFoundActivity.this, UsbConnectedActivity.class);
                if (device != null) {
                    intent.putExtra(android.hardware.usb.UsbManager.EXTRA_DEVICE, device);
                }
                startActivity(intent);
            }
        });

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}