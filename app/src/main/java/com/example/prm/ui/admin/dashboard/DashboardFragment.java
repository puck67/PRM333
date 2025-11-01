package com.example.prm.ui.admin.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.prm.R;

public class DashboardFragment extends Fragment {

    private TextView tvRevenueToday;
    private TextView tvTotalUsers;
    private TextView tvTotalCenters;
    private TextView tvTotalBookings;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_dashboard, container, false);

        // Initialize views
        tvRevenueToday = view.findViewById(R.id.tv_revenue_today);
        tvTotalUsers = view.findViewById(R.id.tv_total_users);
        tvTotalCenters = view.findViewById(R.id.tv_total_centers);
        tvTotalBookings = view.findViewById(R.id.tv_total_bookings);

        // Load data
        loadDashboardData();

        return view;
    }

    private void loadDashboardData() {
        // TODO: Load data from API
        // For now, show mock data
        if (tvRevenueToday != null) {
            tvRevenueToday.setText("25,000,000đ");
        }
        if (tvTotalUsers != null) {
            tvTotalUsers.setText("150");
        }
        if (tvTotalCenters != null) {
            tvTotalCenters.setText("5");
        }
        if (tvTotalBookings != null) {
            tvTotalBookings.setText("48");
        }
    }
}
