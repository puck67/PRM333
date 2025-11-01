package com.example.prm.ui.admin.staff;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.prm.R;
import com.example.prm.models.admin.StaffDetail;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class StaffDetailActivity extends AppCompatActivity {

    private TextView tvName, tvEmail, tvPhone, tvAvatar;
    private TextView tvStaffId, tvJoinDate, tvCenter, tvSalary;
    private Chip chipPosition, chipStatus;
    private MaterialButton btnActivate, btnEdit, btnDelete;
    private ImageButton btnBack;
    private StaffDetail staff;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_detail);
        
        // Get staff data from intent
        staff = (StaffDetail) getIntent().getSerializableExtra("staff");
        if (staff == null) {
            finish();
            return;
        }
        
        initViews();
        bindData();
        setupListeners();
    }
    
    private void initViews() {
        tvName = findViewById(R.id.tv_staff_name);
        tvEmail = findViewById(R.id.tv_staff_email);
        tvPhone = findViewById(R.id.tv_staff_phone);
        tvAvatar = findViewById(R.id.tv_avatar);
        tvStaffId = findViewById(R.id.tv_staff_id);
        tvJoinDate = findViewById(R.id.tv_join_date);
        tvCenter = findViewById(R.id.tv_staff_center);
        tvSalary = findViewById(R.id.tv_salary);
        chipPosition = findViewById(R.id.chip_position);
        chipStatus = findViewById(R.id.chip_status);
        btnActivate = findViewById(R.id.btn_activate);
        btnEdit = findViewById(R.id.btn_edit);
        btnDelete = findViewById(R.id.btn_delete);
        btnBack = findViewById(R.id.btn_back);
    }
    
    private void bindData() {
        tvName.setText(staff.getFullName());
        tvEmail.setText(staff.getEmail() != null ? staff.getEmail() : "Chưa có email");
        tvPhone.setText(staff.getPhoneNumber() != null ? staff.getPhoneNumber() : "Chưa có SĐT");
        
        // Avatar
        String initial = staff.getFullName() != null && !staff.getFullName().isEmpty() 
            ? staff.getFullName().substring(0, 1).toUpperCase() 
            : "S";
        tvAvatar.setText(initial);
        
        // Staff info
        tvStaffId.setText("ID: " + staff.getStaffId());
        tvCenter.setText("Chi nhánh: " + (staff.getCenterName() != null ? staff.getCenterName() : "Chưa phân công"));
        tvSalary.setText("Lương: " + formatCurrency(staff.getSalary()));
        
        // Format dates
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        if (staff.getHiredDate() != null) {
            tvJoinDate.setText("Ngày vào làm: " + staff.getHiredDate());
        }
        
        // Position
        chipPosition.setText(staff.getPosition() != null ? staff.getPosition() : "STAFF");
        
        // Status
        if (staff.isActive()) {
            chipStatus.setText("Đang làm việc");
            chipStatus.setChipBackgroundColorResource(R.color.success_color);
            btnActivate.setText("Tạm nghỉ");
        } else {
            chipStatus.setText("Đã nghỉ");
            chipStatus.setChipBackgroundColorResource(R.color.error_color);
            btnActivate.setText("Kích hoạt");
        }
    }
    
    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        
        btnActivate.setOnClickListener(v -> {
            String action = staff.isActive() ? "tạm nghỉ" : "kích hoạt";
            Toast.makeText(this, "Đã " + action + " nhân viên", Toast.LENGTH_SHORT).show();
        });
        
        btnEdit.setOnClickListener(v -> {
            Toast.makeText(this, "Chỉnh sửa thông tin", Toast.LENGTH_SHORT).show();
        });
        
        btnDelete.setOnClickListener(v -> {
            Toast.makeText(this, "Xóa nhân viên", Toast.LENGTH_SHORT).show();
        });
    }
    
    private String formatCurrency(double amount) {
        return String.format(Locale.getDefault(), "%,.0f VNĐ", amount);
    }
}
