package com.example.prm.ui.technician;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.Calendar;

import com.example.prm.R;
import com.example.prm.databinding.ActivityTechnicianMainBinding;
import com.example.prm.models.ApiResponse;
import com.example.prm.models.TechnicianBooking;
import com.example.prm.models.TechnicianBookingsResponse;
import com.example.prm.models.TechnicianResponse;
import com.example.prm.network.ApiClient;
import com.example.prm.network.TechnicianApiService;
import com.example.prm.ui.auth.LoginActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class TechnicianMainActivity extends AppCompatActivity {
    
    private ActivityTechnicianMainBinding binding;
    private TechnicianApiService technicianApiService;
    private TechnicianBookingAdapter adapter;
    private int technicianId;
    private String token;
    private TechnicianResponse technicianInfo;
    
    private List<TechnicianBooking> allBookings = new ArrayList<>();
    private String selectedDate = "";
    private String searchQuery = "";
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTechnicianMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        setupApiService();
        loadUserData();
        setupViews();
        loadTechnicianInfo();
    }
    
    private void setupApiService() {
        Retrofit retrofit = ApiClient.getClient();
        technicianApiService = retrofit.create(TechnicianApiService.class);
    }
    
    private void loadUserData() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        token = "Bearer " + prefs.getString("token", "");
        technicianId = prefs.getInt("technician_id", 0);
        String userName = prefs.getString("user_name", "Kỹ thuật viên");
        
        // Hiển thị tên người dùng
        binding.tvGreeting.setText("Xin chào, " + userName);
    }
    
    private void setupViews() {
        // Setup RecyclerView
        adapter = new TechnicianBookingAdapter(new ArrayList<>(), this::onBookingClick);
        binding.recyclerViewBookings.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewBookings.setAdapter(adapter);
        
        // Setup SwipeRefresh
        binding.swipeRefresh.setOnRefreshListener(this::refreshData);
        
        // Setup Logout button
        binding.btnLogout.setOnClickListener(v -> logout());
        
        // Setup Date
        String currentDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        binding.tvDate.setText("Hôm nay, " + currentDate);
        
        // Setup Search
        setupSearch();
        
        // Setup Date Filter
        binding.btnDateFilter.setOnClickListener(v -> showDatePicker());
        
        // Setup Bottom Navigation
        setupBottomNavigation();
    }
    
    private void setupBottomNavigation() {
        binding.bottomNavigation.setSelectedItemId(R.id.tech_nav_home);
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.tech_nav_home) {
                return true; // Already here
            } else if (itemId == R.id.tech_nav_parts) {
                startActivity(new Intent(this, TechnicianPartsActivity.class));
                return true;
            } else if (itemId == R.id.tech_nav_more) {
                Toast.makeText(this, "Chức năng đang phát triển", Toast.LENGTH_SHORT).show();
                return true;
            }
            return false;
        });
    }
    
    private void loadTechnicianInfo() {
        if (technicianId == 0) {
            showError("Không tìm thấy thông tin kỹ thuật viên");
            return;
        }
        
        showLoading(true);
        
        // Load parallel để giảm thời gian chờ
        loadTodayBookings();
        
        technicianApiService.getTechnicianById(token, technicianId)
                .enqueue(new Callback<ApiResponse<TechnicianResponse>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<TechnicianResponse>> call, 
                                         Response<ApiResponse<TechnicianResponse>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            ApiResponse<TechnicianResponse> apiResponse = response.body();
                            if (apiResponse.isSuccess()) {
                                technicianInfo = apiResponse.getData();
                                updateCenterInfo();
                            } else {
                                showError(apiResponse.getMessage());
                            }
                        } else {
                            showError("Lỗi khi tải thông tin kỹ thuật viên");
                        }
                    }
                    
                    @Override
                    public void onFailure(Call<ApiResponse<TechnicianResponse>> call, Throwable t) {
                        showError("Lỗi kết nối: " + t.getMessage());
                    }
                });
    }
    
    private void updateCenterInfo() {
        if (technicianInfo != null) {
            binding.tvCenterName.setText(technicianInfo.getCenterName());
            binding.tvCenterAddress.setText(technicianInfo.getCenterAddress());
            binding.tvPosition.setText("Vị trí: " + technicianInfo.getPosition());
            binding.tvExperience.setText("Kinh nghiệm: " + technicianInfo.getYearsOfExperience() + " năm");
        }
    }
    
    private void loadTodayBookings() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        
        technicianApiService.getTechnicianBookings(token, technicianId, today)
                .enqueue(new Callback<ApiResponse<TechnicianBookingsResponse>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<TechnicianBookingsResponse>> call,
                                         Response<ApiResponse<TechnicianBookingsResponse>> response) {
                        showLoading(false);
                        binding.swipeRefresh.setRefreshing(false);
                        
                        if (response.isSuccessful() && response.body() != null) {
                            ApiResponse<TechnicianBookingsResponse> apiResponse = response.body();
                            if (apiResponse.isSuccess()) {
                                TechnicianBookingsResponse data = apiResponse.getData();
                                updateBookingsList(data.getBookings());
                            } else {
                                showError(apiResponse.getMessage());
                            }
                        } else {
                            showError("Lỗi khi tải danh sách lịch hẹn");
                        }
                    }
                    
                    @Override
                    public void onFailure(Call<ApiResponse<TechnicianBookingsResponse>> call, Throwable t) {
                        showLoading(false);
                        binding.swipeRefresh.setRefreshing(false);
                        showError("Lỗi kết nối: " + t.getMessage());
                    }
                });
    }
    
    private void updateBookingsList(List<TechnicianBooking> bookings) {
        // Lưu danh sách gốc
        allBookings = bookings != null ? new ArrayList<>(bookings) : new ArrayList<>();
        
        // Apply filter nếu có
        filterBookings();
    }
    
    private void filterBookings() {
        List<TechnicianBooking> filtered = new ArrayList<>();
        
        for (TechnicianBooking booking : allBookings) {
            // Filter by search query
            if (!searchQuery.isEmpty()) {
                String query = searchQuery.toLowerCase();
                boolean matchCustomer = booking.getCustomerName() != null && 
                    booking.getCustomerName().toLowerCase().contains(query);
                boolean matchPhone = booking.getCustomerPhone() != null && 
                    booking.getCustomerPhone().contains(query);
                boolean matchPlate = booking.getVehiclePlate() != null && 
                    booking.getVehiclePlate().toLowerCase().contains(query);
                boolean matchCode = ("BK" + String.format("%04d", booking.getBookingId())).toLowerCase().contains(query);
                
                if (!matchCustomer && !matchPhone && !matchPlate && !matchCode) {
                    continue;
                }
            }
            
            filtered.add(booking);
        }
        
        // Update UI
        if (filtered.isEmpty()) {
            binding.tvNoBookings.setVisibility(View.VISIBLE);
            binding.recyclerViewBookings.setVisibility(View.GONE);
            binding.tvBookingCount.setText("0 lịch hẹn");
        } else {
            binding.tvNoBookings.setVisibility(View.GONE);
            binding.recyclerViewBookings.setVisibility(View.VISIBLE);
            binding.tvBookingCount.setText(filtered.size() + " lịch hẹn");
            adapter.updateData(filtered);
        }
    }
    
    private void setupSearch() {
        // Search text change listener
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString().trim();
                
                // Show/hide clear button
                binding.btnClearSearch.setVisibility(searchQuery.isEmpty() ? View.GONE : View.VISIBLE);
                
                // Filter bookings
                filterBookings();
            }
            
            @Override
            public void afterTextChanged(Editable s) {}
        });
        
        // Clear search button
        binding.btnClearSearch.setOnClickListener(v -> {
            binding.etSearch.setText("");
            binding.etSearch.clearFocus();
        });
    }
    
    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        
        // Parse selected date nếu có
        if (!selectedDate.isEmpty()) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Date date = sdf.parse(selectedDate);
                if (date != null) {
                    calendar.setTime(date);
                }
            } catch (Exception e) {
                // Use current date
            }
        }
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            this,
            (view, year, month, dayOfMonth) -> {
                // Update selected date
                calendar.set(year, month, dayOfMonth);
                selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.getTime());
                
                // Update UI date text
                String displayDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(calendar.getTime());
                binding.tvDate.setText(displayDate);
                
                // Load bookings for selected date
                loadBookingsForDate(selectedDate);
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        datePickerDialog.show();
    }
    
    private void loadBookingsForDate(String date) {
        showLoading(true);
        
        technicianApiService.getTechnicianBookings(token, technicianId, date)
            .enqueue(new Callback<ApiResponse<TechnicianBookingsResponse>>() {
                @Override
                public void onResponse(Call<ApiResponse<TechnicianBookingsResponse>> call,
                                     Response<ApiResponse<TechnicianBookingsResponse>> response) {
                    showLoading(false);
                    
                    if (response.isSuccessful() && response.body() != null) {
                        ApiResponse<TechnicianBookingsResponse> apiResponse = response.body();
                        if (apiResponse.isSuccess()) {
                            TechnicianBookingsResponse data = apiResponse.getData();
                            updateBookingsList(data.getBookings());
                        } else {
                            showError(apiResponse.getMessage());
                        }
                    } else {
                        showError("Lỗi khi tải danh sách lịch hẹn");
                    }
                }
                
                @Override
                public void onFailure(Call<ApiResponse<TechnicianBookingsResponse>> call, Throwable t) {
                    showLoading(false);
                    showError("Lỗi kết nối: " + t.getMessage());
                }
            });
    }
    
    private void refreshData() {
        // Reset search
        binding.etSearch.setText("");
        
        // Reset to today
        selectedDate = "";
        String currentDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        binding.tvDate.setText("Hôm nay, " + currentDate);
        
        // Reload
        loadTechnicianInfo();
    }
    
    private void onBookingClick(TechnicianBooking booking) {
        Intent intent = new Intent(this, TechnicianBookingDetailActivity.class);
        intent.putExtra("booking_id", booking.getBookingId());
        intent.putExtra("service_id", booking.getServiceId());
        startActivity(intent);
    }
    
    private void logout() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        prefs.edit().clear().apply();
        
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    private void showLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
    }
    
    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
