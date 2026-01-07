package com.simats.gcode.settings;

import android.content.Intent;
import android.os.Bundle;

import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;

import com.simats.gcode.terms.AboutAppActivity;
import com.simats.gcode.terms.PermissionsManagerActivity;
import com.simats.gcode.terms.PrivacyPolicyActivity;
import com.simats.gcode.R;
import com.simats.gcode.terms.TermsConditionsActivity;
import com.simats.gcode.terms.AboutAppActivity;
import com.simats.gcode.terms.PermissionsManagerActivity;
import com.simats.gcode.terms.PrivacyPolicyActivity;
import com.simats.gcode.terms.TermsConditionsActivity;

public class SettingsFragment extends PreferenceFragmentCompat {

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.root_preferences, rootKey);

        findPreference("profile_settings").setOnPreferenceClickListener(preference -> {
            startActivity(new Intent(getActivity(), ProfileSettingsActivity.class));
            return true;
        });

        findPreference("app_preferences").setOnPreferenceClickListener(preference -> {
            startActivity(new Intent(getActivity(), AppPreferencesActivity.class));
            return true;
        });

        findPreference("privacy_policy").setOnPreferenceClickListener(preference -> {
            startActivity(new Intent(getActivity(), PrivacyPolicyActivity.class));
            return true;
        });

        findPreference("terms_conditions").setOnPreferenceClickListener(preference -> {
            startActivity(new Intent(getActivity(), TermsConditionsActivity.class));
            return true;
        });

        findPreference("permissions_manager").setOnPreferenceClickListener(preference -> {
            startActivity(new Intent(getActivity(), PermissionsManagerActivity.class));
            return true;
        });

        findPreference("about_app").setOnPreferenceClickListener(preference -> {
            startActivity(new Intent(getActivity(), AboutAppActivity.class));
            return true;
        });
    }
}