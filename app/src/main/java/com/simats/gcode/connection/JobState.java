package com.simats.gcode.connection;

public class JobState {
    public int currentLineIndex = 0;
    public boolean isJobRunning = false;
    public long startTime = 0;
    public int totalLines = 0;
    
    public void reset() {
        currentLineIndex = 0;
        isJobRunning = false;
        startTime = 0;
        totalLines = 0;
    }
}
