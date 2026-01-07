package com.simats.gcode.network;

import  com.simats.gcode.network.request.SignupRequest;
import com.simats.gcode.network.response.CaptureImageResponse;
import com.simats.gcode.network.response.ForgotPasswordResponse;
import com.simats.gcode.network.response.GenericResponse;
import com.simats.gcode.network.response.GetImagesResponse;
import com.simats.gcode.network.response.GetLogsResponse;
import com.simats.gcode.network.response.GetPermissionsResponse;
import com.simats.gcode.network.response.ListDevicesResponse;
import com.simats.gcode.network.response.LoginResponse;
import com.simats.gcode.network.response.RegisterResponse;
import com.simats.gcode.network.response.ResetPasswordResponse;
import com.simats.gcode.network.response.StartTransferResponse;
import com.simats.gcode.network.response.TransferHistoryResponse;
import com.simats.gcode.network.response.UpdateProgressResponse;
import com.simats.gcode.network.response.UploadResponse;

import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;

public interface ApiService {

    // Activity Endpoints
    @Multipart
    @POST("activity/add_activity_log")
    Call<GenericResponse> addLog(
            @Part("user_id") RequestBody userId,
            @Part("activity") RequestBody activity,
            @Part("details") RequestBody details
    );

    @GET("activity/get_activity_logs")
    Call<GetLogsResponse> getLogs();

    // Auth Endpoints
    @Headers({
            "Content-Type: application/json",
            "Accept: application/json"
    })
    @POST("auth/login")
    Call<LoginResponse> loginUser(@Body Map<String, String> body);

    @Headers({
            "Content-Type: application/json",
            "Accept: application/json"
    })
    @POST("auth/register")
    Call<RegisterResponse> registerUser(@Body SignupRequest body);

    @Headers({
            "Content-Type: application/json",
            "Accept: application/json"
    })
    @POST("auth/forgot-password")
    Call<ForgotPasswordResponse> forgotPassword(@Body Map<String, String> body);

    @Headers({
            "Content-Type: application/json",
            "Accept: application/json"
    })
    @POST("auth/reset-password")
    Call<ResetPasswordResponse> resetPassword(@Body Map<String, String> body);

    @Headers({
            "Content-Type: application/json",
            "Accept: application/json"
    })
    @POST("auth/verify-otp")
    Call<GenericResponse> verifyOtp(@Body Map<String, String> body);

    // Data Transfer Endpoints
    @Multipart
    @POST("data_transfer/start_transfer")
    Call<StartTransferResponse> startTransfer(
            @Part("user_id") RequestBody userId,
            @Part("device_id") RequestBody deviceId,
            @Part("gcode_path") RequestBody gcodePath
    );

    @GET("data_transfer/transfer_history")
    Call<TransferHistoryResponse> getTransferHistory();

    @Multipart
    @POST("data_transfer/update_transfer_progress")
    Call<UpdateProgressResponse> updateProgress(
            @Part("transfer_id") RequestBody transferId,
            @Part("progress") RequestBody progress
    );

    // Device Endpoints
    @Multipart
    @POST("devices/delete_device")
    Call<GenericResponse> deleteDevice(
            @Part("device_id") RequestBody deviceId
    );

    @GET("devices/list_devices")
    Call<ListDevicesResponse> listDevices();

    @Multipart
    @POST("devices/register_device")
    Call<GenericResponse> registerDevice(
            @Part("user_id") RequestBody userId,
            @Part("device_name") RequestBody deviceName,
            @Part("device_id") RequestBody deviceId
    );

    // Gcode Endpoints
    @Multipart
    @POST("gcode/convert_image_to_gcode")
    Call<UploadResponse> convertImageToGcode(
            @Part("user_id") RequestBody userId,
            @Part MultipartBody.Part image,
            @Part("feed_rate") RequestBody feedRate,
            @Part("spindle_speed") RequestBody spindleSpeed,
            @Part("cut_depth") RequestBody cutDepth,
            @Part("threshold") RequestBody threshold,
            @Part("path_type") RequestBody pathType
    );

    @GET("gcode/get_gcode/{filename}")
    Call<ResponseBody> downloadGCode(@Path("filename") String filename);

    @GET("gcode/list_gcodes")
    Call<ResponseBody> listGcodes();

    @Multipart
    @POST("gcode/process_gcode")
    Call<GenericResponse> processGcode(
            @Part("user_id") RequestBody userId,
            @Part("gcode_path") RequestBody gcodePath,
            @Part("device_id") RequestBody deviceId
    );

    @Multipart
    @POST("gcode/save_gcode")
    Call<GenericResponse> saveGcode(
            @Part("user_id") RequestBody userId,
            @Part("gcode_content") RequestBody gcodeContent,
            @Part("filename") RequestBody filename
    );

    // Image Endpoints
    @Multipart
    @POST("images/capture_image")
    Call<CaptureImageResponse> captureImage(
            @Part("user_id") RequestBody userId,
            @Part("device_id") RequestBody deviceId
    );

    @GET("images/get_images")
    Call<GetImagesResponse> getImages();

    @Multipart
    @POST("images/upload_image")
    Call<UploadResponse> uploadImage(
            @Part("user_id") RequestBody userId,
            @Part MultipartBody.Part image
    );

    // Permission Endpoints
    @GET("permissions/get_permissions")
    Call<GetPermissionsResponse> getPermissions();

    @POST("permissions/update_permissions")
    Call<GenericResponse> updatePermissions(@Body Map<String, Object> body);

    // Settings Endpoints
    @GET("settings/get_settings")
    Call<ResponseBody> getSettings();

    @POST("settings/update_settings")
    Call<GenericResponse> updateSettings(@Body Map<String, Object> body);

    // User Endpoints
    @POST("users/get_profile")
    Call<ResponseBody> getProfile(@Body Map<String, String> body);

    @POST("users/update_profile")
    Call<GenericResponse> updateProfile(@Body Map<String, Object> body);

    @POST("users/change_password")
    Call<GenericResponse> changePassword(@Body Map<String, String> body);
}
