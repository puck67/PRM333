package com.example.prm.ui.admin.services;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ServicesFragment extends Fragment {

    private RecyclerView rvServices;
    private ServiceAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private AdminApiService adminApiService;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_services, container, false);

        rvServices = view.findViewById(R.id.rv_services);
        swipeRefresh = view.findViewById(R.id.swipe_refresh);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmpty = view.findViewById(R.id.tv_empty);

        rvServices.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ServiceAdapter(new ArrayList<>());
        adapter.setOnServiceClickListener(service -> {
            Intent intent = new Intent(getContext(), ServiceDetailActivity.class);
            intent.putExtra("service", service);
            startActivity(intent);
        });
        rvServices.setAdapter(adapter);

        SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", requireContext().MODE_PRIVATE);
        String token = prefs.getString("token", "");
        adminApiService = RetrofitClient.getClient(token).create(AdminApiService.class);

        swipeRefresh.setOnRefreshListener(this::loadServices);
        loadServices();
        return view;
    }

    private void loadServices() {
        showLoading(true);
        
        Call<ServiceListResponse> call = adminApiService.getServices(1, 50, null, null);
        
        call.enqueue(new Callback<ServiceListResponse>() {
            @Override
            public void onResponse(@NonNull Call<ServiceListResponse> call, @NonNull Response<ServiceListResponse> response) {
                showLoading(false);
                swipeRefresh.setRefreshing(false);
                
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    List<ServiceDetail> services = response.body().getData().getServices();
                    adapter.updateServices(services);
                    tvEmpty.setVisibility(services.isEmpty() ? View.VISIBLE : View.GONE);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ServiceListResponse> call, @NonNull Throwable t) {
                showLoading(false);
                swipeRefresh.setRefreshing(false);
                Toast.makeText(getContext(), "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }
}
