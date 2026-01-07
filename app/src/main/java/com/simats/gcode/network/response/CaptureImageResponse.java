package com.simats.gcode.network.response;

import com.google.gson.annotations.SerializedName;

public class CaptureImageResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("image_path")
    private String imagePath;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public String getImagePath() {
        return imagePath;
    }
}
