package com.simats.gcode.connection;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

public class BluetoothConnectionImpl implements CNCConnection {
    private BluetoothDevice device;
    private BluetoothSocket socket;
    private InputStream inputStream;
    private OutputStream outputStream;
    // Standard SPP UUID
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    public BluetoothConnectionImpl(BluetoothDevice device) {
        this.device = device;
    }

    @Override
    public void connect() throws Exception {
        // 1. STOP DISCOVERY (Critical Step)
        android.bluetooth.BluetoothAdapter adapter = android.bluetooth.BluetoothAdapter.getDefaultAdapter();
        if (adapter != null && adapter.isDiscovering()) {
            adapter.cancelDiscovery();
        }

        // 2. CHECK BONDING
        if (device.getBondState() != BluetoothDevice.BOND_BONDED) {
            // Attempt to bond, but connection usually fails if not already bonded
            // The OS will likely prompt the user. We can't block here easily.
            // Proceeding to try connection, but logging warning.
        }

        try {
            // 3. CORRECT SOCKET CREATION
            socket = device.createRfcommSocketToServiceRecord(SPP_UUID);
            socket.connect();

            inputStream = socket.getInputStream();
            outputStream = socket.getOutputStream();

            // 4. WAKE UP GRBL (Step 5 & 6 - Don't read immediately)
            // Send empty line to wake up/clear buffer
            outputStream.write("\r\n".getBytes());
            outputStream.flush();
            
            // Wait for CNC to stabilize
            Thread.sleep(500);

            // Request status to confirm communication
            outputStream.write("?\n".getBytes());
            outputStream.flush();
            
            // Connection established successfully
            
        } catch (IOException e) {
            disconnect();
            // detailed error message
            throw new Exception("Bluetooth Connection Failed: " + e.getMessage() + ". Check if device is paired and ON.");
        }
    }

    @Override
    public void disconnect() {
        try {
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        socket = null;
    }

    @Override
    public void sendLine(String line) throws Exception {
        if (outputStream == null) throw new IOException("Not connected");
        outputStream.write((line + "\n").getBytes());
        outputStream.flush();
    }

    @Override
    public String readResponse() throws Exception {
        if (inputStream == null) throw new IOException("Not connected");
        
        byte[] buffer = new byte[1024];
        // Blocking read - in a real sender loop this is handled on a thread
        int bytes = inputStream.read(buffer);
        if (bytes == -1) throw new IOException("End of stream");
        
        return new String(buffer, 0, bytes);
    }

    @Override
    public boolean isConnected() {
        return socket != null && socket.isConnected();
    }

    @Override
    public String getConnectionName() {
        return device != null ? device.getName() : "Unknown Bluetooth";
    }

    @Override
    public InputStream getInputStream() throws IOException {
        return inputStream;
    }

    @Override
    public OutputStream getOutputStream() throws IOException {
        return outputStream;
    }
}
