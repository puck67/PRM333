package com.example.prm.ui.profile;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.prm.R;
import com.example.prm.ui.auth.LoginActivity;
import com.example.prm.ui.booking.BookingHistoryActivity;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ProfileModernActivity extends AppCompatActivity {

    // Views
    private ImageView imgAvatar;
    private TextView tvUserName, tvRole, tvEmail, tvPhone, tvBirthday, tvGender, tvAddress;
    private TextView tvChangePhoto;
    private MaterialButton btnEditProfile, btnBookingHistory, btnChangePassword;
    private View btnBack;
    
    // Info items for click listeners
    private View itemEmail, itemPhone, itemBirthday, itemGender, itemAddress;
    
    // Data
    private SharedPreferences prefs;
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_modern);

        initViews();
        loadUserData();
        setupClickListeners();
    }

    private void initViews() {
        // Header
        btnBack = findViewById(R.id.btnBack);
        imgAvatar = findViewById(R.id.imgAvatar);
        tvUserName = findViewById(R.id.tvUserName);
        tvRole = findViewById(R.id.tvRole);
        tvChangePhoto = findViewById(R.id.tvChangePhoto);
        
        // Info fields
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        tvBirthday = findViewById(R.id.tvBirthday);
        tvGender = findViewById(R.id.tvGender);
        tvAddress = findViewById(R.id.tvAddress);
        
        // Info items
        itemEmail = findViewById(R.id.itemEmail);
        itemPhone = findViewById(R.id.itemPhone);
        itemBirthday = findViewById(R.id.itemBirthday);
        itemGender = findViewById(R.id.itemGender);
        itemAddress = findViewById(R.id.itemAddress);
        
        // Buttons
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnBookingHistory = findViewById(R.id.btnBookingHistory);
        btnChangePassword = findViewById(R.id.btnChangePassword);
    }

    private void loadUserData() {
        prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        
        // Load từ SharedPreferences
        String userName = prefs.getString("user_name", "Người dùng");
        String userEmail = prefs.getString("user_email", "");
        int userId = prefs.getInt("user_id", 0);
        
        // Set data to views
        tvUserName.setText(userName);
        tvRole.setText("ID: " + userId + " • Khách hàng");
        tvEmail.setText(userEmail);
        
        // Mock data for demo (trong production sẽ load từ API)
        tvPhone.setText("0987654321");
        tvBirthday.setText("01/01/1990");
        tvGender.setText("Nam");
        tvAddress.setText("Hà Nội, Việt Nam");
    }

    private void setupClickListeners() {
        // Back button
        btnBack.setOnClickListener(v -> {
            onBackPressed();
        });
        
        // Change photo
        tvChangePhoto.setOnClickListener(v -> {
            showImagePickerOptions();
        });
        
        // Info items - mở bottom sheet để edit
        itemEmail.setOnClickListener(v -> showEditBottomSheet("Email", tvEmail.getText().toString()));
        itemPhone.setOnClickListener(v -> showEditBottomSheet("Số điện thoại", tvPhone.getText().toString()));
        itemBirthday.setOnClickListener(v -> showDatePicker());
        itemGender.setOnClickListener(v -> showGenderPicker());
        itemAddress.setOnClickListener(v -> showEditBottomSheet("Địa chỉ", tvAddress.getText().toString()));
        
        // Action buttons
        btnEditProfile.setOnClickListener(v -> {
            navigateToEditProfile();
        });
        
        btnBookingHistory.setOnClickListener(v -> {
            Intent intent = new Intent(this, BookingHistoryActivity.class);
            startActivity(intent);
        });
        
        btnChangePassword.setOnClickListener(v -> {
            navigateToChangePassword();
        });
    }

    private void showEditBottomSheet(String title, String currentValue) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_edit_field, null);
        
        TextView tvTitle = view.findViewById(R.id.tvTitle);
        TextInputLayout tilField = view.findViewById(R.id.tilField);
        TextInputEditText etField = view.findViewById(R.id.etField);
        MaterialButton btnCancel = view.findViewById(R.id.btnCancel);
        MaterialButton btnSave = view.findViewById(R.id.btnSave);
        
        tvTitle.setText("Chỉnh sửa " + title);
        tilField.setHint(title);
        etField.setText(currentValue);
        
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        
        btnSave.setOnClickListener(v -> {
            String newValue = etField.getText().toString().trim();
            if (newValue.isEmpty()) {
                tilField.setError(title + " không được để trống");
                return;
            }
            
            // Update UI
            updateFieldValue(title, newValue);
            
            // Save to backend (async)
            saveToBackend(title, newValue);
            
            dialog.dismiss();
            Toast.makeText(this, "Đã cập nhật " + title, Toast.LENGTH_SHORT).show();
        });
        
        dialog.setContentView(view);
        dialog.show();
    }

    private void updateFieldValue(String field, String value) {
        switch (field) {
            case "Email":
                tvEmail.setText(value);
                break;
            case "Số điện thoại":
                tvPhone.setText(value);
                break;
            case "Địa chỉ":
                tvAddress.setText(value);
                break;
        }
    }

    private void saveToBackend(String field, String value) {
        // TODO: Call API to update user profile
        // For now, just save to SharedPreferences
        if ("Email".equals(field)) {
            prefs.edit().putString("user_email", value).apply();
        }
    }

    private void showDatePicker() {
        // TODO: Show date picker dialog
        Toast.makeText(this, "Chọn ngày sinh", Toast.LENGTH_SHORT).show();
    }

    private void showGenderPicker() {
        // TODO: Show gender selection dialog
        Toast.makeText(this, "Chọn giới tính", Toast.LENGTH_SHORT).show();
    }

    private void showImagePickerOptions() {
        // TODO: Show image picker options (camera/gallery)
        Toast.makeText(this, "Chọn ảnh từ thư viện hoặc chụp mới", Toast.LENGTH_SHORT).show();
    }

    private void navigateToEditProfile() {
        Intent intent = new Intent(this, EditProfileActivity.class);
        startActivity(intent);
    }

    private void navigateToChangePassword() {
        Intent intent = new Intent(this, ChangePasswordActivity.class);
        startActivity(intent);
    }
}
