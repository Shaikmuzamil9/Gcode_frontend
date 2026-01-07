package com.simats.gcode.network.response;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class GetPermissionsResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("permissions")
    private List<String> permissions;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public List<String> getPermissions() {
        return permissions;
    }
}
