package com.simats.gcode.gcode;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Log;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.simats.gcode.auth.LoginActivity;
import com.simats.gcode.network.ApiService;
import com.simats.gcode.network.RetrofitClient;
import com.simats.gcode.network.response.UploadResponse;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.simats.gcode.R;

public class GCodeProcessingActivity extends AppCompatActivity {

    private static final String TAG = "GCodeProcessingActivity";
    private Uri imageUri;
    private int threshold;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gcode_processing);

        String imageUriString = getIntent().getStringExtra("imageUri");
        if (imageUriString == null) {
            Toast.makeText(this, "Error: No image URI provided.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        imageUri = Uri.parse(imageUriString);

        String thresholdString = getIntent().getStringExtra("threshold");
        
        if (thresholdString != null && !thresholdString.isEmpty()) {
            try {
                threshold = Integer.parseInt(thresholdString);
            } catch (NumberFormatException e) {
                threshold = 32; // Default on error
            }
        } else {
            threshold = 32; // Default value
        }
        uploadImageForGcodeGeneration();
    }

    private void uploadImageForGcodeGeneration() {
        SharedPreferences prefs = getSharedPreferences("APP_PREFS", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", 0);

        if (userId == 0) {
            Toast.makeText(this, "User not logged in. Please log in again.", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        new Thread(() -> {
            try (InputStream inputStream = getContentResolver().openInputStream(imageUri)) {
                if (inputStream == null) {
                    runOnUiThread(() -> Toast.makeText(this, "Error: Unable to open input stream", Toast.LENGTH_LONG).show());
                    finish();
                    return;
                }
                byte[] fileBytes = getBytes(inputStream);

                // Create Multipart request parts
                RequestBody userIdPart = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(userId));
                RequestBody feedRatePart = RequestBody.create(MediaType.parse("text/plain"), "1000");
                RequestBody spindleSpeedPart = RequestBody.create(MediaType.parse("text/plain"), "12000");
                RequestBody cutDepthPart = RequestBody.create(MediaType.parse("text/plain"), "2.5");
                RequestBody thresholdPart = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(threshold));
                RequestBody pathTypePart = RequestBody.create(MediaType.parse("text/plain"), "Outline");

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
                            String gcodePath = response.body().getGcodePath();
                            Intent intent = new Intent(GCodeProcessingActivity.this, GenerationSuccessActivity.class);
                            intent.putExtra("gcodePath", gcodePath);
                            startActivity(intent);
                        } else {
                            String errorMsg = "G-code generation failed.";
                            try {
                                if (response.errorBody() != null) {
                                    errorMsg += " Server said: " + response.errorBody().string();
                                }
                            } catch (IOException e) {
                                Log.e(TAG, "Error parsing error response", e);
                            }
                            final String finalErrorMsg = errorMsg;
                            runOnUiThread(() -> Toast.makeText(GCodeProcessingActivity.this, finalErrorMsg, Toast.LENGTH_LONG).show());
                        }
                        finish();
                    }

                    @Override
                    public void onFailure(Call<UploadResponse> call, Throwable t) {
                        runOnUiThread(() -> Toast.makeText(GCodeProcessingActivity.this, "Network failure: " + t.getMessage(), Toast.LENGTH_LONG).show());
                        finish();
                    }
                });
            } catch (IOException e) {
                runOnUiThread(() -> Toast.makeText(this, "Error reading image file: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                finish();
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
