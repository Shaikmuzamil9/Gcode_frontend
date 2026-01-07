package com.simats.gcode.network.response;

import com.google.gson.annotations.SerializedName;

import java.util.List;
import com.simats.gcode.auth.User;

public class GetImagesResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("images")
    private List<Image> images;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public List<Image> getImages() {
        return images;
    }

    public static class Image {
        @SerializedName("image_id")
        private int imageId;

        @SerializedName("user_id")
        private int userId;

        @SerializedName("image_path")
        private String imagePath;

        @SerializedName("upload_timestamp")
        private String uploadTimestamp;

        public int getImageId() {
            return imageId;
        }

        public int getUserId() {
            return userId;
        }

        public String getImagePath() {
            return imagePath;
        }

        public String getUploadTimestamp() {
            return uploadTimestamp;
        }
    }
}
