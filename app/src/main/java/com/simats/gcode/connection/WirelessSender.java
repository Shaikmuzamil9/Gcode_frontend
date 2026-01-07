package com.simats.gcode.connection;

import java.io.OutputStream;
import java.net.Socket;

public class WirelessSender {

    private Socket socket;
    private OutputStream outputStream;

    /**
     * Connects to a CNC machine at the given IP address and port.
     *
     * @param ipAddress The IP address of the CNC machine.
     * @param port The port number to connect to.
     * @return True if the connection is successful, false otherwise.
     */
    public boolean connect(String ipAddress, int port) {
        try {
            socket = new Socket(ipAddress, port);
            outputStream = socket.getOutputStream();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Sends a G-code string to the connected CNC machine.
     *
     * @param gcode The G-code to send.
     */
    public void sendGCode(String gcode) {
        if (outputStream != null) {
            try {
                outputStream.write(gcode.getBytes());
                outputStream.flush();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Disconnects from the CNC machine.
     */
    public void disconnect() {
        try {
            if (outputStream != null) {
                outputStream.close();
            }
            if (socket != null) {
                socket.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
