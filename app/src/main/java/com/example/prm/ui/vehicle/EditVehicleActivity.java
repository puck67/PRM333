package com.example.prm.ui.vehicle;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.prm.databinding.ActivityEditVehicleBinding;
import com.example.prm.models.ApiResponse;
import com.example.prm.models.UpdateVehicleRequest;
import com.example.prm.models.Vehicle;
import com.example.prm.network.ApiClient;
import com.example.prm.network.VehicleApiService;

import java.util.Calendar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditVehicleActivity extends AppCompatActivity {
    
    private static final String TAG = "EditVehicleActivity";
    private static final String EXTRA_VEHICLE = "vehicle";
    
    private ActivityEditVehicleBinding binding;
    private VehicleApiService vehicleApiService;
    private Vehicle vehicle;
    private String selectedDate = null;
    
    public static Intent newIntent(Context context, Vehicle vehicle) {
        Intent intent = new Intent(context, EditVehicleActivity.class);
        intent.putExtra(EXTRA_VEHICLE, vehicle);
        return intent;
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditVehicleBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        // Hide system action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        
        vehicle = (Vehicle) getIntent().getSerializableExtra(EXTRA_VEHICLE);
        if (vehicle == null) {
            Toast.makeText(this, "Lỗi tải thông tin xe", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        vehicleApiService = ApiClient.getVehicleApiService();
        
        setupViews();
        fillCurrentData();
    }
    
    private void setupViews() {
        binding.btnBack.setOnClickListener(v -> finish());
        
        binding.etLastServiceDate.setOnClickListener(v -> showDatePicker());
        
        binding.btnSave.setOnClickListener(v -> saveChanges());
    }
    
    private void fillCurrentData() {
        binding.etColor.setText(vehicle.getColor());
        binding.etMileage.setText(String.valueOf(vehicle.getCurrentMileage()));
        
        if (vehicle.getLastServiceDate() != null) {
            selectedDate = vehicle.getLastServiceDate();
            binding.etLastServiceDate.setText(selectedDate);
        }
    }
    
    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    // Format: YYYY-MM-DD
                    selectedDate = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    binding.etLastServiceDate.setText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        datePickerDialog.show();
    }
    
    private void saveChanges() {
        String color = binding.etColor.getText().toString().trim();
        String mileageStr = binding.etMileage.getText().toString().trim();
        
        // Validation
        if (color.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập màu sắc", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (mileageStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập số km", Toast.LENGTH_SHORT).show();
            return;
        }
        
        int mileage;
        try {
            mileage = Integer.parseInt(mileageStr);
            if (mileage < 0) {
                Toast.makeText(this, "Số km phải lớn hơn hoặc bằng 0", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Số km không hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Create request
        UpdateVehicleRequest request = new UpdateVehicleRequest(color, mileage, selectedDate);
        
        // Show loading
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnSave.setEnabled(false);
        
        // Get token
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        String token = prefs.getString("token", "");
        
        if (token.isEmpty()) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Call API
        vehicleApiService.updateVehicle("Bearer " + token, vehicle.getVehicleId(), request)
                .enqueue(new Callback<ApiResponse<Vehicle>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Vehicle>> call, Response<ApiResponse<Vehicle>> response) {
                        binding.progressBar.setVisibility(View.GONE);
                        binding.btnSave.setEnabled(true);
                        
                        if (response.isSuccessful() && response.body() != null) {
                            ApiResponse<Vehicle> apiResponse = response.body();
                            if (apiResponse.isSuccess()) {
                                Toast.makeText(EditVehicleActivity.this, 
                                        "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(EditVehicleActivity.this, 
                                        apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(EditVehicleActivity.this, 
                                    "Lỗi cập nhật xe", Toast.LENGTH_SHORT).show();
                        }
                    }
                    
                    @Override
                    public void onFailure(Call<ApiResponse<Vehicle>> call, Throwable t) {
                        binding.progressBar.setVisibility(View.GONE);
                        binding.btnSave.setEnabled(true);
                        Log.e(TAG, "Update vehicle failed", t);
                        Toast.makeText(EditVehicleActivity.this, 
                                "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
