package com.example.prm.ui.booking;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.prm.databinding.FragmentBookingReviewModernBinding;
import com.example.prm.models.*;
import com.example.prm.network.ApiClient;
import com.example.prm.network.BookingApiService;
import com.example.prm.ui.home.HomeActivity;

import java.text.NumberFormat;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookingPreviewFragment extends Fragment {
    private static final String TAG = "BookingPreviewFragment";
    private FragmentBookingReviewModernBinding binding;
    private BookingApiService apiService;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBookingReviewModernBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        displayBookingPreview();
    }

    private void displayBookingPreview() {
        BookingStepperActivity activity = (BookingStepperActivity) getActivity();
        if (activity == null) return;

        Center center = activity.getSelectedCenter();
        Service service = activity.getSelectedService();
        String date = activity.getSelectedDate();
        TimeSlot timeSlot = activity.getSelectedTimeSlot();
        Vehicle vehicle = activity.getSelectedVehicle();

        if (center != null) {
            binding.tvCenterName.setText(center.getCenterName());
            binding.tvCenterAddress.setText(center.getAddress());
        }

        if (service != null) {
            binding.tvServiceName.setText(service.getServiceName());
            NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
            binding.tvServicePrice.setText(formatter.format(service.getBasePrice()));
        }

        if (date != null && timeSlot != null) {
            binding.tvBookingDate.setText(date);
            binding.tvBookingTime.setText(timeSlot.getDisplayTime());
        }

        if (vehicle != null) {
            binding.tvVehicleInfo.setText(vehicle.getLicensePlate() + " (VIN: " + vehicle.getVin() + ")");
        }
    }

    public void submitBooking() {
        BookingStepperActivity activity = (BookingStepperActivity) getActivity();
        if (activity == null) return;

        Center center = activity.getSelectedCenter();
        Service service = activity.getSelectedService();
        String date = activity.getSelectedDate();
        TimeSlot timeSlot = activity.getSelectedTimeSlot();
        Vehicle vehicle = activity.getSelectedVehicle();

        // Validate all data
        if (center == null || service == null || date == null || timeSlot == null || vehicle == null) {
            Toast.makeText(getContext(), "Thiếu thông tin đặt lịch", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Create request - Backend sẽ tự động phân công technician dựa trên workload
        CreateBookingRequest request = new CreateBookingRequest();
        request.setCustomerId(activity.getCustomerId());
        request.setVehicleId(vehicle.getVehicleId());
        request.setCenterId(center.getCenterId());
        request.setBookingDate(date);
        request.setSlotId(timeSlot.getSlotId()); // Chỉ gửi slotId, backend auto-assign tech
        request.setServiceId(service.getServiceId());
        request.setSpecialRequests("");

        // Call API
        apiService = ApiClient.getBookingApiService();
        String token = "Bearer " + activity.getToken();

        Log.d(TAG, "Submitting booking: " + request.toString());

        apiService.createBooking(token, request).enqueue(new Callback<BookingResponse>() {
            @Override
            public void onResponse(Call<BookingResponse> call, Response<BookingResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BookingResponse bookingResponse = response.body();
                    if (bookingResponse.isSuccess()) {
                        Log.d(TAG, "Booking created: " + bookingResponse.getData().getBookingId());
                        
                        // Navigate to success screen
                        BookingStepperActivity activity = (BookingStepperActivity) getActivity();
                        Intent intent = new Intent(getContext(), BookingSuccessActivity.class);
                        intent.putExtra("bookingId", bookingResponse.getData().getBookingId());
                        intent.putExtra("bookingDate", activity.getSelectedDate() + " " + activity.getSelectedTimeSlot().getSlotTime());
                        intent.putExtra("centerName", activity.getSelectedCenter().getCenterName());
                        intent.putExtra("serviceName", activity.getSelectedService().getServiceName());
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        if (getActivity() != null) {
                            getActivity().finish();
                        }
                    } else {
                        Toast.makeText(getContext(), "Lỗi: " + bookingResponse.getMessage(), Toast.LENGTH_LONG).show();
                    }
                } else {
                    String errorMsg = "Lỗi: " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            errorMsg += " - " + response.errorBody().string();
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error reading error body", e);
                    }
                    Toast.makeText(getContext(), errorMsg, Toast.LENGTH_LONG).show();
                    Log.e(TAG, "Booking failed: " + errorMsg);
                }
            }

            @Override
            public void onFailure(Call<BookingResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_LONG).show();
                Log.e(TAG, "Booking request failed", t);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
