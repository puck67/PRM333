package com.example.prm.ui.admin.technicians;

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
import androidx.recyclerview.widget.GridLayoutManager;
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

public class TechniciansFragment extends Fragment {

    private RecyclerView rvTechnicians;
    private TechnicianAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private AdminApiService adminApiService;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_technicians, container, false);

        rvTechnicians = view.findViewById(R.id.rv_technicians);
        swipeRefresh = view.findViewById(R.id.swipe_refresh);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmpty = view.findViewById(R.id.tv_empty);

        rvTechnicians.setLayoutManager(new GridLayoutManager(getContext(), 2));
        adapter = new TechnicianAdapter(new ArrayList<>());
        rvTechnicians.setAdapter(adapter);

        SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", requireContext().MODE_PRIVATE);
        String token = prefs.getString("token", "");
        
        // Fallback to app_prefs if token empty
        if (token.isEmpty()) {
            SharedPreferences oldPrefs = requireActivity().getSharedPreferences("app_prefs", requireContext().MODE_PRIVATE);
            token = oldPrefs.getString("token", "");
        }
        
        adminApiService = RetrofitClient.getClient(token).create(AdminApiService.class);

        swipeRefresh.setOnRefreshListener(this::loadTechnicians);
        loadTechnicians();
        return view;
    }

    private void loadTechnicians() {
        showLoading(true);
        
        // Fix API call - centerId should be for filtering, using 0 or null for all centers
        Call<TechnicianListResponse> call = adminApiService.getTechnicians(0, 1, 50, null, null, null);
        
        call.enqueue(new Callback<TechnicianListResponse>() {
            @Override
            public void onResponse(@NonNull Call<TechnicianListResponse> call, @NonNull Response<TechnicianListResponse> response) {
                showLoading(false);
                swipeRefresh.setRefreshing(false);
                
                if (response.isSuccessful() && response.body() != null) {
                    TechnicianListResponse techResponse = response.body();
                    if (techResponse.isSuccess() && techResponse.getData() != null) {
                        List<TechnicianDetail> techs = techResponse.getData().getTechnicians();
                        adapter.updateTechnicians(techs);
                        tvEmpty.setVisibility(techs.isEmpty() ? View.VISIBLE : View.GONE);
                    } else {
                        tvEmpty.setVisibility(View.VISIBLE);
                        Toast.makeText(getContext(), "Không có dữ liệu technician", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    tvEmpty.setVisibility(View.VISIBLE);
                    Toast.makeText(getContext(), "Lỗi tải dữ liệu: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<TechnicianListResponse> call, @NonNull Throwable t) {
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
