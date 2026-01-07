package com.simats.gcode.connection;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.simats.gcode.R;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class JobControlActivity extends AppCompatActivity {

    public static final String EXTRA_GCODE_FILE_PATH = "gcode_path";

    private TextView statusText;
    private TextView progressText;
    private ProgressBar progressBar;
    private Button pauseResumeButton;
    private Button stopButton;

    private GCodeSender msgSender;
    private List<String> gcodeLines;
    private boolean isPaused = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_control);

        statusText = findViewById(R.id.jobStatusText);
        progressText = findViewById(R.id.jobProgressText);
        progressBar = findViewById(R.id.jobProgressBar);
        pauseResumeButton = findViewById(R.id.pauseResumeButton);
        stopButton = findViewById(R.id.emergenecyStopButton);

        String filePath = getIntent().getStringExtra(EXTRA_GCODE_FILE_PATH);
        if (filePath == null) {
            Toast.makeText(this, "No G-code file provided", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadGCode(filePath);
        
        msgSender = new GCodeSender(new GCodeSender.JobListener() {
            @Override
            public void onProgress(int currentLine, int totalLines) {
                runOnUiThread(() -> {
                    progressBar.setMax(totalLines);
                    progressBar.setProgress(currentLine);
                    int percent = (int) ((currentLine / (float) totalLines) * 100);
                    progressText.setText(currentLine + " / " + totalLines + " (" + percent + "%)");
                });
            }

            @Override
            public void onJobCompleted() {
                runOnUiThread(() -> {
                     statusText.setText("Job Completed!");
                     Toast.makeText(JobControlActivity.this, "Job Done", Toast.LENGTH_LONG).show();
                     pauseResumeButton.setEnabled(false);
                });
            }

            @Override
            public void onJobPaused() {
                runOnUiThread(() -> {
                    statusText.setText("Status: PAUSED");
                    pauseResumeButton.setText("RESUME");
                    isPaused = true;
                });
            }

            @Override
            public void onError(String message) {
                 runOnUiThread(() -> {
                     statusText.setText("Error: " + message);
                     Toast.makeText(JobControlActivity.this, "Error: " + message, Toast.LENGTH_LONG).show();
                 });
            }

            @Override
            public void onDisconnected() {
                runOnUiThread(() -> {
                    statusText.setText("DISCONNECTED - Pausing Job");
                    isPaused = true;
                    pauseResumeButton.setText("RESUME (Reconnect first)");
                    // Here we relies on ConnectionManager auto-persistence
                });
            }
        });

        pauseResumeButton.setOnClickListener(v -> {
            if (isPaused) {
                // Check if connected
                if (ConnectionManager.getInstance().isConnected()) {
                    statusText.setText("Status: RESUMING...");
                    pauseResumeButton.setText("PAUSE");
                    isPaused = false;
                    msgSender.resume(gcodeLines);
                } else {
                    Toast.makeText(this, "Please reconnect device first", Toast.LENGTH_SHORT).show();
                    // Could launch DeviceScanActivity here or expect user to do it
                }
            } else {
                msgSender.pause();
            }
        });

        stopButton.setOnClickListener(v -> msgSender.emergencyStop());
        
        // Auto-start or wait for user? Let's wait for user or start immediately?
        // Usually user wants to verify first. Let's start immediately for now as "Start Job" implies action.
        startJob();
    }
    
    private void loadGCode(String path) {
        gcodeLines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(new File(path)))) {
            String line;
            while ((line = br.readLine()) != null) {
                gcodeLines.add(line);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to load G-code", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void startJob() {
        if (!ConnectionManager.getInstance().isConnected()) {
            Toast.makeText(this, "Not Connected! Please connect CNC first.", Toast.LENGTH_LONG).show();
            return;
        }
        statusText.setText("Status: RUNNING");
        msgSender.startJob(gcodeLines);
    }
}
