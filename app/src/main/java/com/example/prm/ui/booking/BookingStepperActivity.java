package com.example.prm.ui.booking;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.example.prm.R;
import com.example.prm.databinding.ActivityBookingModernBinding;
import com.example.prm.models.*;

import java.util.ArrayList;
import java.util.List;

public class BookingStepperActivity extends AppCompatActivity {
    private ActivityBookingModernBinding binding;
    private ViewPager2 viewPager;
    private BookingPagerAdapter pagerAdapter;
    
    // Booking data để share giữa các fragments
    private Center selectedCenter;
    private Service selectedService;
    private TimeSlot selectedTimeSlot;
    private String selectedDate;
    private Vehicle selectedVehicle;
    
    private int customerId;
    private String token;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBookingModernBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        // Get user data from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        customerId = prefs.getInt("customer_id", 0);
        token = prefs.getString("token", "");
        
        setupViewPager();
        setupStepper();
        setupButtons();
    }
    
    private void setupViewPager() {
        viewPager = binding.viewPager;
        pagerAdapter = new BookingPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);
        viewPager.setUserInputEnabled(false); // Disable swipe, only navigate by buttons
        
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                updateStepperUI(position);
                updateButtonsVisibility(position);
            }
        });
    }
    
    private void setupStepper() {
        // Initialize stepper views
        updateStepperUI(0);
    }
    
    private void setupButtons() {
        binding.btnNextCard.setOnClickListener(v -> {
            int currentStep = viewPager.getCurrentItem();
            
            // Validate current step before moving
            if (validateStep(currentStep)) {
                if (currentStep < 4) {
                    viewPager.setCurrentItem(currentStep + 1, true);
                } else if (currentStep == 4) {
                    // Submit booking
                    confirmBooking();
                }
            }
        });
        
        // Back button in header
        binding.btnBack.setOnClickListener(v -> finish());
    }
    
    private void updateStepperUI(int currentStep) {
        // Update step backgrounds
        binding.step1Bg.setBackgroundResource(
            currentStep >= 0 ? R.drawable.bg_step_active_modern : R.drawable.bg_step_inactive_modern);
        binding.step2Bg.setBackgroundResource(
            currentStep >= 1 ? R.drawable.bg_step_active_modern : R.drawable.bg_step_inactive_modern);
        binding.step3Bg.setBackgroundResource(
            currentStep >= 2 ? R.drawable.bg_step_active_modern : R.drawable.bg_step_inactive_modern);
        binding.step4Bg.setBackgroundResource(
            currentStep >= 3 ? R.drawable.bg_step_active_modern : R.drawable.bg_step_inactive_modern);
        binding.step5Bg.setBackgroundResource(
            currentStep >= 4 ? R.drawable.bg_step_active_modern : R.drawable.bg_step_inactive_modern);
        
        // Update step labels
        binding.step1Label.setTextColor(getColor(currentStep >= 0 ? R.color.primary : R.color.muted));
        binding.step2Label.setTextColor(getColor(currentStep >= 1 ? R.color.primary : R.color.muted));
        binding.step3Label.setTextColor(getColor(currentStep >= 2 ? R.color.primary : R.color.muted));
        binding.step4Label.setTextColor(getColor(currentStep >= 3 ? R.color.primary : R.color.muted));
        binding.step5Label.setTextColor(getColor(currentStep >= 4 ? R.color.primary : R.color.muted));
        
        // Update progress line width
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int horizontalMargin = (int) (16 * getResources().getDisplayMetrics().density); // 16dp to px
        int totalMargin = horizontalMargin * 2; // left + right
        int availableWidth = screenWidth - totalMargin;
        int progressWidth = (int) (availableWidth * (currentStep + 1) / 5.0f);
        binding.progressLine.getLayoutParams().width = progressWidth;
        binding.progressLine.requestLayout();
        
        // Update section title and subtitle
        String[] titles = {"Chọn trung tâm sửa chữa", "Chọn dịch vụ", "Chọn ngày giờ", "Chọn xe", "Xem lại đặt lịch"};
        String[] subtitles = {"Chọn trung tâm gần bạn để đặt lịch", "Chọn dịch vụ phù hợp", "Chọn thời gian thuận tiện", "Chọn xe cần sửa chữa", "Kiểm tra lại thông tin"};
        binding.tvSectionTitle.setText(titles[currentStep]);
        binding.tvSectionSubtitle.setText(subtitles[currentStep]);
    }
    
    private void updateButtonsVisibility(int currentStep) {
        // Update next button text
        if (currentStep == 4) {
            binding.btnNextText.setText("Xác nhận");
        } else {
            binding.btnNextText.setText("Tiếp theo");
        }
        
        // Enable/disable button based on selection
        boolean hasSelection = false;
        switch (currentStep) {
            case 0: hasSelection = selectedCenter != null; break;
            case 1: hasSelection = selectedService != null; break;
            case 2: hasSelection = selectedTimeSlot != null && selectedDate != null; break;
            case 3: hasSelection = selectedVehicle != null; break;
            case 4: hasSelection = true; break;
        }
        binding.btnNextCard.setEnabled(hasSelection);
        binding.btnNextCard.setAlpha(hasSelection ? 1.0f : 0.5f);
    }
    
    private boolean validateStep(int step) {
        switch (step) {
            case 0: // Select Center
                if (selectedCenter == null) {
                    android.widget.Toast.makeText(this, "Vui lòng chọn trung tâm", android.widget.Toast.LENGTH_SHORT).show();
                    return false;
                }
                return true;
                
            case 1: // Select Service
                if (selectedService == null) {
                    android.widget.Toast.makeText(this, "Vui lòng chọn dịch vụ", android.widget.Toast.LENGTH_SHORT).show();
                    return false;
                }
                return true;
                
            case 2: // Select Time Slot
                if (selectedDate == null || selectedTimeSlot == null) {
                    android.widget.Toast.makeText(this, "Vui lòng chọn ngày và giờ", android.widget.Toast.LENGTH_SHORT).show();
                    return false;
                }
                return true;
                
            case 3: // Select Vehicle
                if (selectedVehicle == null) {
                    android.widget.Toast.makeText(this, "Vui lòng chọn xe", android.widget.Toast.LENGTH_SHORT).show();
                    return false;
                }
                return true;
                
            case 4: // Preview & Confirm
                // Final confirmation
                confirmBooking();
                return false; // Don't move forward, stay on preview
                
            default:
                return true;
        }
    }
    
    private void confirmBooking() {
        // Create booking request and navigate to confirmation
        // This will be implemented in the preview fragment
        Fragment currentFragment = getSupportFragmentManager().findFragmentByTag("f" + viewPager.getCurrentItem());
        if (currentFragment instanceof BookingPreviewFragment) {
            ((BookingPreviewFragment) currentFragment).submitBooking();
        }
    }
    
    // Getters and Setters for shared data
    public Center getSelectedCenter() { return selectedCenter; }
    public void setSelectedCenter(Center center) { this.selectedCenter = center; }
    
    public Service getSelectedService() { return selectedService; }
    public void setSelectedService(Service service) { this.selectedService = service; }
    
    public TimeSlot getSelectedTimeSlot() { return selectedTimeSlot; }
    public void setSelectedTimeSlot(TimeSlot timeSlot) { this.selectedTimeSlot = timeSlot; }
    
    public String getSelectedDate() { return selectedDate; }
    public void setSelectedDate(String date) { this.selectedDate = date; }
    
    public Vehicle getSelectedVehicle() { return selectedVehicle; }
    public void setSelectedVehicle(Vehicle vehicle) { this.selectedVehicle = vehicle; }
    
    public int getCustomerId() { return customerId; }
    public String getToken() { return token; }
    
    public void moveToNextStep() {
        int currentStep = viewPager.getCurrentItem();
        if (currentStep < 4) {
            viewPager.setCurrentItem(currentStep + 1, true);
        }
    }
    
    // ViewPager Adapter
    private class BookingPagerAdapter extends FragmentStateAdapter {
        public BookingPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
            super(fragmentActivity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0:
                    return new SelectCenterFragment();
                case 1:
                    return new SelectServiceFragment();
                case 2:
                    return new SelectTimeSlotFragment();
                case 3:
                    return new SelectVehicleFragment();
                case 4:
                    return new BookingPreviewFragment();
                default:
                    return new SelectCenterFragment();
            }
        }

        @Override
        public int getItemCount() {
            return 5; // 5 steps
        }
    }
}
