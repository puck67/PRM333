package com.example.prm.ui.vehicle;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.prm.ui.home.HomeActivity;
import com.example.prm.R;
import com.example.prm.models.ApiResponse;
import com.example.prm.models.CreateVehicleRequest;
import com.example.prm.models.Vehicle;
import com.example.prm.models.VehicleModel;
import com.example.prm.models.VehicleRequestWrapper;
import com.example.prm.network.ApiClient;
import com.example.prm.network.VehicleApiService;
import com.example.prm.network.VehicleModelApiService;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddVehicleActivity extends AppCompatActivity {
    private static final String TAG = "AddVehicleActivity";

    // UI Components
    private Toolbar toolbar;
    private ScrollView scrollFormContent;
    private LinearLayout layoutLoading;
    
    // Form Fields
    private TextInputEditText etLicensePlate; // VIN field
    private TextInputEditText etLicensePlateNumber; // License plate field
    private AutoCompleteTextView etVehicleModel; // Model dropdown
    private TextInputEditText etColor;
    private TextInputEditText etCurrentMileage;
    private TextInputEditText etLastServiceDate;
    
    
    // Buttons
    private Button btnCancel;
    private Button btnSave;

    // API and Preferences
    private VehicleApiService vehicleApiService;
    private VehicleModelApiService vehicleModelApiService;
    private SharedPreferences sharedPreferences;
    private int currentUserId;
    
    // Vehicle Models
    private List<VehicleModel> vehicleModels = new ArrayList<>();
    private int selectedModelId = 0;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_vehicle);

        initViews();
        setupToolbar();
        initServices();
        setupDatePickers();
        setupClickListeners();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        scrollFormContent = findViewById(R.id.scroll_form_content);
        layoutLoading = findViewById(R.id.layout_loading);
        
        etLicensePlate = findViewById(R.id.et_license_plate); // VIN field
        etLicensePlateNumber = findViewById(R.id.et_license_plate_number); // License plate field
        etVehicleModel = findViewById(R.id.et_vehicle_model); // Model dropdown
        etColor = findViewById(R.id.et_color);
        etCurrentMileage = findViewById(R.id.et_current_mileage);
        etLastServiceDate = findViewById(R.id.et_last_service_date);
        
        
        btnCancel = findViewById(R.id.btn_cancel);
        btnSave = findViewById(R.id.btn_save);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void initServices() {
        vehicleApiService = ApiClient.getVehicleApiService();
        vehicleModelApiService = ApiClient.getVehicleModelApiService();
        sharedPreferences = getSharedPreferences("app_prefs", MODE_PRIVATE);
        currentUserId = sharedPreferences.getInt("user_id", 0);
        
        // Load vehicle models khi khởi tạo
        loadVehicleModels();
    }

    private void setupDatePickers() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat displayFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        
        // Last Service Date picker
        etLastServiceDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    etLastServiceDate.setText(displayFormat.format(calendar.getTime()));
                    etLastServiceDate.setTag(dateFormat.format(calendar.getTime())); // Store API format
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.show();
        });

        
    }


    private void setupClickListeners() {
        btnCancel.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveVehicle());
        
        // Temporary workaround: Add long click to show technical info
        btnSave.setOnLongClickListener(v -> {
            Toast.makeText(this, "Chức năng thêm xe đang được bảo trì do lỗi database schema", Toast.LENGTH_LONG).show();
            return true;
        });
    }

    private void loadVehicleModels() {
        Log.d(TAG, "Loading vehicle models...");
        Call<List<VehicleModel>> call = vehicleModelApiService.getActiveModels();
        call.enqueue(new Callback<List<VehicleModel>>() {
            @Override
            public void onResponse(Call<List<VehicleModel>> call, Response<List<VehicleModel>> response) {
                Log.d(TAG, "Vehicle models response code: " + response.code());
                if (response.isSuccessful() && response.body() != null) {
                    vehicleModels = response.body();
                    Log.d(TAG, "Loaded " + vehicleModels.size() + " vehicle models");
                    
                    // Debug: Log models
                    for (VehicleModel model : vehicleModels) {
                        Log.d(TAG, "Model: " + model.getModelName() + " (ID: " + model.getModelId() + ")");
                    }
                    
                    // Setup dropdown adapter
                    ArrayAdapter<VehicleModel> adapter = new ArrayAdapter<>(
                        AddVehicleActivity.this,
                        android.R.layout.simple_dropdown_item_1line,
                        vehicleModels
                    );
                    etVehicleModel.setAdapter(adapter);
                    
                    // Show dropdown khi click
                    etVehicleModel.setOnClickListener(v -> {
                        Log.d(TAG, "Model field clicked, showing dropdown");
                        etVehicleModel.showDropDown();
                    });
                    
                    // Show dropdown khi focus
                    etVehicleModel.setOnFocusChangeListener((v, hasFocus) -> {
                        if (hasFocus) {
                            Log.d(TAG, "Model field focused, showing dropdown");
                            etVehicleModel.showDropDown();
                        }
                    });
                    
                    // Handle selection
                    etVehicleModel.setOnItemClickListener((parent, view, position, id) -> {
                        VehicleModel selectedModel = (VehicleModel) parent.getItemAtPosition(position);
                        selectedModelId = selectedModel.getModelId();
                        Log.d(TAG, "Selected model: " + selectedModel.getModelName() + " (ID: " + selectedModelId + ")");
                    });
                } else {
                    Log.e(TAG, "Failed to load vehicle models: " + response.code());
                    try {
                        if (response.errorBody() != null) {
                            String errorBody = response.errorBody().string();
                            Log.e(TAG, "Error body: " + errorBody);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error reading error body", e);
                    }
                    Toast.makeText(AddVehicleActivity.this, 
                        "Không thể tải danh sách model xe", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<VehicleModel>> call, Throwable t) {
                Log.e(TAG, "Error loading vehicle models", t);
                Toast.makeText(AddVehicleActivity.this, 
                    "Lỗi kết nối khi tải danh sách model xe", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveVehicle() {
        if (!validateForm()) {
            return;
        }

        String token = sharedPreferences.getString("token", "");
        if (token.isEmpty()) {
            Toast.makeText(this, "Phiên đăng nhập đã hết hạn", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Get customer ID from SharedPreferences (lưu khi login)
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        int customerId = prefs.getInt("customer_id", 0);

        if (customerId == 0) {
            Toast.makeText(this, "Không tìm thấy thông tin khách hàng. Vui lòng đăng nhập lại.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Create vehicle request object
        String vinNumber = etLicensePlate.getText().toString().trim().toUpperCase();
        String licensePlate = etLicensePlateNumber.getText().toString().trim().toUpperCase();
        
        CreateVehicleRequest request = new CreateVehicleRequest();
        // Debug: Log customer ID
        Log.d(TAG, "Customer ID from SharedPreferences: " + customerId);
        
        // Set customerId từ SharedPreferences
        request.setCustomerId(customerId);
        
        // Set modelId từ dropdown selection
        if (selectedModelId == 0) {
            Toast.makeText(this, "Vui lòng chọn model xe", Toast.LENGTH_SHORT).show();
            return;
        }
        request.setModelId(selectedModelId);
        
        request.setVin(vinNumber);
        request.setLicensePlate(licensePlate);
        request.setColor(etColor.getText().toString().trim());
        
        // Get current mileage from input, default to 0 if empty
        String mileageStr = etCurrentMileage.getText().toString().trim();
        int currentMileage = mileageStr.isEmpty() ? 0 : Integer.parseInt(mileageStr);
        request.setCurrentMileage(currentMileage);
        
        // Get dates from pickers (stored in tag as yyyy-MM-dd format)
        String lastServiceDate = etLastServiceDate.getTag() != null ? 
            etLastServiceDate.getTag().toString() : null;
        
        // Only set lastServiceDate if it's not empty
        if (lastServiceDate != null && !lastServiceDate.trim().isEmpty()) {
            request.setLastServiceDate(lastServiceDate);
        } else {
            request.setLastServiceDate(null); // Explicitly set to null
        }
        

        // Debug: Log request details
        Log.d(TAG, "Creating vehicle with data:");
        Log.d(TAG, "CustomerId: " + request.getCustomerId());
        Log.d(TAG, "ModelId: " + request.getModelId());
        Log.d(TAG, "VIN: " + request.getVin());
        Log.d(TAG, "LicensePlate: " + request.getLicensePlate());
        Log.d(TAG, "Color: " + request.getColor());
        Log.d(TAG, "CurrentMileage: " + request.getCurrentMileage());
        Log.d(TAG, "LastServiceDate: " + request.getLastServiceDate());

        showLoadingState();

        Call<ApiResponse<Vehicle>> call = vehicleApiService.createVehicle("Bearer " + token, request);
        call.enqueue(new Callback<ApiResponse<Vehicle>>() {
            @Override
            public void onResponse(Call<ApiResponse<Vehicle>> call, Response<ApiResponse<Vehicle>> response) {
                hideLoadingState();
                
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<Vehicle> apiResponse = response.body();
                    if (apiResponse.isSuccess()) {
                        Toast.makeText(AddVehicleActivity.this, 
                            "Thêm xe thành công!", Toast.LENGTH_SHORT).show();
                        
                        // Chuyển về trang chủ và refresh danh sách xe
                        Intent intent = new Intent(AddVehicleActivity.this, HomeActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        intent.putExtra("refresh_vehicles", true);
                        startActivity(intent);
                        finish();
                    } else {
                        String errorMsg = apiResponse.getMessage() != null ? 
                            apiResponse.getMessage() : "Có lỗi xảy ra khi thêm xe";
                        Toast.makeText(AddVehicleActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                    }
                } else if (response.code() == 400) {
                    // Debug: Log error response details
                    try {
                        if (response.errorBody() != null) {
                            String errorBody = response.errorBody().string();
                            Log.e(TAG, "400 Error Response: " + errorBody);
                            Toast.makeText(AddVehicleActivity.this, 
                                "Lỗi: " + errorBody, Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(AddVehicleActivity.this, 
                                "Thông tin xe không hợp lệ", Toast.LENGTH_LONG).show();
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing 400 response", e);
                        Toast.makeText(AddVehicleActivity.this, 
                            "Thông tin xe không hợp lệ", Toast.LENGTH_LONG).show();
                    }
                } else if (response.code() == 401) {
                    Toast.makeText(AddVehicleActivity.this, 
                        "Phiên đăng nhập đã hết hạn", Toast.LENGTH_SHORT).show();
                    finish();
                } else if (response.code() == 500) {
                    try {
                        // Try to parse server error message
                        if (response.errorBody() != null) {
                            String errorBody = response.errorBody().string();
                            Log.e(TAG, "Server error 500: " + errorBody);
                            
                            // Check if it's the specific database error we know about
                            if (errorBody.contains("Invalid column name") || 
                                errorBody.contains("NextServiceDue") || 
                                errorBody.contains("PurchaseDate")) {
                                Toast.makeText(AddVehicleActivity.this, 
                                    "Tạm thời không thể thêm xe mới. Hệ thống đang được cập nhật.", 
                                    Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(AddVehicleActivity.this, 
                                    "Hệ thống đang bảo trì. Vui lòng thử lại sau.", Toast.LENGTH_LONG).show();
                            }
                        } else {
                            Toast.makeText(AddVehicleActivity.this, 
                                "Hệ thống đang bảo trì. Vui lòng thử lại sau.", Toast.LENGTH_LONG).show();
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing server response", e);
                        Toast.makeText(AddVehicleActivity.this, 
                            "Hệ thống đang bảo trì. Vui lòng thử lại sau.", Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(AddVehicleActivity.this, 
                        "Lỗi kết nối: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Vehicle>> call, Throwable t) {
                hideLoadingState();
                Log.e(TAG, "Failed to create vehicle", t);
                Toast.makeText(AddVehicleActivity.this, 
                    "Lỗi kết nối mạng", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean validateForm() {
        boolean isValid = true;
        
        // VIN (Số khung)
        String vin = etLicensePlate.getText().toString().trim();
        if (TextUtils.isEmpty(vin)) {
            etLicensePlate.setError("Vui lòng nhập số khung VIN");
            isValid = false;
        } else if (vin.length() != 17) {
            etLicensePlate.setError("Số khung VIN phải có đúng 17 ký tự");
            isValid = false;
        }

        // License Plate (Biển số xe)
        String licensePlate = etLicensePlateNumber.getText().toString().trim();
        if (TextUtils.isEmpty(licensePlate)) {
            etLicensePlateNumber.setError("Vui lòng nhập biển số xe");
            isValid = false;
        }

        // Model xe
        String model = etVehicleModel.getText().toString().trim();
        if (TextUtils.isEmpty(model) || selectedModelId == 0) {
            etVehicleModel.setError("Vui lòng chọn model xe");
            isValid = false;
        }

        // Color
        String color = etColor.getText().toString().trim();
        if (TextUtils.isEmpty(color)) {
            etColor.setError("Vui lòng nhập màu sắc");
            isValid = false;
        }

        // Current Mileage (optional, default to 0)
        String mileageStr = etCurrentMileage.getText().toString().trim();
        if (!TextUtils.isEmpty(mileageStr)) {
            try {
                int mileage = Integer.parseInt(mileageStr);
                if (mileage < 0) {
                    etCurrentMileage.setError("Số km phải lớn hơn hoặc bằng 0");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                etCurrentMileage.setError("Số km phải là số nguyên");
                isValid = false;
            }
        }

        // Last Service Date (optional - can be null in database)
        // No validation needed as it's optional

        return isValid;
    }

    private void showLoadingState() {
        layoutLoading.setVisibility(View.VISIBLE);
        scrollFormContent.setVisibility(View.GONE);
    }

    private void hideLoadingState() {
        layoutLoading.setVisibility(View.GONE);
        scrollFormContent.setVisibility(View.VISIBLE);
    }
}
