package com.simats.gcode.connection;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

public class GCodeTransferManager {
    private static final String TAG = "GCodeTransferManager";

    public interface TransferListener {
        void onProgressUpdate(int currentLine, int totalLines, String currentGCode);
        void onTransferComplete();
        void onTransferPaused();
        void onTransferResumed();
        void onTransferError(String error);
        void onEmergencyStop();
    }

    private OutputStream outputStream;
    private InputStream inputStream;
    private List<String> gcodeLines;
    private TransferListener listener;

    private int currentLineIndex = 0;
    private boolean isPaused = false;
    private boolean isStopped = false;
    private boolean waitingForOk = false;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Thread transferThread;

    public GCodeTransferManager(OutputStream outputStream, InputStream inputStream, List<String> gcodeLines, TransferListener listener) {
        this.outputStream = outputStream;
        this.inputStream = inputStream;
        this.gcodeLines = gcodeLines;
        this.listener = listener;
    }

    public void startTransfer() {
        if (transferThread != null && transferThread.isAlive()) return;

        isStopped = false;
        isPaused = false;
        currentLineIndex = 0;

        transferThread = new Thread(this::runTransfer);
        transferThread.start();
    }

    public void pauseTransfer() {
        isPaused = true;
        if (listener != null) mainHandler.post(() -> listener.onTransferPaused());
    }

    public void resumeTransfer() {
        isPaused = false;
        if (listener != null) mainHandler.post(() -> listener.onTransferResumed());
    }

    public void stopTransfer() {
        isStopped = true;
        if (listener != null) mainHandler.post(() -> listener.onEmergencyStop());
    }

    private void runTransfer() {
        try {
            while (currentLineIndex < gcodeLines.size() && !isStopped) {
                if (isPaused) {
                    Thread.sleep(100);
                    continue;
                }

                String line = gcodeLines.get(currentLineIndex).trim();
                if (line.isEmpty() || line.startsWith(";")) {
                    currentLineIndex++;
                    continue;
                }

                // STEP 9: Line-by-line G-code sending
                sendLine(line + "\n");
                waitingForOk = true;

                // STEP 9: Wait for CNC response (ok, error)
                waitForResponse();

                currentLineIndex++;
                if (listener != null) {
                    final int current = currentLineIndex;
                    final int total = gcodeLines.size();
                    final String code = line;
                    mainHandler.post(() -> listener.onProgressUpdate(current, total, code));
                }
            }

            if (!isStopped && listener != null) {
                mainHandler.post(() -> listener.onTransferComplete());
            }

        } catch (Exception e) {
            Log.e(TAG, "Transfer Error", e);
            if (listener != null) {
                mainHandler.post(() -> listener.onTransferError(e.getMessage()));
            }
        }
    }

    private void sendLine(String line) throws IOException {
        outputStream.write(line.getBytes());
        outputStream.flush();
    }

    private void waitForResponse() throws IOException {
        StringBuilder responseBuffer = new StringBuilder();
        byte[] buffer = new byte[1024];

        while (waitingForOk && !isStopped) {
            if (inputStream.available() > 0) {
                int bytesRead = inputStream.read(buffer);
                String part = new String(buffer, 0, bytesRead);
                responseBuffer.append(part);

                if (responseBuffer.toString().contains("ok")) {
                    waitingForOk = false;
                } else if (responseBuffer.toString().toLowerCase().contains("error")) {
                    throw new IOException("CNC reported error: " + responseBuffer.toString());
                }
            }
            try { Thread.sleep(10); } catch (InterruptedException ignored) {}
        }
    }
}
