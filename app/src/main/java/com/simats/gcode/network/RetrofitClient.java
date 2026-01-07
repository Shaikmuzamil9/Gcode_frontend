package com.simats.gcode.network;

import android.util.Log;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static volatile ApiService apiService;
    private static String BASE_URL = "http://192.168.1.23:5000/";



    public static synchronized void initialize(android.content.Context context) {
        if (apiService != null) {
            Log.d("RetrofitClient", "RetrofitClient already initialized with: " + BASE_URL);
            return;
        }

        // Load BASE_URL from strings.xml
        String urlFromResources = context.getString(com.simats.gcode.R.string.backend_url);
        if (urlFromResources != null && !urlFromResources.trim().isEmpty()) {
            BASE_URL = urlFromResources;
        }
        
        Log.d("RetrofitClient", "Final BASE_URL set to: [" + BASE_URL + "]");


        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);
        Log.d("RetrofitClient", "ApiService created successfully.");
    }

    public static ApiService getApiService() {
        if (apiService == null) {
            Log.e("RetrofitClient", "ApiService not initialized!");
        }
        return apiService;
    }

    public static String getBaseUrl() {
        return BASE_URL;
    }


}
