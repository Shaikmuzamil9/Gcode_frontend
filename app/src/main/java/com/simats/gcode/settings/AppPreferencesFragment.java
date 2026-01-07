package com.simats.gcode.settings;

import android.os.Bundle;

import androidx.preference.PreferenceFragmentCompat;

import com.simats.gcode.R;

public class AppPreferencesFragment extends PreferenceFragmentCompat {

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.app_preferences, rootKey);
    }
}