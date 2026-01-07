package com.simats.gcode.connection;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import com.simats.gcode.R;

public class BluetoothPairingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bluetooth_pairing);

        ImageView stepDiscovering = findViewById(R.id.step_discovering_icon);
        ImageView stepEstablishing = findViewById(R.id.step_establishing_icon);
        ImageView stepVerifying = findViewById(R.id.step_verifying_icon);

        // Initial state
        stepDiscovering.setVisibility(View.GONE);
        stepEstablishing.setVisibility(View.GONE);
        stepVerifying.setVisibility(View.GONE);

        String deviceAddress = getIntent().getStringExtra("device_address");
        String deviceName = getIntent().getStringExtra("device_name");

        // Simulate pairing process
        Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(() -> {
            // Step 1: Discovering complete
            stepDiscovering.setVisibility(View.VISIBLE);
             // In a real app, you might show a spinner for the NEXT step here
            handler.postDelayed(() -> {
                // Step 2: Establishing complete
                stepEstablishing.setVisibility(View.VISIBLE);
                stepEstablishing.setImageResource(R.drawable.ic_check_circle);
                stepEstablishing.setColorFilter(getResources().getColor(R.color.green_theme_color)); // Or #4CAF50
                // Note: I'm just setting it visible for now as per layout, but ideally should switch drawable
                
                handler.postDelayed(() -> {
                    // Step 3: Verifying complete
                    stepVerifying.setVisibility(View.VISIBLE);
                    stepVerifying.setImageResource(R.drawable.ic_check_circle);
                    stepVerifying.setColorFilter(0xFF4CAF50); // Hardcoded green for safety if color resource missing

                    // Navigate to connected screen
                    Intent intent = new Intent(this, BluetoothConnectionActivity.class);
                    intent.putExtra("device_address", deviceAddress);
                    intent.putExtra("device_name", deviceName);
                    startActivity(intent);
                    finish();
                }, 1500);
            }, 1500);
        }, 1000);

    }
}