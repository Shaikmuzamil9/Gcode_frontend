package com.simats.gcode.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.simats.gcode.R;
import com.simats.gcode.network.ApiService;
import com.simats.gcode.network.RetrofitClient;
import com.simats.gcode.network.response.ForgotPasswordResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForgotPasswordActivity extends AppCompatActivity {

    private static final String TAG = "ForgotPasswordActivity";

    private EditText emailEditText;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        emailEditText = findViewById(R.id.editTextTextEmailAddress3);
        apiService = RetrofitClient.getApiService();

        findViewById(R.id.sendResetLinkBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validateAndSendOtp();
            }
        });
    }

    private void validateAndSendOtp() {
        String email = emailEditText.getText().toString().trim();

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

        // Create JSON body as a Map
        Map<String, String> body = new HashMap<>();
        body.put("email", email);

        // Change: Calling forgotPassword with Map for JSON body
        Call<ForgotPasswordResponse> call = apiService.forgotPassword(body);
        call.enqueue(new Callback<ForgotPasswordResponse>() {
            @Override
            public void onResponse(Call<ForgotPasswordResponse> call, Response<ForgotPasswordResponse> response) {
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    Toast.makeText(ForgotPasswordActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(ForgotPasswordActivity.this, OtpVerificationActivity.class);
                    intent.putExtra("email", email); // Pass email to the next activity
                    startActivity(intent);
                    finish();
                } else {
                    String errorMessage = "Failed to send OTP.";
                    if (response.body() != null && response.body().getMessage() != null) {
                        errorMessage += " " + response.body().getMessage();
                    } else if (!response.isSuccessful()) {
                        try {
                            if (response.errorBody() != null) {
                                errorMessage += "\n" + response.errorBody().string();
                            }
                        } catch (IOException e) {
                            Log.e(TAG, "Error reading error body", e);
                        }
                    }
                    Log.e(TAG, "API Error: " + errorMessage + " (Code: " + response.code() + ")");
                    Toast.makeText(ForgotPasswordActivity.this, "Error " + response.code() + ": " + errorMessage, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ForgotPasswordResponse> call, Throwable t) {
                Log.e(TAG, "Network call failed", t);
                Toast.makeText(ForgotPasswordActivity.this, "Failed to send OTP: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
