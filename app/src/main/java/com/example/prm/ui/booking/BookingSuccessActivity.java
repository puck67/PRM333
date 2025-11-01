package com.example.prm.ui.booking;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.prm.R;
import com.example.prm.ui.home.HomeActivity;

public class BookingSuccessActivity extends AppCompatActivity {

    private TextView tvBookingId;
    private TextView tvBookingDate;
    private TextView tvCenterName;
    private TextView tvServiceName;
    private Button btnBackToHome;
    private Button btnViewBookings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_success);

        initViews();
        displayBookingInfo();
        setupClickListeners();
    }

    private void initViews() {
        tvBookingId = findViewById(R.id.tv_booking_id);
        tvBookingDate = findViewById(R.id.tv_booking_date);
        tvCenterName = findViewById(R.id.tv_center_name);
        tvServiceName = findViewById(R.id.tv_service_name);
        btnBackToHome = findViewById(R.id.btn_back_to_home);
        btnViewBookings = findViewById(R.id.btn_view_bookings);
    }

    private void displayBookingInfo() {
        // Get data from Intent
        Intent intent = getIntent();
        int bookingId = intent.getIntExtra("bookingId", 0);
        String bookingDate = intent.getStringExtra("bookingDate");
        String centerName = intent.getStringExtra("centerName");
        String serviceName = intent.getStringExtra("serviceName");

        tvBookingId.setText("Mã đặt lịch: #" + bookingId);
        tvBookingDate.setText(bookingDate != null ? bookingDate : "");
        tvCenterName.setText(centerName != null ? centerName : "");
        tvServiceName.setText(serviceName != null ? serviceName : "");
    }

    private void setupClickListeners() {
        btnBackToHome.setOnClickListener(v -> {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        btnViewBookings.setOnClickListener(v -> {
            Intent intent = new Intent(this, BookingHistoryActivity.class);
            startActivity(intent);
            finish();
        });
    }

    @Override
    public void onBackPressed() {
        // Prevent going back to booking flow
        Intent intent = new Intent(this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
