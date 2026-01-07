package com.simats.gcode.network.response;

import com.google.gson.annotations.SerializedName;

import java.util.List;
import com.simats.gcode.auth.User;

public class TransferHistoryResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("history")
    private List<TransferEntry> history;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public List<TransferEntry> getHistory() {
        return history;
    }

    public static class TransferEntry {
        @SerializedName("history_id")
        private int historyId;

        @SerializedName("user_id")
        private int userId;

        @SerializedName("file_name")
        private String fileName;

        @SerializedName("timestamp")
        private String timestamp;

        public int getHistoryId() {
            return historyId;
        }

        public int getUserId() {
            return userId;
        }

        public String getFileName() {
            return fileName;
        }

        public String getTimestamp() {
            return timestamp;
        }
    }
}
