package com.example.prm;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.prm.ui.auth.LoginActivity;
import com.example.prm.ui.home.HomeActivity;
import com.example.prm.ui.technician.TechnicianMainActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Check if user is already logged in
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        String token = prefs.getString("token", null);
        String role = prefs.getString("user_role", null);
        boolean isLoggedIn = prefs.getBoolean("is_logged_in", false);
        
        Intent intent;
        if (isLoggedIn && token != null && !token.isEmpty() && role != null) {
            // User đã login - navigate to appropriate screen based on role
            android.util.Log.d("MainActivity", "Auto-login with role: " + role);
            if ("ADMIN".equalsIgnoreCase(role)) {
                intent = new Intent(this, com.example.prm.ui.admin.AdminMainActivity.class);
            } else if ("TECHNICIAN".equalsIgnoreCase(role)) {
                intent = new Intent(this, TechnicianMainActivity.class);
            } else {
                // CUSTOMER or other roles
                intent = new Intent(this, HomeActivity.class);
            }
        } else {
            // Chưa login - chuyển đến màn hình đăng nhập
            android.util.Log.d("MainActivity", "No session - going to LoginActivity");
            intent = new Intent(this, LoginActivity.class);
        }
        
        startActivity(intent);
        finish();
    }
}
