package com.simats.gcode.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.simats.gcode.R;
import com.simats.gcode.network.ApiService;
import com.simats.gcode.network.RetrofitClient;
import com.simats.gcode.network.response.ForgotPasswordResponse;
import com.simats.gcode.network.response.GenericResponse;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OtpVerificationActivity extends AppCompatActivity {

    private EditText et1, et2, et3, et4;
    private Button verifyBtn;
    private TextView resendBtn;
    private String email;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp_verification);

        email = getIntent().getStringExtra("email");
        apiService = RetrofitClient.getApiService();

        et1 = findViewById(R.id.otp1);
        et2 = findViewById(R.id.otp2);
        et3 = findViewById(R.id.otp3);
        et4 = findViewById(R.id.otp4);
        verifyBtn = findViewById(R.id.verifyOtpBtn);
        resendBtn = findViewById(R.id.resendOtpText);

        setupOtpInputs();

        verifyBtn.setOnClickListener(v -> verifyOtp());
        resendBtn.setOnClickListener(v -> resendOtp());
        
        View backArrow = findViewById(R.id.iv_back); 
        if(backArrow != null) {
            backArrow.setOnClickListener(v -> finish());
        }
    }

    private void setupOtpInputs() {
        EditText[] edits = {et1, et2, et3, et4};
        for (int i = 0; i < edits.length; i++) {
            final int index = i;
            edits[i].addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (s.length() == 1 && index < edits.length - 1) {
                        edits[index + 1].requestFocus();
                    }
                }
                @Override
                public void afterTextChanged(Editable s) {}
            });
            
            edits[i].setOnKeyListener((v, keyCode, event) -> {
                if(keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN) {
                     if(edits[index].getText().toString().isEmpty() && index > 0) {
                         edits[index - 1].requestFocus();
                     }
                }
                return false;
            });
        }
    }

    private void verifyOtp() {
        String code = et1.getText().toString() + et2.getText().toString() + 
                      et3.getText().toString() + et4.getText().toString();

        if (code.length() != 4) {
            Toast.makeText(this, "Please enter 4-digit code", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, String> body = new HashMap<>();
        body.put("email", email);
        body.put("otp", code);

        apiService.verifyOtp(body).enqueue(new Callback<GenericResponse>() {
            @Override
            public void onResponse(Call<GenericResponse> call, Response<GenericResponse> response) {
                if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                    Toast.makeText(OtpVerificationActivity.this, "Verified!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(OtpVerificationActivity.this, ResetPasswordActivity.class);
                    intent.putExtra("email", email);
                    intent.putExtra("otp", code);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(OtpVerificationActivity.this, "Invalid OTP", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<GenericResponse> call, Throwable t) {
                Toast.makeText(OtpVerificationActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void resendOtp() {
        Map<String, String> body = new HashMap<>();
        body.put("email", email);

        apiService.forgotPassword(body).enqueue(new Callback<ForgotPasswordResponse>() {
            @Override
            public void onResponse(Call<ForgotPasswordResponse> call, Response<ForgotPasswordResponse> response) {
                if (response.isSuccessful()) {
                    // Check if message contains OTP (Debug mode) and show it
                    String msg = "OTP Resent";
                    if(response.body() != null && response.body().getMessage() != null) {
                        msg = response.body().getMessage();
                    }
                    Toast.makeText(OtpVerificationActivity.this, msg, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(OtpVerificationActivity.this, "Failed to resend", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<ForgotPasswordResponse> call, Throwable t) {
                Toast.makeText(OtpVerificationActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
