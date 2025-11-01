package com.example.prm.ui.admin.services;

import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.prm.R;
import com.example.prm.models.admin.ServiceDetail;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;

import java.text.NumberFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class ServiceDetailActivity extends AppCompatActivity {

    private TextView tvServiceName, tvDescription, tvPrice, tvDuration;
    private TextView tvServiceId, tvCategory;
    private Chip chipStatus;
    private LinearLayout llChecklist;
    private MaterialButton btnEdit, btnDelete;
    private ImageButton btnBack;
    private ServiceDetail service;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_detail);
        
        // Get service data from intent
        service = (ServiceDetail) getIntent().getSerializableExtra("service");
        if (service == null) {
            finish();
            return;
        }
        
        initViews();
        bindData();
        setupListeners();
    }
    
    private void initViews() {
        tvServiceName = findViewById(R.id.tv_service_name);
        tvDescription = findViewById(R.id.tv_service_description);
        tvPrice = findViewById(R.id.tv_service_price);
        tvDuration = findViewById(R.id.tv_service_duration);
        tvServiceId = findViewById(R.id.tv_service_id);
        tvCategory = findViewById(R.id.tv_service_category);
        chipStatus = findViewById(R.id.chip_status);
        llChecklist = findViewById(R.id.ll_checklist);
        btnEdit = findViewById(R.id.btn_edit);
        btnDelete = findViewById(R.id.btn_delete);
        btnBack = findViewById(R.id.btn_back);
    }
    
    private void bindData() {
        tvServiceName.setText(service.getServiceName());
        tvDescription.setText(service.getDescription());
        
        // Format price
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        tvPrice.setText(formatter.format(service.getBasePrice()));
        
        // Duration
        tvDuration.setText("Thời gian: " + service.getEstimatedDuration() + " phút");
        
        // Service info
        tvServiceId.setText("ID: " + service.getServiceId());
        tvCategory.setText("Danh mục: " + getCategoryName(service.getCategoryId()));
        
        // Status
        if (service.isActive()) {
            chipStatus.setText("Đang cung cấp");
            chipStatus.setChipBackgroundColorResource(R.color.success_color);
        } else {
            chipStatus.setText("Tạm ngừng");
            chipStatus.setChipBackgroundColorResource(R.color.error_color);
        }
        
        // Load checklist items
        loadChecklistItems();
    }
    
    private void loadChecklistItems() {
        // Get checklist items based on service type
        List<String> checklistItems = getChecklistForService(service.getServiceName());
        
        for (String item : checklistItems) {
            CheckBox checkBox = new CheckBox(this);
            checkBox.setText(item);
            checkBox.setTextSize(14);
            checkBox.setPadding(0, 8, 0, 8);
            checkBox.setClickable(false); // Read-only for admin view
            llChecklist.addView(checkBox);
        }
    }
    
    private List<String> getChecklistForService(String serviceName) {
        if (serviceName.toLowerCase().contains("bảo dưỡng")) {
            if (serviceName.toLowerCase().contains("cấp nhỏ")) {
                return Arrays.asList(
                    "Kiểm tra toàn diện hệ thống điện",
                    "Kiểm tra pin và mức điện áp",
                    "Kiểm tra động cơ và các bộ phận chính",
                    "Kiểm tra phanh và hệ thống an toàn",
                    "Kiểm tra lốp xe và áp suất",
                    "Thay dầu nhớt (nếu cần)",
                    "Kiểm tra đèn và tín hiệu",
                    "Vệ sinh xe cơ bản"
                );
            } else if (serviceName.toLowerCase().contains("cấp trung")) {
                return Arrays.asList(
                    "Tất cả hạng mục bảo dưỡng cấp nhỏ",
                    "Kiểm tra tình trạng pin chi tiết",
                    "Kiểm tra dung lượng và tuổi thọ pin",
                    "Kiểm tra hệ thống làm mát",
                    "Kiểm tra và điều chỉnh phanh",
                    "Kiểm tra hệ thống treo",
                    "Kiểm tra và bổ sung các loại dầu",
                    "Vệ sinh toàn diện xe"
                );
            } else {
                return Arrays.asList(
                    "Tất cả hạng mục bảo dưỡng cấp trung",
                    "Kiểm tra hệ thống BMS (Battery Management System)",
                    "Kiểm tra bo mạch điều khiển",
                    "Kiểm tra công suất động cơ",
                    "Kiểm tra dây sạc và khả năng sạc",
                    "Cập nhật phần mềm xe (nếu có)",
                    "Kiểm tra toàn bộ hệ thống điện tử",
                    "Thay thế các linh kiện theo định kỳ",
                    "Làm sạch và bảo dưỡng toàn diện"
                );
            }
        }
        
        // Default checklist
        return Arrays.asList(
            "Kiểm tra sơ bộ",
            "Chẩn đoán vấn đề",
            "Báo giá sửa chữa",
            "Thực hiện sửa chữa",
            "Kiểm tra sau sửa chữa",
            "Bàn giao xe"
        );
    }
    
    private String getCategoryName(int categoryId) {
        switch (categoryId) {
            case 1: return "Bảo dưỡng định kỳ";
            case 2: return "Sửa chữa";
            case 3: return "Thay thế linh kiện";
            case 4: return "Kiểm tra tổng quát";
            default: return "Khác";
        }
    }
    
    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        
        btnEdit.setOnClickListener(v -> {
            Toast.makeText(this, "Chỉnh sửa dịch vụ", Toast.LENGTH_SHORT).show();
        });
        
        btnDelete.setOnClickListener(v -> {
            Toast.makeText(this, "Xóa dịch vụ", Toast.LENGTH_SHORT).show();
        });
    }
}
