package com.example.prm.ui.booking;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.prm.databinding.FragmentSelectDatetimeModernBinding;
import com.example.prm.models.AvailabilityResponse;
import com.example.prm.models.Center;
import com.example.prm.models.Service;
import com.example.prm.models.TimeSlot;
import com.example.prm.network.ApiClient;
import com.example.prm.network.BookingApiService;
import com.example.prm.ui.adapter.TimeSlotAdapter;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SelectTimeSlotFragment extends Fragment {
    private static final String TAG = "SelectTimeSlotFragment";
    private FragmentSelectDatetimeModernBinding binding;
    private TimeSlotAdapter adapter;
    private BookingApiService apiService;
    
    private String selectedDate;
    private Calendar calendar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSelectDatetimeModernBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        calendar = Calendar.getInstance();
        setupDatePicker();
        setupRecyclerView();
        
        // Set today as default
        updateSelectedDate();
        loadTimeSlots();
    }

    private void setupDatePicker() {
        binding.btnPickDate.setOnClickListener(v -> showDatePicker());
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            requireContext(),
            (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateSelectedDate();
                loadTimeSlots();
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        // Set min date to today
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void updateSelectedDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        selectedDate = sdf.format(calendar.getTime());
        
        SimpleDateFormat displaySdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        binding.tvSelectedDate.setText(displaySdf.format(calendar.getTime()));
        
        // Update adapter với ngày đã chọn
        if (adapter != null) {
            adapter.setSelectedDate(selectedDate);
        }
    }

    private void setupRecyclerView() {
        adapter = new TimeSlotAdapter();
        binding.rvTimeSlots.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.rvTimeSlots.setAdapter(adapter);

        adapter.setOnTimeSlotClickListener(timeSlot -> {
            if (getActivity() instanceof BookingStepperActivity) {
                ((BookingStepperActivity) getActivity()).setSelectedDate(selectedDate);
                ((BookingStepperActivity) getActivity()).setSelectedTimeSlot(timeSlot);
                ((BookingStepperActivity) getActivity()).moveToNextStep();
            }
        });
    }

    private void loadTimeSlots() {
        BookingStepperActivity activity = (BookingStepperActivity) getActivity();
        if (activity == null) return;

        Center center = activity.getSelectedCenter();
        Service service = activity.getSelectedService();

        if (center == null || service == null) {
            Toast.makeText(getContext(), "Lỗi: Thiếu thông tin trung tâm hoặc dịch vụ", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.rvTimeSlots.setVisibility(View.GONE);
        binding.layoutEmpty.setVisibility(View.GONE);

        apiService = ApiClient.getBookingApiService();
        String token = "Bearer " + activity.getToken();
        String serviceIds = String.valueOf(service.getServiceId());

        apiService.getAvailability(token, center.getCenterId(), selectedDate, serviceIds)
            .enqueue(new Callback<AvailabilityResponse>() {
                @Override
                public void onResponse(Call<AvailabilityResponse> call, Response<AvailabilityResponse> response) {
                    binding.progressBar.setVisibility(View.GONE);

                    Log.d(TAG, "Response code: " + response.code());
                    Log.d(TAG, "Response successful: " + response.isSuccessful());
                    Log.d(TAG, "Response body null: " + (response.body() == null));

                    if (response.isSuccessful() && response.body() != null) {
                        AvailabilityResponse.AvailabilityData data = response.body().getData();
                        Log.d(TAG, "Data null: " + (data == null));
                        
                        if (data != null) {
                            Log.d(TAG, "Slots null: " + (data.getSlots() == null));
                            if (data.getSlots() != null) {
                                Log.d(TAG, "Slots size: " + data.getSlots().size());
                            }
                        }
                        
                        if (data != null && data.getSlots() != null && !data.getSlots().isEmpty()) {
                            binding.rvTimeSlots.setVisibility(View.VISIBLE);
                            
                            // Log each slot's availability
                            for (int i = 0; i < data.getSlots().size(); i++) {
                                TimeSlot slot = data.getSlots().get(i);
                                Log.d(TAG, "Slot " + i + ": " + slot.getSlotTime() + 
                                    " - Available: " + slot.isAvailable() + 
                                    " - Count: " + slot.getAvailableTechniciansCount() + 
                                    " - Total: " + slot.getTotalTechnicians() + 
                                    " - Display: " + slot.getAvailabilityDisplay());
                            }
                            
                            adapter.updateTimeSlots(data.getSlots());
                            Log.d(TAG, "Loaded " + data.getSlots().size() + " time slots");
                        } else {
                            binding.layoutEmpty.setVisibility(View.VISIBLE);
                            Log.d(TAG, "No slots available - showing empty state");
                        }
                    } else {
                        binding.layoutEmpty.setVisibility(View.VISIBLE);
                        Toast.makeText(getContext(), "Lỗi: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<AvailabilityResponse> call, Throwable t) {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.layoutEmpty.setVisibility(View.VISIBLE);
                    Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Load time slots failed", t);
                }
            });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
