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

import com.example.prm.databinding.FragmentSelectServiceModernBinding;
import com.example.prm.models.Service;
import com.example.prm.models.ServiceListResponse;
import com.example.prm.network.ApiClient;
import com.example.prm.network.ServiceApiService;
import com.example.prm.ui.adapter.ServiceBookingAdapter;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SelectServiceFragment extends Fragment {
    private static final String TAG = "SelectServiceFragment";
    private FragmentSelectServiceModernBinding binding;
    private ServiceBookingAdapter adapter;
    private ServiceApiService apiService;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSelectServiceModernBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        setupRecyclerView();
        setupRetryButton();
        loadServices();
    }
    
    private void setupRetryButton() {
        binding.btnRetry.setOnClickListener(v -> loadServices());
    }

    private void setupRecyclerView() {
        adapter = new ServiceBookingAdapter();
        binding.rvServices.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvServices.setAdapter(adapter);

        adapter.setOnServiceClickListener(service -> {
            if (getActivity() instanceof BookingStepperActivity) {
                ((BookingStepperActivity) getActivity()).setSelectedService(service);
                ((BookingStepperActivity) getActivity()).moveToNextStep();
            }
        });
    }

    private void loadServices() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.rvServices.setVisibility(View.GONE);
        binding.layoutEmpty.setVisibility(View.GONE);

        apiService = ApiClient.getServiceApiService();
        apiService.getActiveServices(1, 50, null, null).enqueue(new Callback<ServiceListResponse>() {
            @Override
            public void onResponse(Call<ServiceListResponse> call, Response<ServiceListResponse> response) {
                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    ServiceListResponse.ServiceData data = response.body().getData();
                    if (data != null && data.getItems() != null && !data.getItems().isEmpty()) {
                        binding.rvServices.setVisibility(View.VISIBLE);
                        adapter.updateServices(data.getItems());
                        Log.d(TAG, "Loaded " + data.getItems().size() + " services");
                    } else {
                        binding.layoutEmpty.setVisibility(View.VISIBLE);
                    }
                } else {
                    binding.layoutEmpty.setVisibility(View.VISIBLE);
                    Toast.makeText(getContext(), "Lỗi: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ServiceListResponse> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                binding.layoutEmpty.setVisibility(View.VISIBLE);
                Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Load services failed", t);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
