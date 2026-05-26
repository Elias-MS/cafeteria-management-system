package com.cafeteria.mobile.api;

import android.content.Context;
import android.content.SharedPreferences;

import okhttp3.logging.HttpLoggingInterceptor;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String PREFS_NAME = "ServerConfig";
    private static final String KEY_IP   = "server_ip";
    private static final String KEY_PORT = "server_port";
    private static final String KEY_PATH = "server_path";

    // Default: your computer's Ethernet IP
    public static final String DEFAULT_IP   = "10.189.34.38";
    public static final String DEFAULT_PORT = "7021";
    public static final String DEFAULT_PATH = "Cafeterial_System_Mobile1";

    // Public field kept in sync so existing callers (MenuAdapter, ProfileFragment, etc.) still work
    public static String BASE_URL = "http://" + DEFAULT_IP + ":" + DEFAULT_PORT + "/" + DEFAULT_PATH + "/";

    private static Retrofit retrofit = null;
    private static String currentBaseUrl = null;

    /** Call this once in LoginActivity.onCreate() so prefs are loaded before any call. */
    public static void initialize(Context context) {
        String ip   = getSavedIp(context);
        String port = getSavedPort(context);
        String path = getSavedPath(context);
        buildRetrofit(ip, port, path);
    }

    public static ApiService getApiService() {
        if (retrofit == null) {
            buildRetrofit(DEFAULT_IP, DEFAULT_PORT, DEFAULT_PATH);
        }
        return retrofit.create(ApiService.class);
    }

    /** Called when user saves a new IP in the settings dialog. */
    public static void updateServerAddress(Context context, String ip, String port) {
        SharedPreferences.Editor ed = context
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit();
        ed.putString(KEY_IP, ip.trim());
        ed.putString(KEY_PORT, port.trim());
        ed.apply();
        retrofit = null; // force rebuild on next call
        buildRetrofit(ip.trim(), port.trim(), getSavedPath(context));
    }

    public static String getSavedIp(Context ctx) {
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_IP, DEFAULT_IP);
    }

    public static String getSavedPort(Context ctx) {
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_PORT, DEFAULT_PORT);
    }

    public static String getSavedPath(Context ctx) {
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_PATH, DEFAULT_PATH);
    }

    public static String getCurrentBaseUrl() {
        return currentBaseUrl != null ? currentBaseUrl :
                "http://" + DEFAULT_IP + ":" + DEFAULT_PORT + "/" + DEFAULT_PATH + "/";
    }

    private static void buildRetrofit(String ip, String port, String path) {
        currentBaseUrl = "http://" + ip + ":" + port + "/" + path + "/";
        BASE_URL = currentBaseUrl; // keep public field in sync for all callers

        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .build();

        retrofit = new Retrofit.Builder()
                .baseUrl(currentBaseUrl)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }
}
