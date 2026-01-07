package com.simats.gcode.network.response;

import com.google.gson.annotations.SerializedName;

public class StartTransferResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("transfer_id")
    private int transferId;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public int getTransferId() {
        return transferId;
    }
}
