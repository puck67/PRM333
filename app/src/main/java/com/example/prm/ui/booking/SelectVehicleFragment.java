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

import com.example.prm.databinding.FragmentSelectVehicleModernBinding;
import com.example.prm.models.Vehicle;
import com.example.prm.models.VehicleListResponse;
import com.example.prm.network.ApiClient;
import com.example.prm.network.VehicleApiService;
import com.example.prm.ui.adapter.VehicleSelectionAdapter;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SelectVehicleFragment extends Fragment {
    private static final String TAG = "SelectVehicleFragment";
    private FragmentSelectVehicleModernBinding binding;
    private VehicleSelectionAdapter adapter;
    private VehicleApiService apiService;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSelectVehicleModernBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        setupRecyclerView();
        loadVehicles();
    }

    private void setupRecyclerView() {
        adapter = new VehicleSelectionAdapter();
        binding.rvVehicles.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvVehicles.setAdapter(adapter);

        adapter.setOnVehicleClickListener(vehicle -> {
            if (getActivity() instanceof BookingStepperActivity) {
                ((BookingStepperActivity) getActivity()).setSelectedVehicle(vehicle);
                ((BookingStepperActivity) getActivity()).moveToNextStep();
            }
        });
    }

    private void loadVehicles() {
        BookingStepperActivity activity = (BookingStepperActivity) getActivity();
        if (activity == null) return;

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.rvVehicles.setVisibility(View.GONE);
        binding.layoutEmpty.setVisibility(View.GONE);

        apiService = ApiClient.getVehicleApiService();
        String token = "Bearer " + activity.getToken();

        apiService.getCustomerVehicles(token, null, 1, 50, "").enqueue(new Callback<VehicleListResponse>() {
            @Override
            public void onResponse(Call<VehicleListResponse> call, Response<VehicleListResponse> response) {
                binding.progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    VehicleListResponse.VehicleData data = response.body().getData();
                    if (data != null && data.getVehicles() != null && !data.getVehicles().isEmpty()) {
                        binding.rvVehicles.setVisibility(View.VISIBLE);
                        adapter.updateVehicles(data.getVehicles());
                        Log.d(TAG, "Loaded " + data.getVehicles().size() + " vehicles");
                    } else {
                        binding.layoutEmpty.setVisibility(View.VISIBLE);
                    }
                } else {
                    binding.layoutEmpty.setVisibility(View.VISIBLE);
                    Toast.makeText(getContext(), "Lỗi: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<VehicleListResponse> call, Throwable t) {
                binding.progressBar.setVisibility(View.GONE);
                binding.layoutEmpty.setVisibility(View.VISIBLE);
                Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Load vehicles failed", t);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
