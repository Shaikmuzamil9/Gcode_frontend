package com.simats.gcode.connection;

import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.util.Log;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class UsbSerialManager {
    private static final String TAG = "UsbSerialManager";

    private UsbManager usbManager;
    private UsbDevice device;
    private UsbDeviceConnection connection;
    private UsbInterface usbInterface;
    private UsbEndpoint outEndpoint;
    private UsbEndpoint inEndpoint;

    public UsbSerialManager(UsbManager usbManager, UsbDevice device) {
        this.usbManager = usbManager;
        this.device = device;
    }

    public void connect() throws IOException {
        // Find the right interface (CDC or Vendor Specific)
        for (int i = 0; i < device.getInterfaceCount(); i++) {
            UsbInterface iface = device.getInterface(i);
            UsbEndpoint out = null;
            UsbEndpoint in = null;

            for (int j = 0; j < iface.getEndpointCount(); j++) {
                UsbEndpoint ep = iface.getEndpoint(j);
                if (ep.getType() == UsbConstants.USB_ENDPOINT_XFER_BULK) {
                    if (ep.getDirection() == UsbConstants.USB_DIR_OUT) out = ep;
                    else in = ep;
                }
            }

            if (out != null && in != null) {
                this.usbInterface = iface;
                this.outEndpoint = out;
                this.inEndpoint = in;
                break;
            }
        }

        if (usbInterface == null) throw new IOException("No bulk endpoints found");

        connection = usbManager.openDevice(device);
        if (connection == null) throw new IOException("Failed to open USB device connection");
        
        if (!connection.claimInterface(usbInterface, true)) {
            throw new IOException("Failed to claim USB interface");
        }

        // Basic serial setup (Usually 115200 baud, 8N1)
        // This is simplified; real CDC-ACM might need setControlLineState
        connection.controlTransfer(0x21, 0x22, 0x01, 0, null, 0, 0); // DTR on
    }

    public OutputStream getOutputStream() {
        return new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                write(new byte[]{(byte) b});
            }

            @Override
            public void write(byte[] b) throws IOException {
                int result = connection.bulkTransfer(outEndpoint, b, b.length, 1000);
                if (result < 0) throw new IOException("USB Write failed");
            }
        };
    }

    public InputStream getInputStream() {
        return new InputStream() {
            @Override
            public int read() throws IOException {
                byte[] b = new byte[1];
                if (read(b) > 0) return b[0] & 0xFF;
                return -1;
            }

            @Override
            public int read(byte[] b) throws IOException {
                int result = connection.bulkTransfer(inEndpoint, b, b.length, 1000);
                if (result < 0) return 0; // Or throw IOException
                return result;
            }

            @Override
            public int available() throws IOException {
                // Bulk endpoints don't easily expose available bytes without reading
                return 1; // Heuristic to keep the manager loop running
            }
        };
    }

    public void close() {
        if (connection != null) {
            connection.releaseInterface(usbInterface);
            connection.close();
        }
    }
}
