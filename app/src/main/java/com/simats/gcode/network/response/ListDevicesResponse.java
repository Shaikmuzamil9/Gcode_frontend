package com.simats.gcode.network.response;

import com.google.gson.annotations.SerializedName;

import java.util.List;
import com.simats.gcode.auth.User;

public class ListDevicesResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("devices")
    private List<Device> devices;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public List<Device> getDevices() {
        return devices;
    }

    public static class Device {
        @SerializedName("device_id")
        private int deviceId;

        @SerializedName("user_id")
        private int userId;

        @SerializedName("device_name")
        private String deviceName;

        @SerializedName("device_type")
        private String deviceType;

        public int getDeviceId() {
            return deviceId;
        }

        public int getUserId() {
            return userId;
        }

        public String getDeviceName() {
            return deviceName;
        }

        public String getDeviceType() {
            return deviceType;
        }
    }
}
