package com.simats.gcode.auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import com.simats.gcode.MainActivity;
import com.simats.gcode.R;
import com.simats.gcode.tutorial.TutorialActivity;

public class SplashActivity extends AppCompatActivity {
    private static final String TAG = "STRICT_DEBUG";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.e(TAG, "!!! SPLASH ACTIVITY ON CREATE !!!");
        setContentView(R.layout.activity_splash);

        new Handler().postDelayed(() -> {
            SharedPreferences prefs = getSharedPreferences("APP_PREFS", MODE_PRIVATE);
            int userId = prefs.getInt("user_id", 0);
            boolean tutorialCompleted = prefs.getBoolean("tutorialCompleted", false);

            Intent intent;
            if (userId == 0) {
                // Not logged in
                intent = new Intent(SplashActivity.this, WelcomeActivity.class);
            } else if (!tutorialCompleted) {
                // Logged in but tutorial not finished
                intent = new Intent(SplashActivity.this, TutorialActivity.class);
            } else {
                // Logged in and tutorial finished
                intent = new Intent(SplashActivity.this, MainActivity.class);
            }

            Log.d(TAG, "Splash routing to: " + intent.getComponent().getShortClassName());
            startActivity(intent);
            finish();
        }, 1500);
    }
}
