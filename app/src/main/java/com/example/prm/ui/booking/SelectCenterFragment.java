package com.example.prm.ui.booking;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.prm.databinding.FragmentSelectCenterModernBinding;
import com.example.prm.models.Center;
import com.example.prm.models.CenterListResponse;
import com.example.prm.network.ApiClient;
import com.example.prm.network.CenterApiService;
import com.example.prm.ui.adapter.CenterModernAdapter;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SelectCenterFragment extends Fragment {
    private static final String TAG = "SelectCenterFragment";
    private FragmentSelectCenterModernBinding binding;
    private CenterModernAdapter adapter;
    private CenterApiService apiService;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSelectCenterModernBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        setupRecyclerView();
        setupRetryButton();
        loadCenters();
    }
    
    private void setupRetryButton() {
        binding.btnRetry.setOnClickListener(v -> loadCenters());
    }

    private void setupRecyclerView() {
        adapter = new CenterModernAdapter(center -> {
            if (getActivity() instanceof BookingStepperActivity) {
                BookingStepperActivity activity = (BookingStepperActivity) getActivity();
                activity.setSelectedCenter(center);
                adapter.setSelectedCenter(center);
                
                // Auto navigate to next step after short delay
                binding.rvCenters.postDelayed(() -> {
                    if (getActivity() != null && !getActivity().isFinishing()) {
                        activity.moveToNextStep();
                    }
                }, 300);
            }
        });
        binding.rvCenters.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvCenters.setAdapter(adapter);
    }

    private void loadCenters() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.rvCenters.setVisibility(View.GONE);
        binding.layoutEmpty.setVisibility(View.GONE);

        apiService = ApiClient.getCenterApiService();
        apiService.getActiveCenters(1, 50, null, null).enqueue(new Callback<CenterListResponse>() {
            @Override
            public void onResponse(Call<CenterListResponse> call, Response<CenterListResponse> response) {
                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    CenterListResponse.CenterData data = response.body().getData();
                    if (data != null && data.getItems() != null && !data.getItems().isEmpty()) {
                        binding.rvCenters.setVisibility(View.VISIBLE);
                        adapter.setCenters(data.getItems());
                        Log.d(TAG, "Loaded " + data.getItems().size() + " centers");
                    } else {
                        binding.layoutEmpty.setVisibility(View.VISIBLE);
                    }
                } else {
                    binding.layoutEmpty.setVisibility(View.VISIBLE);
                    Toast.makeText(getContext(), "Lỗi: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<CenterListResponse> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Load centers failed", t);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
