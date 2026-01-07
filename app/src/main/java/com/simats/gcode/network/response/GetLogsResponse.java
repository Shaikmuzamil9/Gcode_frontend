package com.simats.gcode.network.response;

import com.google.gson.annotations.SerializedName;

import java.util.List;
import com.simats.gcode.auth.User;

public class GetLogsResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("logs")
    private List<LogEntry> logs;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public List<LogEntry> getLogs() {
        return logs;
    }

    public static class LogEntry {
        @SerializedName("log_id")
        private int logId;

        @SerializedName("user_id")
        private int userId;

        @SerializedName("activity_type")
        private String activityType;

        @SerializedName("timestamp")
        private String timestamp;

        public int getLogId() {
            return logId;
        }

        public int getUserId() {
            return userId;
        }

        public String getActivityType() {
            return activityType;
        }

        public String getTimestamp() {
            return timestamp;
        }
    }
}
