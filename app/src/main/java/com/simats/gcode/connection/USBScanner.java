package com.simats.gcode.connection;

import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;

import com.hoho.android.usbserial.driver.UsbSerialDriver;
import com.hoho.android.usbserial.driver.UsbSerialProber;

import java.util.ArrayList;
import java.util.List;

public class USBScanner {
    
    private Context context;

    public USBScanner(Context context) {
        this.context = context;
    }

    public List<UsbDevice> scan() {
        UsbManager manager = (UsbManager) context.getSystemService(Context.USB_SERVICE);
        List<UsbDevice> validDevices = new ArrayList<>();
        
        // Use usb-serial-for-android's default prober to find supported serial chips
        // (FTDI, CP210x, CH34x, etc.)
        UsbSerialProber prober = UsbSerialProber.getDefaultProber();
        
        for (UsbDevice device : manager.getDeviceList().values()) {
            UsbSerialDriver driver = prober.probeDevice(device);
            if (driver != null) {
                // It is a supported serial device (likely CNC)
                validDevices.add(device);
            }
        }
        return validDevices;
    }
}
