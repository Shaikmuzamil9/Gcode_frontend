package com.simats.gcode.terms;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.simats.gcode.R;

public class PermissionsManagerActivity extends AppCompatActivity {

    private SwitchMaterial cameraSwitch;
    private SwitchMaterial storageSwitch;
    private SwitchMaterial bluetoothSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_permissions_manager);

        Toolbar toolbar = findViewById(R.id.toolbar_permissions);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        cameraSwitch = findViewById(R.id.switch_camera);
        storageSwitch = findViewById(R.id.switch_storage);
        bluetoothSwitch = findViewById(R.id.switch_bluetooth);

        setupPermissionSwitches();

        toolbar.setNavigationOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        updatePermissionStates();
    }

    private void setupPermissionSwitches() {
        cameraSwitch.setOnClickListener(v -> openAppSettings());
        storageSwitch.setOnClickListener(v -> openAppSettings());
        bluetoothSwitch.setOnClickListener(v -> openAppSettings());
    }

    private void updatePermissionStates() {
        cameraSwitch.setChecked(ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED);
        storageSwitch.setChecked(ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED);
        // TODO: Add Bluetooth permission check when implemented
        bluetoothSwitch.setChecked(false); // Placeholder
    }

    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", getPackageName(), null);
        intent.setData(uri);
        startActivity(intent);
    }
}
