package com.example.prm;

import android.app.Application;

import com.example.prm.network.ApiClient;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class PrmApplication extends Application {
    
    private static final Executor bgExecutor = Executors.newSingleThreadExecutor();
    
    @Override
    public void onCreate() {
        super.onCreate();
        
        // Warm-up ApiClient trên background thread để tránh blocking main thread
        // khi LoginActivity khởi tạo lần đầu
        bgExecutor.execute(() -> {
            try {
                // Khởi tạo Retrofit client sớm để SSL/TLS init không block main thread
                ApiClient.getClient();
            } catch (Exception e) {
                // Ignore errors, sẽ retry khi thực sự cần
            }
        });
    }
}
