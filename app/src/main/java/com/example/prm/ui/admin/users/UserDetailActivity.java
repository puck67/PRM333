package com.example.prm.ui.admin.users;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.prm.R;
import com.example.prm.models.admin.UserDetail;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class UserDetailActivity extends AppCompatActivity {

    private TextView tvName, tvEmail, tvPhone, tvAddress, tvAvatar;
    private TextView tvUserId, tvCreatedAt, tvLastLogin;
    private Chip chipRole, chipStatus;
    private MaterialButton btnActivate, btnEdit, btnDelete;
    private ImageButton btnBack;
    private UserDetail user;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_detail);
        
        // Get user data from intent
        user = (UserDetail) getIntent().getSerializableExtra("user");
        if (user == null) {
            finish();
            return;
        }
        
        initViews();
        bindData();
        setupListeners();
    }
    
    private void initViews() {
        tvName = findViewById(R.id.tv_user_name);
        tvEmail = findViewById(R.id.tv_user_email);
        tvPhone = findViewById(R.id.tv_user_phone);
        tvAddress = findViewById(R.id.tv_user_address);
        tvAvatar = findViewById(R.id.tv_avatar);
        tvUserId = findViewById(R.id.tv_user_id);
        tvCreatedAt = findViewById(R.id.tv_created_at);
        tvLastLogin = findViewById(R.id.tv_last_login);
        chipRole = findViewById(R.id.chip_role);
        chipStatus = findViewById(R.id.chip_status);
        btnActivate = findViewById(R.id.btn_activate);
        btnEdit = findViewById(R.id.btn_edit);
        btnDelete = findViewById(R.id.btn_delete);
        btnBack = findViewById(R.id.btn_back);
    }
    
    private void bindData() {
        tvName.setText(user.getFullName());
        tvEmail.setText(user.getEmail());
        tvPhone.setText(user.getPhoneNumber());
        tvAddress.setText(user.getAddress() != null ? user.getAddress() : "Chưa có địa chỉ");
        
        // Avatar
        String initial = user.getFullName() != null && !user.getFullName().isEmpty() 
            ? user.getFullName().substring(0, 1).toUpperCase() 
            : "U";
        tvAvatar.setText(initial);
        
        // User info
        tvUserId.setText("ID: " + user.getUserId());
        
        // Format dates
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        if (user.getCreatedAt() != null) {
            tvCreatedAt.setText("Ngày tạo: " + sdf.format(user.getCreatedAt()));
        }
        
        // Role
        chipRole.setText(user.getRole());
        int roleColor = getRoleColor(user.getRole());
        chipRole.setChipBackgroundColorResource(roleColor);
        
        // Status
        if (user.isActive()) {
            chipStatus.setText("Đang hoạt động");
            chipStatus.setChipBackgroundColorResource(R.color.success_color);
            btnActivate.setText("Vô hiệu hóa");
        } else {
            chipStatus.setText("Đã vô hiệu");
            chipStatus.setChipBackgroundColorResource(R.color.error_color);
            btnActivate.setText("Kích hoạt");
        }
    }
    
    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        
        btnActivate.setOnClickListener(v -> {
            // TODO: Call API to activate/deactivate
            String action = user.isActive() ? "vô hiệu hóa" : "kích hoạt";
            Toast.makeText(this, "Đã " + action + " tài khoản", Toast.LENGTH_SHORT).show();
        });
        
        btnEdit.setOnClickListener(v -> {
            Toast.makeText(this, "Chỉnh sửa thông tin", Toast.LENGTH_SHORT).show();
        });
        
        btnDelete.setOnClickListener(v -> {
            Toast.makeText(this, "Xóa tài khoản", Toast.LENGTH_SHORT).show();
        });
    }
    
    private int getRoleColor(String role) {
        if (role == null) return R.color.admin_text_secondary;
        switch (role.toUpperCase()) {
            case "ADMIN": return R.color.admin_error;
            case "STAFF": return R.color.admin_primary;
            case "TECHNICIAN": return R.color.admin_accent;
            default: return R.color.admin_text_secondary;
        }
    }
}
