package com.simats.gcode.connection;

import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbManager;

import com.hoho.android.usbserial.driver.UsbSerialDriver;
import com.hoho.android.usbserial.driver.UsbSerialPort;
import com.hoho.android.usbserial.driver.UsbSerialProber;

import java.io.IOException;
import java.util.List;

public class USBConnectionImpl implements CNCConnection {
    private Context context;
    private UsbDevice device;
    private UsbSerialPort port;
    private UsbDeviceConnection connection;
    
    // Buffer for reading response
    private byte[] readBuffer = new byte[4096];
    private int bufferHead = 0;

    public USBConnectionImpl(Context context, UsbDevice device) {
        this.context = context;
        this.device = device;
    }

    @Override
    public void connect() throws Exception {
        UsbManager manager = (UsbManager) context.getSystemService(Context.USB_SERVICE);
        
        // Find driver
        UsbSerialDriver driver = UsbSerialProber.getDefaultProber().probeDevice(device);
        if (driver == null) {
            throw new Exception("No driver for device");
        }
        
        // Open connection
        connection = manager.openDevice(device);
        if (connection == null) {
            throw new Exception("Connection failed: You need to grant permission");
        }

        // Open port (usually first one)
        port = driver.getPorts().get(0);
        try {
            port.open(connection);
            port.setParameters(115200, 8, UsbSerialPort.STOPBITS_1, UsbSerialPort.PARITY_NONE);
        } catch (IOException e) {
            throw new Exception("Error opening port: " + e.getMessage());
        }
    }

    @Override
    public void disconnect() {
        try {
            if (port != null) port.close();
        } catch (IOException e) {
            // ignore
        }
        port = null;
        connection = null;
    }

    @Override
    public void sendLine(String line) throws Exception {
        if (port == null) throw new IOException("Not connected");
        byte[] data = (line + "\n").getBytes();
        port.write(data, 1000); // 1 sec write timeout
    }

    @Override
    public String readResponse() throws Exception {
        if (port == null) throw new IOException("Not connected");
        
        byte[] buffer = new byte[1024];
        // Timed read (blocking-ish)
        int len = port.read(buffer, 2000); // 2 sec read timeout for response
        if (len > 0) {
            return new String(buffer, 0, len);
        }
        return "";
    }

    @Override
    public boolean isConnected() {
        return port != null && port.isOpen();
    }

    @Override
    public String getConnectionName() {
         return "USB (" + (device != null ? device.getProductName() : "?") + ")";
    }

    @Override
    public java.io.InputStream getInputStream() {
        return new java.io.InputStream() {
            @Override
            public int read() throws IOException {
                byte[] buffer = new byte[1];
                if (port.read(buffer, 0) > 0) return buffer[0];
                return -1;
            }
            @Override
            public int read(byte[] b, int off, int len) throws IOException {
                if (port == null) throw new IOException("Port Closed");
                return port.read(b, 2000); // 2 sec timeout
            }
        };
    }

    @Override
    public java.io.OutputStream getOutputStream() {
        return new java.io.OutputStream() {
            @Override
            public void write(int b) throws IOException {
                if (port == null) throw new IOException("Port Closed");
                port.write(new byte[]{(byte) b}, 1000);
            }
            @Override
            public void write(byte[] b) throws IOException {
                if (port == null) throw new IOException("Port Closed");
                port.write(b, 1000);
            }
        };
    }
}
