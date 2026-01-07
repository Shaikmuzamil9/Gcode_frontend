package com.simats.gcode.gcode;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.simats.gcode.R;
import com.simats.gcode.auth.LoginActivity;
import com.simats.gcode.network.ApiService;
import com.simats.gcode.network.RetrofitClient;
import com.simats.gcode.network.response.UploadResponse;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import android.database.Cursor;
import android.provider.OpenableColumns;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GCodeParametersActivity extends AppCompatActivity {

    private static final String TAG = "GCodeParametersActivity";

    private EditText feedRateEditText;
    private EditText spindleSpeedEditText;
    private EditText cutDepthEditText;
    private AutoCompleteTextView pathTypeDropdown;

    private Uri imageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gcode_parameters);

        // Load user_id from SharedPreferences and log it
        SharedPreferences prefs = getSharedPreferences("APP_PREFS", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", 0);
        Log.d(TAG, "Loaded user_id = " + userId);

        feedRateEditText = findViewById(R.id.feed_rate_edit_text);
        spindleSpeedEditText = findViewById(R.id.spindle_speed_edit_text);
        cutDepthEditText = findViewById(R.id.cut_depth_edit_text);
        findViewById(R.id.back_button).setOnClickListener(v -> finish());
        pathTypeDropdown = findViewById(R.id.path_type_dropdown);

        // Set up the dropdown menu
        String[] pathTypes = new String[]{"Outline", "Drill"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(pathTypeDropdown.getContext(), R.layout.dropdown_menu_popup_item, pathTypes);
        pathTypeDropdown.setAdapter(adapter);

        // Get the image URI from the intent
        imageUri = Uri.parse(getIntent().getStringExtra("imageUri"));

        Button applySettingsButton = findViewById(R.id.apply_settings_button);
        applySettingsButton.setOnClickListener(v -> {
            if (validateInputs()) {
                generateGCode();
            }
        });
    }

    private boolean validateInputs() {
        if (TextUtils.isEmpty(feedRateEditText.getText())) {
            feedRateEditText.setError("Feed Rate is required");
            return false;
        }
        if (TextUtils.isEmpty(spindleSpeedEditText.getText())) {
            spindleSpeedEditText.setError("Spindle Speed is required");
            return false;
        }
        if (TextUtils.isEmpty(cutDepthEditText.getText())) {
            cutDepthEditText.setError("Cut Depth is required");
            return false;
        }
        if (TextUtils.isEmpty(pathTypeDropdown.getText())) {
            pathTypeDropdown.setError("Path Type is required");
            return false;
        }
        return true;
    }

    private void generateGCode() {
        // Get user ID from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("APP_PREFS", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", 0);

        if (userId == 0) {
            Toast.makeText(this, "User not logged in. Please log in again.", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return;
        }

        // Get values from EditText fields
        String feedRate = feedRateEditText.getText().toString();
        String spindleSpeed = spindleSpeedEditText.getText().toString();
        String cutDepth = cutDepthEditText.getText().toString();
        String threshold = "32"; // Default threshold value
        String pathType = pathTypeDropdown.getText().toString();

        new Thread(() -> {
            try (InputStream inputStream = getContentResolver().openInputStream(imageUri)) {
                if (inputStream == null) {
                    runOnUiThread(() -> Toast.makeText(this, "Error: Could not open image", Toast.LENGTH_SHORT).show());
                    return;
                }
                byte[] fileBytes = getBytes(inputStream);

                // Create Multipart request parts
                RequestBody userIdPart = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(userId));
                RequestBody feedRatePart = RequestBody.create(MediaType.parse("text/plain"), feedRate);
                RequestBody spindleSpeedPart = RequestBody.create(MediaType.parse("text/plain"), spindleSpeed);
                RequestBody cutDepthPart = RequestBody.create(MediaType.parse("text/plain"), cutDepth);
                RequestBody thresholdPart = RequestBody.create(MediaType.parse("text/plain"), threshold);
                RequestBody pathTypePart = RequestBody.create(MediaType.parse("text/plain"), pathType);

                RequestBody imageFileBody = RequestBody.create(MediaType.parse("image/*"), fileBytes);
                MultipartBody.Part imagePart = MultipartBody.Part.createFormData("image", getFileName(imageUri), imageFileBody);

                ApiService apiService = RetrofitClient.getApiService();
                Call<UploadResponse> call = apiService.convertImageToGcode(
                        userIdPart, imagePart, feedRatePart, spindleSpeedPart, cutDepthPart, thresholdPart, pathTypePart
                );

                call.enqueue(new Callback<UploadResponse>() {
                    @Override
                    public void onResponse(Call<UploadResponse> call, Response<UploadResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            runOnUiThread(() -> Toast.makeText(GCodeParametersActivity.this, "G-code generated successfully!", Toast.LENGTH_SHORT).show());
                            Intent intent = new Intent(GCodeParametersActivity.this, GenerationSuccessActivity.class);
                            intent.putExtra("gcodePath", response.body().getGcodePath());
                            // Pass stats
                            intent.putExtra("lineCount", response.body().getLineCount());
                            intent.putExtra("fileSizeKb", response.body().getFileSizeKb());
                            intent.putExtra("durationMins", response.body().getDurationMins());
                            startActivity(intent);
                        } else {
                            String errorBodyString = "";
                            try {
                                if (response.errorBody() != null) {
                                    errorBodyString = response.errorBody().string();
                                }
                            } catch (IOException e) {
                                Log.e(TAG, "Error reading error body", e);
                            }
                            String fullError = "G-code generation failed. Code: " + response.code() + "\n" + errorBodyString;
                            Log.e(TAG, fullError);
                            runOnUiThread(() -> Toast.makeText(GCodeParametersActivity.this, fullError, Toast.LENGTH_LONG).show());
                        }
                    }

                    @Override
                    public void onFailure(Call<UploadResponse> call, Throwable t) {
                        Log.e(TAG, "API call failed", t);
                        runOnUiThread(() -> Toast.makeText(GCodeParametersActivity.this, "G-code generation failed: " + t.getMessage(), Toast.LENGTH_SHORT).show());
                    }
                });

            } catch (IOException e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Failed to read image: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private byte[] getBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
        int bufferSize = 1024;
        byte[] buffer = new byte[bufferSize];
        int len;
        while ((len = inputStream.read(buffer)) != -1) {
            byteBuffer.write(buffer, 0, len);
        }
        return byteBuffer.toByteArray();
    }

    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (index != -1) {
                        result = cursor.getString(index);
                    }
                }
            }
        } else if (uri.getScheme().equals("file")) {
            result = new File(uri.getPath()).getName();
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) {
                result = result.substring(cut + 1);
            }
        }
        return result;
    }
}
