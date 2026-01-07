package com.simats.gcode.connection;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.simats.gcode.R;

public class ConnectionMethodActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_connection_method);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        CardView cardViewBluetooth = findViewById(R.id.cardViewBluetooth);
        CardView cardViewUsb = findViewById(R.id.cardViewUsb);

        cardViewBluetooth.setOnClickListener(v -> {
            // Unify: Both go to DeviceScanActivity
            startActivity(new Intent(ConnectionMethodActivity.this, DeviceScanActivity.class));
        });

        cardViewUsb.setOnClickListener(v -> {
            // Unify: Both go to DeviceScanActivity (it scans USB too)
            startActivity(new Intent(ConnectionMethodActivity.this, DeviceScanActivity.class));
        });
    }

}
