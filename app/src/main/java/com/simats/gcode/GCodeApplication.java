package com.simats.gcode;

import android.app.Application;
import android.util.Log;
import com.simats.gcode.network.RetrofitClient; // Commented out to isolate startup crashes

public class GCodeApplication extends Application {
    private static final String TAG = "STRICT_DEBUG";

    @Override
    public void onCreate() {
        super.onCreate();
        Log.e(TAG, "************************************************");
        Log.e(TAG, "!!! GCODE APPLICATION STARTING !!!");
        Log.e(TAG, "************************************************");
        
        try {
            Log.d(TAG, "Calling RetrofitClient.initialize(this)...");
            RetrofitClient.initialize(getApplicationContext());
            Log.d(TAG, "RetrofitClient.initialize(this) completed.");
            Log.d(TAG, "Current BASE_URL: " + RetrofitClient.getBaseUrl());
        } catch (Throwable t) {
            Log.e(TAG, "CRITICAL ERROR: RetrofitClient.initialize failed!", t);
        }
    }

}
