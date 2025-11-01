package com.example.prm.ui.auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.prm.R;
import com.example.prm.databinding.ActivityLoginBinding;
import com.example.prm.models.ApiResponse;
import com.example.prm.models.LoginRequest;
import com.example.prm.models.LoginResponse;
import com.example.prm.network.ApiClient;
import com.example.prm.ui.home.HomeActivity;
import com.example.prm.ui.booking.VehicleSelectionActivity;
import com.example.prm.ui.technician.TechnicianMainActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Tối ưu: inflate và set content view nhanh nhất có thể
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Setup UI trên main thread
        setupViews();
        setupClickListeners();
    }

    private void setupViews() {
        // Password visibility toggle
        binding.ivPasswordToggle.setOnClickListener(v -> togglePasswordVisibility());
    }

    private void setupClickListeners() {
        binding.btnLogin.setOnClickListener(v -> performLogin());
        binding.tvForgotPassword.setOnClickListener(v -> showForgotPasswordDialog());
        binding.tvRegister.setOnClickListener(v -> navigateToRegister());
    }

    private void togglePasswordVisibility() {
        if (isPasswordVisible) {
            binding.etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            binding.ivPasswordToggle.setImageResource(R.drawable.ic_eye_off);
            isPasswordVisible = false;
        } else {
            binding.etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            binding.ivPasswordToggle.setImageResource(R.drawable.ic_eye_on);
            isPasswordVisible = true;
        }
        // Move cursor to end
        binding.etPassword.setSelection(binding.etPassword.getText().length());
    }

    private void performLogin() {
        String email = binding.etPhone.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (validateInput(email, password)) {
            showLoadingState(true);

            java.util.Map<String, String> payload = new java.util.HashMap<>();
            payload.put("email", email);
            payload.put("password", password);

            ApiClient.getApiService().login(payload)
                    .enqueue(new Callback<ApiResponse<LoginResponse>>() {
                        @Override
                        public void onResponse(Call<ApiResponse<LoginResponse>> call,
                                Response<ApiResponse<LoginResponse>> response) {
                            showLoadingState(false);

                            if (response.isSuccessful() && response.body() != null) {
                                ApiResponse<LoginResponse> apiResponse = response.body();

                                if (apiResponse.isSuccess()) {
                                    LoginResponse loginResponse = apiResponse.getData();
                                    // Lưu data đồng bộ trước khi navigate
                                    if (saveUserData(loginResponse)) {
                                        navigateBasedOnRole(loginResponse);
                                    } else {
                                        showError("Lỗi lưu thông tin. Vui lòng thử lại.");
                                    }
                                } else {
                                    showError(apiResponse.getMessage());
                                }
                            } else {
                                showError("Đăng nhập thất bại. Vui lòng thử lại.");
                            }
                        }

                        @Override
                        public void onFailure(Call<ApiResponse<LoginResponse>> call, Throwable t) {
                            showLoadingState(false);
                            showError("Lỗi kết nối. Vui lòng kiểm tra internet và thử lại.");
                        }
                    });
        }
    }

    private boolean validateInput(String email, String password) {
        if (email.isEmpty()) {
            binding.etPhone.setError("Vui lòng nhập email");
            binding.etPhone.requestFocus();
            return false;
        }

        // Kiểm tra định dạng email hợp lệ
        String emailPattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        if (!email.matches(emailPattern)) {
            binding.etPhone.setError("Vui lòng nhập email hợp lệ");
            binding.etPhone.requestFocus();
            return false;
        }

        if (password.isEmpty()) {
            binding.etPassword.setError("Vui lòng nhập mật khẩu");
            binding.etPassword.requestFocus();
            return false;
        }

        return true;
    }

    private void showLoadingState(boolean isLoading) {
        binding.btnLogin.setEnabled(!isLoading);
        binding.btnLogin.setText(isLoading ? "Đang đăng nhập..." : "Đăng nhập");
    }

    private boolean saveUserData(LoginResponse loginResponse) {
        try {
            // Save to "app_prefs" (for MainActivity, HomeActivity, etc.)
            SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            
            editor.putString("token", loginResponse.getToken())
                    .putString("refresh_token", loginResponse.getRefreshToken())
                    .putString("user_name", loginResponse.getUser().getFullName())
                    .putString("user_email", loginResponse.getUser().getEmail())
                    .putInt("user_id", loginResponse.getUser().getId())
                    .putString("user_role", loginResponse.getUser().getRole())
                    .putBoolean("is_logged_in", true);

            // Lưu customerId nếu có (cho CUSTOMER role)
            if (loginResponse.getUser().getCustomerId() != null) {
                editor.putInt("customer_id", loginResponse.getUser().getCustomerId());
            }
            
            // Lưu technicianId nếu có (cho TECHNICIAN role)
            if (loginResponse.getUser().getTechnicianId() != null) {
                editor.putInt("technician_id", loginResponse.getUser().getTechnicianId());
            }

            editor.commit();

            // ALSO save to "AppPrefs" (for Admin fragments)
            SharedPreferences adminPrefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
            SharedPreferences.Editor adminEditor = adminPrefs.edit();
            adminEditor.putString("token", loginResponse.getToken());
            adminEditor.putString("full_name", loginResponse.getUser().getFullName());
            adminEditor.putString("email", loginResponse.getUser().getEmail());
            adminEditor.putInt("user_id", loginResponse.getUser().getId());
            adminEditor.putString("role", loginResponse.getUser().getRole());
            
            return adminEditor.commit();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void navigateBasedOnRole(LoginResponse loginResponse) {
        Toast.makeText(this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();

        String role = loginResponse.getUser().getRole();
        android.util.Log.d("LoginActivity", "User Role: " + role);
        android.util.Log.d("LoginActivity", "Role comparison - ADMIN: " + "ADMIN".equalsIgnoreCase(role));
        Intent intent;
        
        if ("ADMIN".equalsIgnoreCase(role)) {
            android.util.Log.d("LoginActivity", "NAVIGATING TO AdminMainActivity");
            intent = new Intent(this, com.example.prm.ui.admin.AdminMainActivity.class);
        } else if ("TECHNICIAN".equalsIgnoreCase(role)) {
            android.util.Log.d("LoginActivity", "NAVIGATING TO TechnicianMainActivity");
            intent = new Intent(this, TechnicianMainActivity.class);
        } else {
            android.util.Log.d("LoginActivity", "NAVIGATING TO HomeActivity (default)");
            intent = new Intent(this, HomeActivity.class);
        }
        
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        android.util.Log.d("LoginActivity", "Starting activity: " + intent.getComponent().getClassName());
        startActivity(intent);
    }

    private void navigateToRegister() {
        Intent intent = new Intent(this, RegisterActivity.class);
        startActivity(intent);
    }

    private void showForgotPasswordDialog() {
        Toast.makeText(this, "Chức năng đang phát triển", Toast.LENGTH_SHORT).show();
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
