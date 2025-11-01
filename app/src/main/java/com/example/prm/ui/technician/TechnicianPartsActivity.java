package com.example.prm.ui.technician;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.prm.R;
import com.example.prm.models.Part;
import com.example.prm.models.PartsResponse;
import com.example.prm.network.ApiClient;
import com.example.prm.network.TechnicianApiService;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class TechnicianPartsActivity extends AppCompatActivity {
    
    private RecyclerView recyclerViewParts;
    private PartsAdapter adapter;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private SearchView searchView;
    private BottomNavigationView bottomNavigation;
    
    private TechnicianApiService apiService;
    private String token;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_technician_parts);
        
        // Initialize views
        recyclerViewParts = findViewById(R.id.recyclerViewParts);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        searchView = findViewById(R.id.searchView);
        bottomNavigation = findViewById(R.id.bottomNavigation);
        
        // Get token
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        token = "Bearer " + prefs.getString("token", "");
        
        // Setup API
        Retrofit retrofit = ApiClient.getClient();
        apiService = retrofit.create(TechnicianApiService.class);
        
        // Setup RecyclerView
        adapter = new PartsAdapter(part -> {
            // Navigate to part detail
            Intent intent = new Intent(TechnicianPartsActivity.this, PartDetailActivity.class);
            intent.putExtra("partId", part.getPartId());
            startActivity(intent);
        });
        recyclerViewParts.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewParts.setAdapter(adapter);
        
        // Setup search
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.filter(query);
                return true;
            }
            
            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filter(newText);
                return true;
            }
        });
        
        // Setup bottom navigation
        bottomNavigation.setSelectedItemId(R.id.tech_nav_parts);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.tech_nav_home) {
                startActivity(new Intent(this, TechnicianMainActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.tech_nav_parts) {
                return true; // Already here
            } else if (itemId == R.id.tech_nav_more) {
                Toast.makeText(this, "Chức năng đang phát triển", Toast.LENGTH_SHORT).show();
                return true;
            }
            return false;
        });
        
        // Load parts
        loadParts();
    }
    
    private void loadParts() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerViewParts.setVisibility(View.GONE);
        tvEmpty.setVisibility(View.GONE);
        
        apiService.getAllParts(token).enqueue(new Callback<PartsResponse>() {
            @Override
            public void onResponse(Call<PartsResponse> call, Response<PartsResponse> response) {
                progressBar.setVisibility(View.GONE);
                
                if (response.isSuccessful() && response.body() != null) {
                    PartsResponse partsResponse = response.body();
                    
                    if (partsResponse.getData() != null && !partsResponse.getData().isEmpty()) {
                        adapter.setParts(partsResponse.getData());
                        recyclerViewParts.setVisibility(View.VISIBLE);
                    } else {
                        tvEmpty.setVisibility(View.VISIBLE);
                        tvEmpty.setText("Không có phụ tùng nào");
                    }
                } else {
                    tvEmpty.setVisibility(View.VISIBLE);
                    tvEmpty.setText("Không thể tải danh sách phụ tùng");
                    Toast.makeText(TechnicianPartsActivity.this, 
                        "Lỗi: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<PartsResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                tvEmpty.setVisibility(View.VISIBLE);
                tvEmpty.setText("Lỗi kết nối");
                Toast.makeText(TechnicianPartsActivity.this, 
                    "Lỗi: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
