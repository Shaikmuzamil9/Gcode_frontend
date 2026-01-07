package com.simats.gcode.settings;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.simats.gcode.R;
import com.simats.gcode.network.ApiService;
import com.simats.gcode.network.RetrofitClient;
import com.simats.gcode.network.response.GenericResponse;

import org.json.JSONObject;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileSettingsActivity extends AppCompatActivity {

    private static final String TAG = "ProfileSettingsActivity";
    private EditText nameEditText, emailEditText, passwordEditText;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_settings);

        SharedPreferences prefs = getSharedPreferences("APP_PREFS", MODE_PRIVATE);
        userId = prefs.getInt("user_id", 0);

        Toolbar toolbar = findViewById(R.id.toolbar_profile);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        nameEditText = findViewById(R.id.et_full_name);
        emailEditText = findViewById(R.id.et_email);
        passwordEditText = findViewById(R.id.et_password);

        loadUserProfile();

        Button saveChangesButton = findViewById(R.id.btn_save_profile);
        saveChangesButton.setOnClickListener(v -> updateProfile());

        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadUserProfile() {
        if (userId == 0) return;

        ApiService apiService = RetrofitClient.getApiService();
        Map<String, String> body = new HashMap<>();
        body.put("user_id", String.valueOf(userId));

        apiService.getProfile(body).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String jsonString = response.body().string();
                        JSONObject jsonObject = new JSONObject(jsonString);
                        if (jsonObject.getString("status").equals("success")) {
                            JSONObject profile = jsonObject.getJSONObject("profile");
                            runOnUiThread(() -> {
                                try {
                                    nameEditText.setText(profile.optString("username", ""));
                                    emailEditText.setText(profile.optString("email", ""));
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            });
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing profile", e);
                    }
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.e(TAG, "Failed to load profile", t);
            }
        });
    }

    private void updateProfile() {
        String name = nameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        ApiService apiService = RetrofitClient.getApiService();
        Map<String, Object> body = new HashMap<>();
        body.put("user_id", userId);
        body.put("username", name);
        body.put("email", email);

        apiService.updateProfile(body).enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (!password.isEmpty()) {
                        changePassword(password);
                    } else {
                        Toast.makeText(ProfileSettingsActivity.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(ProfileSettingsActivity.this, "Update failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<GenericResponse> call, Throwable t) {
                Toast.makeText(ProfileSettingsActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void changePassword(String newPassword) {
        ApiService apiService = RetrofitClient.getApiService();
        Map<String, String> body = new HashMap<>();
        body.put("user_id", String.valueOf(userId));
        body.put("new_password", newPassword);

        apiService.changePassword(body).enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(ProfileSettingsActivity.this, "Profile and password updated", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ProfileSettingsActivity.this, "Profile updated, but password change failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<GenericResponse> call, Throwable t) {
                Toast.makeText(ProfileSettingsActivity.this, "Password update failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
