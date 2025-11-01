package com.example.prm.ui.vehicle;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.prm.databinding.ActivityVehicleDetailBinding;
import com.example.prm.models.ApiResponse;
import com.example.prm.models.Vehicle;
import com.example.prm.network.ApiClient;
import com.example.prm.network.VehicleApiService;

import java.text.NumberFormat;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VehicleDetailActivity extends AppCompatActivity {
    
    private static final String TAG = "VehicleDetailActivity";
    private static final String EXTRA_VEHICLE_ID = "vehicle_id";
    
    private ActivityVehicleDetailBinding binding;
    private VehicleApiService vehicleApiService;
    private int vehicleId;
    private Vehicle currentVehicle;
    
    public static Intent newIntent(Context context, int vehicleId) {
        Intent intent = new Intent(context, VehicleDetailActivity.class);
        intent.putExtra(EXTRA_VEHICLE_ID, vehicleId);
        return intent;
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityVehicleDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        // Hide system action bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        
        vehicleId = getIntent().getIntExtra(EXTRA_VEHICLE_ID, 0);
        if (vehicleId == 0) {
            Toast.makeText(this, "ID xe không hợp lệ", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        vehicleApiService = ApiClient.getVehicleApiService();
        
        setupViews();
        loadVehicleDetail();
    }
    
    private void setupViews() {
        binding.btnBack.setOnClickListener(v -> finish());
        
        binding.btnEdit.setOnClickListener(v -> {
            if (currentVehicle != null) {
                // Navigate to edit screen
                Intent intent = EditVehicleActivity.newIntent(this, currentVehicle);
                startActivity(intent);
            }
        });
        
        binding.btnBookService.setOnClickListener(v -> {
            // Navigate to booking
            Intent intent = new Intent(this, com.example.prm.ui.booking.BookingStepperActivity.class);
            if (currentVehicle != null) {
                intent.putExtra("preselected_vehicle_id", currentVehicle.getVehicleId());
            }
            startActivity(intent);
        });
        
        binding.btnDelete.setOnClickListener(v -> showDeleteConfirmation());
    }
    
    private void loadVehicleDetail() {
        binding.progressBar.setVisibility(View.VISIBLE);
        
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        String token = prefs.getString("token", "");
        
        if (token.isEmpty()) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        vehicleApiService.getVehicleById("Bearer " + token, vehicleId)
                .enqueue(new Callback<ApiResponse<Vehicle>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Vehicle>> call, Response<ApiResponse<Vehicle>> response) {
                        binding.progressBar.setVisibility(View.GONE);
                        
                        if (response.isSuccessful() && response.body() != null) {
                            ApiResponse<Vehicle> apiResponse = response.body();
                            if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                                currentVehicle = apiResponse.getData();
                                displayVehicleInfo(currentVehicle);
                            } else {
                                Toast.makeText(VehicleDetailActivity.this, 
                                        apiResponse.getMessage(), Toast.LENGTH_SHORT).show();
                                finish();
                            }
                        } else {
                            Toast.makeText(VehicleDetailActivity.this, 
                                    "Lỗi tải thông tin xe", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    }
                    
                    @Override
                    public void onFailure(Call<ApiResponse<Vehicle>> call, Throwable t) {
                        binding.progressBar.setVisibility(View.GONE);
                        Log.e(TAG, "Load vehicle failed", t);
                        Toast.makeText(VehicleDetailActivity.this, 
                                "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
    }
    
    private void displayVehicleInfo(Vehicle vehicle) {
        binding.tvLicensePlate.setText(vehicle.getLicensePlate());
        binding.tvVin.setText(vehicle.getVin());
        binding.tvColor.setText(vehicle.getColor());
        
        // Format mileage
        NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
        binding.tvMileage.setText(formatter.format(vehicle.getCurrentMileage()) + " km");
        
        // Model name
        if (vehicle.getVehicleModel() != null) {
            binding.tvModelName.setText(vehicle.getVehicleModel().getModelName());
        } else {
            binding.tvModelName.setText("N/A");
        }
        
        // Last service date
        if (vehicle.getLastServiceDate() != null) {
            binding.tvLastService.setText(vehicle.getLastServiceDate());
        } else {
            binding.tvLastService.setText("Chưa có");
        }
    }
    
    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc muốn xóa xe này không? Hành động này không thể hoàn tác.")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    Toast.makeText(this, "Tính năng xóa xe đang được phát triển", Toast.LENGTH_SHORT).show();
                    // TODO: Implement delete when API is available
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Reload vehicle data when returning from edit screen
        if (vehicleId != 0) {
            loadVehicleDetail();
        }
    }
}
