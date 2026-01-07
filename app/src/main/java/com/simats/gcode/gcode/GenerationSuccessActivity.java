package com.simats.gcode.gcode;

import android.content.Intent;
import android.os.Bundle;
import com.simats.gcode.ChoosePreviewModeActivity;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.simats.gcode.R;

public class GenerationSuccessActivity extends AppCompatActivity {

    private TextView gcodePreviewText;
    private String generatedGCode = "";
    private String gcodePath = "";
    private int lineCount = 0;
    private double fileSizeKb = 0.0;
    private double durationMins = 0.0;
    private boolean isLoading = true;
    private Button viewFullCodeButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_generation_success);

        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        gcodePreviewText = findViewById(R.id.gcode_preview_text);
        viewFullCodeButton = findViewById(R.id.view_full_code_button);
        Button previewToolpathButton = findViewById(R.id.preview_toolpath_button);

        // Disable buttons until G-code is loaded
        viewFullCodeButton.setEnabled(false);
        previewToolpathButton.setEnabled(false);
        
        gcodePreviewText.setText("Loading G-code...");

        // Get the G-code path and stats from the intent
        gcodePath = getIntent().getStringExtra("gcodePath");
        lineCount = getIntent().getIntExtra("lineCount", 0);
        fileSizeKb = getIntent().getDoubleExtra("fileSizeKb", 0.0);
        durationMins = getIntent().getDoubleExtra("durationMins", 0.0);
        
        if (gcodePath != null && !gcodePath.isEmpty()) {
            // Fetch the G-code content from the server
            fetchGCodeContent(gcodePath);
        } else {
            Toast.makeText(this, "No G-code path provided", Toast.LENGTH_SHORT).show();
            gcodePreviewText.setText("Error: No G-code path");
            isLoading = false;
        }

        viewFullCodeButton.setOnClickListener(v -> {
            if (!isLoading && !generatedGCode.isEmpty()) {
                Intent intent = new Intent(GenerationSuccessActivity.this, GCodeDetailsActivity.class);
                intent.putExtra("gcodePath", gcodePath);
                intent.putExtra("lineCount", lineCount);
                intent.putExtra("fileSizeKb", fileSizeKb);
                intent.putExtra("durationMins", durationMins);
                startActivity(intent);
            } else {
                Toast.makeText(this, "G-code is still loading, please wait...", Toast.LENGTH_SHORT).show();
            }
        });

        previewToolpathButton.setOnClickListener(v -> {
            if (!isLoading && !generatedGCode.isEmpty()) {
                Intent intent = new Intent(GenerationSuccessActivity.this, ChoosePreviewModeActivity.class);
                intent.putExtra("gcodePath", gcodePath);
                startActivity(intent);
            } else {
                Toast.makeText(this, "G-code is still loading, please wait...", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchGCodeContent(String path) {
        new Thread(() -> {
            try {
                // Build the full URL
                String baseUrl = getString(com.simats.gcode.R.string.backend_url);
                if (baseUrl == null || baseUrl.isEmpty()) {
                    baseUrl = "http://192.168.1.23:5000/";
                }
                
                if (baseUrl.endsWith("/")) {
                    baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
                }

                String fullUrl = baseUrl + path;

                
                // Fetch the content
                java.net.URL url = new java.net.URL(fullUrl);
                java.net.HttpURLConnection connection = (java.net.HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000); // 10 second timeout
                connection.setReadTimeout(10000);
                
                java.io.BufferedReader reader = new java.io.BufferedReader(
                    new java.io.InputStreamReader(connection.getInputStream())
                );
                
                StringBuilder content = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    content.append(line).append("\n");
                }
                reader.close();
                
                generatedGCode = content.toString();
                GCodeRepository.getInstance().setGCode(generatedGCode);
                
                // Update UI on main thread
                runOnUiThread(() -> {
                    isLoading = false;
                    // Show preview (first 200 characters)
                    String preview = generatedGCode.length() > 200 
                        ? generatedGCode.substring(0, 200) + "\n..." 
                        : generatedGCode;
                    gcodePreviewText.setText(preview);
                    
                    // Enable buttons now that G-code is loaded
                    viewFullCodeButton.setEnabled(true);
                    findViewById(R.id.preview_toolpath_button).setEnabled(true);
                    
                    Toast.makeText(this, "G-code loaded successfully!", Toast.LENGTH_SHORT).show();
                });
                
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    isLoading = false;
                    Toast.makeText(this, "Failed to load G-code: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    gcodePreviewText.setText("Error loading G-code: " + e.getMessage());
                });
            }
        }).start();
    }
}
