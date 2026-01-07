package com.simats.gcode.connection;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class GCodeSender {
    
    public interface JobListener {
        void onProgress(int currentLine, int totalLines);
        void onJobCompleted();
        void onJobPaused();
        void onError(String message);
        void onDisconnected();
    }

    private ConnectionManager connectionManager;
    private JobListener listener;
    private AtomicBoolean isPaused = new AtomicBoolean(false);
    private AtomicBoolean isCancelled = new AtomicBoolean(false);
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    public GCodeSender(JobListener listener) {
        this.connectionManager = ConnectionManager.getInstance();
        this.listener = listener;
    }

    public void startJob(List<String> gcodeLines) {
        JobState state = connectionManager.getJobState();
        if (!state.isJobRunning) {
            state.reset();
            state.totalLines = gcodeLines.size();
            state.isJobRunning = true;
        }
        
        isPaused.set(false);
        isCancelled.set(false);

        new Thread(() -> {
            try {
                if (state.currentLineIndex > 0) {
                    // RESUME LOGIC
                    sendSafetyHeader();
                }

                for (int i = state.currentLineIndex; i < gcodeLines.size(); i++) {
                    if (isCancelled.get()) {
                        state.isJobRunning = false;
                        return;
                    }
                    
                    if (isPaused.get()) {
                        mainHandler.post(() -> listener.onJobPaused());
                        return; // Exit loop, state index is saved
                    }

                    if (!connectionManager.isConnected()) {
                        mainHandler.post(() -> listener.onDisconnected());
                        return;
                    }

                    String line = gcodeLines.get(i);
                    CNCConnection conn = connectionManager.getConnection();
                    
                    // Skip empty lines or comments
                    if (line.trim().isEmpty() || line.startsWith(";") || line.startsWith("(")) {
                         state.currentLineIndex = i + 1;
                         continue;
                    }

                    conn.sendLine(line);
                    
                    // Wait for 'ok'
                    String response = "";
                    long startTime = System.currentTimeMillis();
                    boolean okReceived = false;
                    
                    while (System.currentTimeMillis() - startTime < 10000) { // 10s timeout per line
                         String partial = conn.readResponse();
                         response += partial;
                         if (response.toLowerCase().contains("ok")) {
                             okReceived = true;
                             break;
                         }
                         if (response.toLowerCase().contains("error")) {
                             throw new Exception("CNC Error: " + response);
                         }
                         Thread.sleep(10);
                    }
                    
                    if (!okReceived) {
                        throw new Exception("Timeout waiting for 'ok'");
                    }

                    state.currentLineIndex = i + 1;
                    
                    // Update UI every 10 lines or s
                    if (i % 5 == 0) {
                        int finalI = i;
                        mainHandler.post(() -> listener.onProgress(finalI + 1, state.totalLines));
                    }
                }
                
                state.isJobRunning = false;
                state.currentLineIndex = 0; // Reset for next job
                mainHandler.post(() -> listener.onJobCompleted());

            } catch (Exception e) {
                Log.e("GCodeSender", "Job Failed", e);
                mainHandler.post(() -> listener.onError(e.getMessage()));
            }
        }).start();
    }
    
    private void sendSafetyHeader() throws Exception {
        CNCConnection conn = connectionManager.getConnection();
        conn.sendLine("?"); // Status
        Thread.sleep(100);
        conn.readResponse(); // Clear buffer
        
        conn.sendLine("~"); // Resume cycle start
        Thread.sleep(100);
        
        // Safe Z could be added here if we knew previous state, 
        // but typically just resuming stream is okay for simple GRBL.
    }

    public void pause() {
        isPaused.set(true);
    }
    
    public void resume(List<String> gcodeLines) {
        startJob(gcodeLines); // Will pick up from state.currentLineIndex
    }

    public void emergencyStop() {
        isCancelled.set(true);
        try {
            if (connectionManager.isConnected()) {
                connectionManager.getConnection().sendLine("\u0018"); // Ctrl+X
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
