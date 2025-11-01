package com.example.prm.ui.booking;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm.R;
import com.example.prm.models.BookingHistory;
import com.example.prm.models.BookingHistoryListResponse;
import com.example.prm.network.ApiClient;
import com.example.prm.network.BookingApiService;
import com.example.prm.ui.adapter.BookingHistoryAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookingHistoryActivity extends AppCompatActivity {
    private static final String TAG = "BookingHistoryActivity";

    private Toolbar toolbar;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private BookingHistoryAdapter adapter;
    private BookingApiService apiService;
    private SharedPreferences sharedPreferences;

    private List<BookingHistoryListResponse.BookingHistorySummary> bookings = new ArrayList<>();
    private int currentPage = 1;
    private int totalPages = 1;
    private boolean isLoading = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_history);

        initViews();
        setupToolbar();
        setupRecyclerView();
        initServices();
        loadBookingHistory();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        recyclerView = findViewById(R.id.recycler_view);
        progressBar = findViewById(R.id.progress_bar);
        tvEmpty = findViewById(R.id.tv_empty);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle("Lịch đã đặt");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupRecyclerView() {
        adapter = new BookingHistoryAdapter(this, bookings);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Pagination
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (layoutManager != null && !isLoading && currentPage < totalPages) {
                    int visibleItemCount = layoutManager.getChildCount();
                    int totalItemCount = layoutManager.getItemCount();
                    int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();

                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                            && firstVisibleItemPosition >= 0) {
                        loadMoreBookings();
                    }
                }
            }
        });
    }

    private void initServices() {
        apiService = ApiClient.getBookingApiService();
        sharedPreferences = getSharedPreferences("app_prefs", MODE_PRIVATE);
    }

    private void loadBookingHistory() {
        if (isLoading) return;
        isLoading = true;

        String token = sharedPreferences.getString("token", "");
        int customerId = sharedPreferences.getInt("customer_id", 0);

        if (token.isEmpty() || customerId == 0) {
            Toast.makeText(this, "Vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        Log.d(TAG, "Loading booking history for customer: " + customerId + ", page: " + currentPage);

        apiService.getBookingHistory("Bearer " + token, customerId, currentPage, 10, 
            null, "createdAt", "desc")
            .enqueue(new Callback<BookingHistoryListResponse>() {
                @Override
                public void onResponse(Call<BookingHistoryListResponse> call, 
                                     Response<BookingHistoryListResponse> response) {
                    isLoading = false;
                    progressBar.setVisibility(View.GONE);

                    if (response.isSuccessful() && response.body() != null) {
                        BookingHistoryListResponse apiResponse = response.body();
                        
                        List<BookingHistoryListResponse.BookingHistorySummary> newBookings = apiResponse.getBookings();
                        BookingHistoryListResponse.PaginationInfo paginationInfo = apiResponse.getPagination();
                        
                        Log.d(TAG, "Bookings null: " + (newBookings == null));
                        Log.d(TAG, "Pagination null: " + (paginationInfo == null));
                        
                        if (paginationInfo != null) {
                            totalPages = paginationInfo.getTotalPages();
                            Log.d(TAG, "Total pages: " + totalPages);
                            Log.d(TAG, "Current page: " + currentPage);
                            Log.d(TAG, "Total items: " + paginationInfo.getTotalItems());
                        }

                        if (newBookings != null && !newBookings.isEmpty()) {
                            bookings.addAll(newBookings);
                            adapter.notifyDataSetChanged();
                            Log.d(TAG, "Loaded " + newBookings.size() + " bookings");
                            Log.d(TAG, "Total bookings in list: " + bookings.size());
                        } else {
                            Log.d(TAG, "No bookings in response");
                        }

                        if (bookings.isEmpty()) {
                            tvEmpty.setVisibility(View.VISIBLE);
                            tvEmpty.setText("Bạn chưa có lịch đặt nào");
                        } else {
                            tvEmpty.setVisibility(View.GONE);
                        }
                    } else {
                        Toast.makeText(BookingHistoryActivity.this, 
                            "Lỗi: " + response.code(), Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "Failed to load bookings: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<BookingHistoryListResponse> call, Throwable t) {
                    isLoading = false;
                    progressBar.setVisibility(View.GONE);
                    String errorMsg = t.getMessage();
                    Toast.makeText(BookingHistoryActivity.this, 
                        "Lỗi kết nối" + (errorMsg != null ? ": " + errorMsg : ""), 
                        Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Network error", t);
                }
            });
    }

    private void loadMoreBookings() {
        currentPage++;
        loadBookingHistory();
    }
}
