package com.simats.gcode.connection;

/**
 * Unified interface for any CNC connection (Bluetooth or USB).
 * The sender logic allows works against this interface, ignoring strict type.
 */
public interface CNCConnection {
    void connect() throws Exception;
    void disconnect();
    void sendLine(String line) throws Exception;
    String readResponse() throws Exception; // Blocking read for simplicity in threads, or use callback
    boolean isConnected();
    String getConnectionName(); // For UI display (e.g. "HC-05" or "USB Serial")
    
    // Low-level stream access for TransferManager
    java.io.InputStream getInputStream() throws java.io.IOException;
    java.io.OutputStream getOutputStream() throws java.io.IOException;
}
