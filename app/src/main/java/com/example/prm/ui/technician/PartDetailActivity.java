package com.example.prm.ui.technician;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.prm.R;
import com.example.prm.models.ApiResponse;
import com.example.prm.models.Part;
import com.example.prm.network.ApiClient;
import com.example.prm.network.TechnicianApiService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import java.text.NumberFormat;
import java.util.Locale;

public class PartDetailActivity extends AppCompatActivity {
    
    private ImageView ivPartImage;
    private TextView tvPartName;
    private TextView tvPartNumber;
    private TextView tvBrand;
    private TextView tvPrice;
    private TextView tvStock;
    private TextView tvRating;
    private LinearLayout layoutRating;
    private ProgressBar progressBar;
    private ImageButton btnBack;
    
    private TechnicianApiService apiService;
    private String token;
    private int partId;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_part_detail);
        
        // Get part ID
        partId = getIntent().getIntExtra("partId", 0);
        if (partId == 0) {
            Toast.makeText(this, "Không tìm thấy thông tin phụ tùng", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Initialize views
        ivPartImage = findViewById(R.id.ivPartImage);
        tvPartName = findViewById(R.id.tvPartName);
        tvPartNumber = findViewById(R.id.tvPartNumber);
        tvBrand = findViewById(R.id.tvBrand);
        tvPrice = findViewById(R.id.tvPrice);
        tvStock = findViewById(R.id.tvStock);
        tvRating = findViewById(R.id.tvRating);
        layoutRating = findViewById(R.id.layoutRating);
        progressBar = findViewById(R.id.progressBar);
        btnBack = findViewById(R.id.btnBack);
        
        btnBack.setOnClickListener(v -> finish());
        
        // Get token
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        token = "Bearer " + prefs.getString("token", "");
        
        // Setup API
        Retrofit retrofit = ApiClient.getClient();
        apiService = retrofit.create(TechnicianApiService.class);
        
        // Load part detail
        loadPartDetail();
    }
    
    private void loadPartDetail() {
        progressBar.setVisibility(View.VISIBLE);
        
        apiService.getPartById(token, partId).enqueue(new Callback<ApiResponse<Part>>() {
            @Override
            public void onResponse(Call<ApiResponse<Part>> call, Response<ApiResponse<Part>> response) {
                progressBar.setVisibility(View.GONE);
                
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    Part part = response.body().getData();
                    displayPartDetail(part);
                } else {
                    Toast.makeText(PartDetailActivity.this, 
                        "Không thể tải thông tin phụ tùng: " + response.code(), 
                        Toast.LENGTH_LONG).show();
                    finish();
                }
            }
            
            @Override
            public void onFailure(Call<ApiResponse<Part>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(PartDetailActivity.this, 
                    "Lỗi: " + t.getMessage(), Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }
    
    private void displayPartDetail(Part part) {
        tvPartName.setText(part.getPartName());
        tvPartNumber.setText(part.getPartNumber());
        tvBrand.setText(part.getBrand());
        
        // Format price
        NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
        tvPrice.setText(formatter.format(part.getPrice()) + " VNĐ");
        
        // Stock status
        if (part.isInStock()) {
            String stockText = "Còn hàng";
            if (part.getTotalStock() != null) {
                stockText += ": " + part.getTotalStock() + " sản phẩm";
            }
            tvStock.setText(stockText);
            tvStock.setBackgroundResource(android.R.color.transparent);
            tvStock.setBackgroundColor(0xFFDCFCE7); // Green background
            tvStock.setTextColor(0xFF16A34A); // Green text
        } else {
            tvStock.setText("Hết hàng");
            tvStock.setBackgroundResource(android.R.color.transparent);
            tvStock.setBackgroundColor(0xFFFEE2E2); // Red background
            tvStock.setTextColor(0xFFDC2626); // Red text
        }
        
        // Rating
        if (part.getRating() != null && part.getRating() > 0) {
            layoutRating.setVisibility(View.VISIBLE);
            tvRating.setText(String.format("%.1f / 5.0", part.getRating()));
        } else {
            layoutRating.setVisibility(View.GONE);
        }
        
        // TODO: Load image with Glide/Picasso if imageUrl available
        // For now, using default icon
    }
}
