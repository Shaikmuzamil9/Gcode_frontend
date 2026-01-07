package com.simats.gcode.settings;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.simats.gcode.R;
import com.simats.gcode.terms.AboutAppActivity;
import com.simats.gcode.terms.PermissionsManagerActivity;
import com.simats.gcode.terms.PrivacyPolicyActivity;
import com.simats.gcode.terms.TermsConditionsActivity;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = findViewById(R.id.toolbar_settings);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Profile Settings
        findViewById(R.id.card_profile).setOnClickListener(v -> 
            startActivity(new Intent(this, ProfileSettingsActivity.class)));

        // App Preferences
        findViewById(R.id.card_preferences).setOnClickListener(v -> 
            startActivity(new Intent(this, AppPreferencesActivity.class)));

        // Privacy Policy
        findViewById(R.id.card_privacy).setOnClickListener(v -> 
            startActivity(new Intent(this, PrivacyPolicyActivity.class)));

        // Terms & Conditions
        findViewById(R.id.card_terms).setOnClickListener(v -> 
            startActivity(new Intent(this, TermsConditionsActivity.class)));

        // Permissions Manager
        findViewById(R.id.card_permissions).setOnClickListener(v -> 
            startActivity(new Intent(this, PermissionsManagerActivity.class)));

        // About App
        findViewById(R.id.card_about).setOnClickListener(v -> 
            startActivity(new Intent(this, AboutAppActivity.class)));
    }
}