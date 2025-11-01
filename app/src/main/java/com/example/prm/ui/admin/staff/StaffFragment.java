package com.example.prm.ui.admin.staff;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.prm.R;
import com.example.prm.models.admin.*;
import com.example.prm.network.AdminApiService;
import com.example.prm.network.RetrofitClient;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StaffFragment extends Fragment {

    private RecyclerView rvStaff;
    private StaffAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private EditText etSearch;
    private FloatingActionButton fabAdd;
    
    private AdminApiService adminApiService;
    private String searchQuery = "";
    private int currentPage = 1;
    private static final int PAGE_SIZE = 20;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_staff, container, false);

        rvStaff = view.findViewById(R.id.rv_staff);
        swipeRefresh = view.findViewById(R.id.swipe_refresh);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmpty = view.findViewById(R.id.tv_empty);
        etSearch = view.findViewById(R.id.et_search);
        fabAdd = view.findViewById(R.id.fab_add);

        rvStaff.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new StaffAdapter(new ArrayList<>());
        adapter.setOnStaffClickListener(staff -> {
            Intent intent = new Intent(getContext(), StaffDetailActivity.class);
            intent.putExtra("staff", staff);
            startActivity(intent);
        });
        rvStaff.setAdapter(adapter);

        SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", requireContext().MODE_PRIVATE);
        String token = prefs.getString("token", "");
        adminApiService = RetrofitClient.getClient(token).create(AdminApiService.class);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString();
                loadStaff();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        swipeRefresh.setOnRefreshListener(this::loadStaff);
        fabAdd.setOnClickListener(v -> Toast.makeText(getContext(), "Add Staff", Toast.LENGTH_SHORT).show());

        loadStaff();
        return view;
    }

    private void loadStaff() {
        showLoading(true);
        
        Call<StaffListResponse> call = adminApiService.getStaff(null, currentPage, PAGE_SIZE, 
                searchQuery.isEmpty() ? null : searchQuery, null, true);
        
        call.enqueue(new Callback<StaffListResponse>() {
            @Override
            public void onResponse(@NonNull Call<StaffListResponse> call, @NonNull Response<StaffListResponse> response) {
                showLoading(false);
                swipeRefresh.setRefreshing(false);
                
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    List<StaffDetail> staff = response.body().getData().getStaff();
                    adapter.updateStaff(staff);
                    tvEmpty.setVisibility(staff.isEmpty() ? View.VISIBLE : View.GONE);
                    rvStaff.setVisibility(staff.isEmpty() ? View.GONE : View.VISIBLE);
                } else {
                    Toast.makeText(getContext(), "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<StaffListResponse> call, @NonNull Throwable t) {
                showLoading(false);
                swipeRefresh.setRefreshing(false);
                Toast.makeText(getContext(), "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        rvStaff.setVisibility(show ? View.GONE : View.VISIBLE);
    }
}
