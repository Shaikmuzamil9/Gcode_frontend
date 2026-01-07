package com.simats.gcode.auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.simats.gcode.MainActivity;
import com.simats.gcode.R;
import com.simats.gcode.tutorial.TutorialActivity;

import com.simats.gcode.network.ApiService;
import com.simats.gcode.network.RetrofitClient;
import com.simats.gcode.network.response.LoginResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private EditText emailEditText;
    private EditText passwordEditText;

    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailEditText = findViewById(R.id.editTextTextEmailAddress);
        passwordEditText = findViewById(R.id.editTextTextPassword);

        apiService = RetrofitClient.getApiService();

        findViewById(R.id.signInBtn).setOnClickListener(v -> validateAndLogin());

        findViewById(R.id.signUpTv).setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, SignupActivity.class));
        });

        findViewById(R.id.forgotPasswordTv).setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class));
        });

        findViewById(R.id.tvSkipLogin).setOnClickListener(v -> {
            // Save mock user for offline mode
            SharedPreferences prefs = getSharedPreferences("APP_PREFS", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putInt("user_id", 999); // Mock ID
            editor.putString("userName", "Demo User");
            editor.putString("userEmail", "demo@example.com");
            editor.apply();

            Toast.makeText(LoginActivity.this, "Entered Offline Mode", Toast.LENGTH_SHORT).show();

            boolean tutorialCompleted = prefs.getBoolean("tutorialCompleted", false);
            Intent intent;
            if (tutorialCompleted) {
                intent = new Intent(LoginActivity.this, MainActivity.class);
            } else {
                intent = new Intent(LoginActivity.this, TutorialActivity.class);
            }
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void validateAndLogin() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Email is required");
            emailEditText.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.setError("Enter a valid email");
            emailEditText.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            passwordEditText.setError("Password is required");
            passwordEditText.requestFocus();
            return;
        }

        // Create the JSON body as a Map
        Map<String, String> body = new HashMap<>();
        body.put("email", email);
        body.put("password", password);

        if (apiService == null) {
            apiService = RetrofitClient.getApiService();
        }

        if (apiService == null) {
            Toast.makeText(this, "API Service not initialized", Toast.LENGTH_SHORT).show();
            return;
        }

        // Change: Calling loginUser with Map for JSON body
        Call<LoginResponse> call = apiService.loginUser(body);

        // Show loading state
        android.widget.ProgressBar progressBar = findViewById(R.id.loginProgressBar);
        android.view.View signInBtn = findViewById(R.id.signInBtn);
        
        if (progressBar != null) progressBar.setVisibility(android.view.View.VISIBLE);
        if (signInBtn != null) signInBtn.setEnabled(false);

        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                // Hide loading state
                if (progressBar != null) progressBar.setVisibility(android.view.View.GONE);
                if (signInBtn != null) signInBtn.setEnabled(true);

                if (!response.isSuccessful()) {
                    String errorBodyString = "";
                    try {
                        if (response.errorBody() != null) {
                            errorBodyString = response.errorBody().string();
                        }
                    } catch (IOException e) {
                        Log.e(TAG, "Error reading error body", e);
                    }
                    Log.e(TAG, "Login failed. HTTP Status: " + response.code() + " | Raw Response: " + errorBodyString);
                    Toast.makeText(LoginActivity.this, "Login failed. Code: " + response.code() + "\n" + errorBodyString, Toast.LENGTH_LONG).show();
                    return;
                }

                LoginResponse loginResponse = response.body();

                if (loginResponse == null) {
                    Log.e(TAG, "Login failed: Response body is null.");
                    Toast.makeText(LoginActivity.this, "Login failed: Empty response from server.", Toast.LENGTH_LONG).show();
                    return;
                }

                if ("success".equalsIgnoreCase(loginResponse.getStatus()) && loginResponse.getData() != null && loginResponse.getData().getId() > 0) {
                    // --- Success Case ---
                    User user = loginResponse.getData();
                    SharedPreferences prefs = getSharedPreferences("APP_PREFS", MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putInt("user_id", user.getId());
                    editor.putString("userName", user.getName());
                    editor.putString("userEmail", user.getEmail());
                    editor.apply();
                    
                    Log.d(TAG, "Saved user_id = " + user.getId());

                    Toast.makeText(LoginActivity.this, "Login successful", Toast.LENGTH_SHORT).show();

                    boolean tutorialCompleted = prefs.getBoolean("tutorialCompleted", false);
                    Intent intent;
                    if (tutorialCompleted) {
                        intent = new Intent(LoginActivity.this, MainActivity.class);
                    } else {
                        intent = new Intent(LoginActivity.this, TutorialActivity.class);
                    }
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();

                } else {
                    // --- Failure Case ---
                    String serverMessage = loginResponse.getMessage();
                    String errorMessage = "Invalid credentials or server error."; 
                    
                    // Specific fix for "Login successful" message but no data (backend bug workaround?)
                    if (serverMessage != null && !serverMessage.isEmpty()) {
                         errorMessage = serverMessage;
                    }

                    if ("Login successful".equalsIgnoreCase(serverMessage) && loginResponse.getData() == null) {
                        errorMessage = "Incomplete data from server (No User Data).";
                    } 

                    Toast.makeText(LoginActivity.this, "Login failed: " + errorMessage, Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Login failed. Server Response Body: " + new Gson().toJson(loginResponse));
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                // Hide loading state
                if (progressBar != null) progressBar.setVisibility(android.view.View.GONE);
                if (signInBtn != null) signInBtn.setEnabled(true);

                Log.e(TAG, "Network call failed", t);
                Toast.makeText(LoginActivity.this, "Network Error. Please use 'Skip Login' at the bottom to continue offline.", Toast.LENGTH_LONG).show();
            }
        });
    }
}
