package com.simats.gcode.connection;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.simats.gcode.R;

public class UsbConnectedActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_usb_connected);

        Toolbar toolbar = findViewById(R.id.toolbar_usb_connected);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        android.hardware.usb.UsbDevice device = getIntent().getParcelableExtra(android.hardware.usb.UsbManager.EXTRA_DEVICE);

        Button transferButton = findViewById(R.id.transfer_gcode_button);
        transferButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(UsbConnectedActivity.this, DataTransferProgressActivity.class);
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