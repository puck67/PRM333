package com.example.prm.ui.booking;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.prm.R;
import com.example.prm.models.Center;
import com.example.prm.models.ApiResponse;
import com.example.prm.network.ApiClient;
import com.example.prm.network.CenterApiService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CenterDetailActivity extends AppCompatActivity {
    
    private static final String TAG = "CenterDetailActivity";
    
    // Views
    private TextView tvCenterName, tvAddress, tvPhone, tvRating, tvReviews, tvOperatingHours;
    private Button btnBookService;
    private ImageView btnNavigate;
    private ProgressBar progressBar;
    private View layoutContent, layoutError;
    private Button btnRetry;
    
    // Data
    private CenterApiService centerApiService;
    private int centerId;
    private Center center;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_center_detail);
        
        // Get center info
        centerId = getIntent().getIntExtra("center_id", -1);
        String centerName = getIntent().getStringExtra("center_name");
        
        // Init views
        initViews();
        
        // Setup toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(centerName != null ? centerName : "Chi tiết trung tâm");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
        
        // Init API service
        centerApiService = ApiClient.getRetrofitInstance().create(CenterApiService.class);
        
        // Load center details
        loadCenterDetails();
    }
    
    private void initViews() {
        tvCenterName = findViewById(R.id.tv_center_name);
        tvAddress = findViewById(R.id.tv_address);
        tvPhone = findViewById(R.id.tv_phone);
        tvRating = findViewById(R.id.tv_rating);
        tvReviews = findViewById(R.id.tv_reviews);
        tvOperatingHours = findViewById(R.id.tv_operating_hours);
        btnBookService = findViewById(R.id.btn_book_service);
        btnNavigate = findViewById(R.id.btn_navigate);
        progressBar = findViewById(R.id.progress_bar);
        layoutContent = findViewById(R.id.layout_content);
        layoutError = findViewById(R.id.layout_error);
        btnRetry = findViewById(R.id.btn_retry);
        
        // Setup click listeners
        btnRetry.setOnClickListener(v -> loadCenterDetails());
        btnBookService.setOnClickListener(v -> navigateToBooking());
        btnNavigate.setOnClickListener(v -> openGoogleMaps());
        
        // Phone click to call
        tvPhone.setOnClickListener(v -> {
            if (center != null && center.getPhoneNumber() != null) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + center.getPhoneNumber()));
                startActivity(intent);
            }
        });
    }
    
    private void loadCenterDetails() {
        // Show loading
        progressBar.setVisibility(View.VISIBLE);
        layoutContent.setVisibility(View.GONE);
        layoutError.setVisibility(View.GONE);
        
        Log.d(TAG, "Loading center details for ID: " + centerId);
        
        Call<ApiResponse<Center>> call = centerApiService.getCenterById(centerId);
        call.enqueue(new Callback<ApiResponse<Center>>() {
            @Override
            public void onResponse(Call<ApiResponse<Center>> call, Response<ApiResponse<Center>> response) {
                progressBar.setVisibility(View.GONE);
                
                Log.d(TAG, "API Response Code: " + response.code());
                
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<Center> apiResponse = response.body();
                    Log.d(TAG, "API Success: " + apiResponse.isSuccess());
                    
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        center = apiResponse.getData();
                        displayCenterDetails();
                        layoutContent.setVisibility(View.VISIBLE);
                        Log.d(TAG, "Center loaded: " + center.getCenterName());
                    } else {
                        showError("Không tìm thấy thông tin trung tâm");
                    }
                } else {
                    showError("Lỗi kết nối: " + response.code());
                }
            }
            
            @Override
            public void onFailure(Call<ApiResponse<Center>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Log.e(TAG, "API call failed", t);
                showError("Không thể kết nối đến server");
            }
        });
    }
    
    private void displayCenterDetails() {
        if (center == null) return;
        
        // Basic info
        tvCenterName.setText(center.getCenterName());
        tvAddress.setText(center.getAddress());
        tvPhone.setText(center.getPhoneNumber());
        
        // Rating (mock data - API không có)
        float rating = center.getRating() > 0 ? center.getRating() : 4.8f;
        int reviews = center.getTotalReviews() > 0 ? center.getTotalReviews() : 273;
        tvRating.setText(String.format("%.1f", rating));
        tvReviews.setText(reviews + " đánh giá");
        
        // Operating hours
        String hours = center.getOperatingHours();
        if (hours != null && !hours.isEmpty()) {
            tvOperatingHours.setText(hours);
        } else {
            tvOperatingHours.setText("08:00 - 19:00");
        }
    }
    
    private void showError(String message) {
        layoutError.setVisibility(View.VISIBLE);
        TextView tvError = layoutError.findViewById(R.id.tv_error_message);
        if (tvError != null) {
            tvError.setText(message);
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
    
    private void navigateToBooking() {
        Intent intent = new Intent(this, BookingStepperActivity.class);
        if (center != null) {
            intent.putExtra("center_id", center.getCenterId());
            intent.putExtra("center_name", center.getCenterName());
        }
        startActivity(intent);
    }
    
    private void openGoogleMaps() {
        if (center != null && center.getAddress() != null) {
            // Option 1: Open with address
            String uri = "geo:0,0?q=" + Uri.encode(center.getAddress());
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            intent.setPackage("com.google.android.apps.maps");
            
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                // Fallback: open in browser
                String mapsUrl = "https://www.google.com/maps/search/?api=1&query=" + Uri.encode(center.getAddress());
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(mapsUrl));
                startActivity(browserIntent);
            }
        } else {
            Toast.makeText(this, "Không có thông tin địa chỉ", Toast.LENGTH_SHORT).show();
        }
    }
}
