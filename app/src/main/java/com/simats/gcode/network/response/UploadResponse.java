package com.simats.gcode.network.response;

import com.google.gson.annotations.SerializedName;

public class UploadResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("gcode_path")
    private String gcodePath;

    @SerializedName("gcode_id")
    private Integer gcodeId;

    @SerializedName("line_count")
    private Integer lineCount;

    @SerializedName("file_size_kb")
    private Double fileSizeKb;

    @SerializedName("duration_mins")
    private Double durationMins;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public String getGcodePath() {
        return gcodePath;
    }

    public Integer getGcodeId() {
        return gcodeId;
    }

    public Integer getLineCount() {
        return lineCount;
    }

    public Double getFileSizeKb() {
        return fileSizeKb;
    }

    public Double getDurationMins() {
        return durationMins;
    }
}
