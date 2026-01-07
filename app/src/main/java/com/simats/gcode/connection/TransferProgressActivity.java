package com.simats.gcode.connection;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.simats.gcode.R;
import com.simats.gcode.gcode.GCodeRepository;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class TransferProgressActivity extends AppCompatActivity implements GCodeTransferManager.TransferListener {

    private ProgressBar progressBar;
    private TextView percentageText;
    private TextView fileSizeText;
    private TextView timeLeftText;
    private TextView speedText;
    private TextView statusText;
    private TextView connectedDeviceText;

    private GCodeTransferManager transferManager;
    private long startTime;
    private int totalBytes = 0;
    private int bytesSent = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transfer_progress);

        Toolbar toolbar = findViewById(R.id.toolbar_transfer);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> confirmStopTransfer());

        progressBar = findViewById(R.id.progressBarCircle);
        percentageText = findViewById(R.id.textViewProgressPercentage);
        fileSizeText = findViewById(R.id.textViewFileSize);
        timeLeftText = findViewById(R.id.textViewTimeLeft);
        speedText = findViewById(R.id.textViewSpeed);
        statusText = findViewById(R.id.textViewStatus);
        connectedDeviceText = findViewById(R.id.textViewConnectedDevice);

        ConnectionManager cm = ConnectionManager.getInstance();
        if (!cm.isConnected()) {
            Toast.makeText(this, "Not connected!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        connectedDeviceText.setText("Sending to " + cm.getConnection().getConnectionName());

        String gcode = GCodeRepository.getInstance().getGCode();
        if (gcode == null || gcode.isEmpty()) {
            Toast.makeText(this, "No G-Code data!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        totalBytes = gcode.length();
        fileSizeText.setText(String.format("%.1f KB", totalBytes / 1024.0));

        startTransfer(cm.getConnection(), Arrays.asList(gcode.split("\n")));
    }

    private void startTransfer(CNCConnection connection, List<String> lines) {
        try {
            transferManager = new GCodeTransferManager(
                    connection.getOutputStream(),
                    connection.getInputStream(),
                    lines,
                    this
            );
            startTime = System.currentTimeMillis();
            transferManager.startTransfer();
            statusText.setText("Sending...");
        } catch (IOException e) {
            Toast.makeText(this, "Stream Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void confirmStopTransfer() {
        new AlertDialog.Builder(this)
                .setTitle("Stop Transfer?")
                .setMessage("This will stop the CNC machine. Are you sure?")
                .setPositiveButton("Yes, Stop", (dialog, which) -> {
                    if (transferManager != null) transferManager.stopTransfer();
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    public void onBackPressed() {
        confirmStopTransfer();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (transferManager != null) transferManager.stopTransfer();
    }

    // --- Listener Methods ---

    @Override
    public void onProgressUpdate(int currentLine, int totalLines, String currentGCode) {
        if (totalLines == 0) return;
        
        // Approx bytes calculation since we don't track exact bytes per line in manager
        // This is an estimation for UI stats
        bytesSent += currentGCode.length() + 1; // +1 for newline
        
        int progress = (int) ((currentLine / (float) totalLines) * 100);
        
        long elapsed = System.currentTimeMillis() - startTime;
        if (elapsed == 0) elapsed = 1;
        
        // Speed in KB/s
        float speed = (bytesSent / 1024.0f) / (elapsed / 1000.0f);
        
        // Time left
        int remainingBytes = totalBytes - bytesSent;
        float speedBytesPerSec = (bytesSent) / (elapsed / 1000.0f);
        int secondsLeft = speedBytesPerSec > 0 ? (int) (remainingBytes / speedBytesPerSec) : 0;

        runOnUiThread(() -> {
            progressBar.setProgress(progress);
            percentageText.setText(progress + "%");
            speedText.setText(String.format("%.1f KB/s", speed));
            timeLeftText.setText(secondsLeft > 60 ? (secondsLeft/60)+"m "+(secondsLeft%60)+"s" : secondsLeft + " sec");
            statusText.setText("Sending...");
        });
    }

    @Override
    public void onTransferComplete() {
        runOnUiThread(() -> {
            progressBar.setProgress(100);
            percentageText.setText("100%");
            statusText.setText("Completed");
            statusText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            timeLeftText.setText("0 sec");
            
            new AlertDialog.Builder(this)
                .setTitle("Transfer Complete")
                .setMessage("G-Code sent successfully.")
                .setPositiveButton("Done", (d, w) -> finish())
                .show();
        });
    }

    @Override
    public void onTransferPaused() {
        runOnUiThread(() -> statusText.setText("Paused"));
    }

    @Override
    public void onTransferResumed() {
        runOnUiThread(() -> statusText.setText("Sending..."));
    }

    @Override
    public void onTransferError(String error) {
        runOnUiThread(() -> {
            statusText.setText("Error");
            statusText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            Toast.makeText(this, "Error: " + error, Toast.LENGTH_LONG).show();
        });
    }

    @Override
    public void onEmergencyStop() {
        runOnUiThread(() -> {
            statusText.setText("Stopped");
            statusText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        });
    }
}
