package com.example.prm.ui.admin.reports;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.prm.R;
import com.example.prm.models.admin.*;
import com.example.prm.network.AdminApiService;
import com.example.prm.network.RetrofitClient;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReportsFragment extends Fragment {

    private TextView tvTotalRevenue, tvTotalOrders;
    private LineChart revenueChart;
    private AdminApiService adminApiService;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_reports, container, false);

        tvTotalRevenue = view.findViewById(R.id.tv_total_revenue);
        tvTotalOrders = view.findViewById(R.id.tv_total_orders);
        revenueChart = view.findViewById(R.id.revenue_chart);

        SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", requireContext().MODE_PRIVATE);
        String token = prefs.getString("token", "");
        adminApiService = RetrofitClient.getClient(token).create(AdminApiService.class);

        setupChart();
        loadRevenue();
        return view;
    }

    private void setupChart() {
        revenueChart.getDescription().setEnabled(false);
        revenueChart.setTouchEnabled(true);
        revenueChart.setDragEnabled(true);
        revenueChart.setScaleEnabled(true);
        revenueChart.setPinchZoom(true);
        revenueChart.getXAxis().setTextColor(Color.parseColor("#5F6368"));
        revenueChart.getAxisLeft().setTextColor(Color.parseColor("#5F6368"));
        revenueChart.getAxisRight().setEnabled(false);
        revenueChart.getLegend().setTextColor(Color.parseColor("#202124"));
    }

    private void loadRevenue() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Calendar cal = Calendar.getInstance();
        String toDate = sdf.format(cal.getTime());
        cal.add(Calendar.DAY_OF_MONTH, -7);
        String fromDate = sdf.format(cal.getTime());

        Call<ApiResponse<RevenueAggregateResponse>> call = adminApiService.getRevenueAggregate(
                fromDate, toDate, "payments", "date", null);
        
        call.enqueue(new Callback<ApiResponse<RevenueAggregateResponse>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<RevenueAggregateResponse>> call, 
                                 @NonNull Response<ApiResponse<RevenueAggregateResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    RevenueAggregateResponse data = response.body().getData();
                    if (data.getSummary() != null) {
                        tvTotalRevenue.setText(String.format("%,.0fđ", data.getSummary().getTotalRevenue()));
                        tvTotalOrders.setText(String.valueOf(data.getSummary().getCount()));
                    }
                    
                    if (data.getSeries() != null) {
                        updateChart(data.getSeries());
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<RevenueAggregateResponse>> call, @NonNull Throwable t) {
                Toast.makeText(getContext(), "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateChart(List<RevenueAggregateResponse.Series> series) {
        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < series.size(); i++) {
            entries.add(new Entry(i, (float) series.get(i).getRevenue()));
        }

        LineDataSet dataSet = new LineDataSet(entries, "Doanh thu 7 ngày");
        dataSet.setColor(Color.parseColor("#1A73E8"));
        dataSet.setValueTextColor(Color.parseColor("#202124"));
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);
        dataSet.setCircleColor(Color.parseColor("#1A73E8"));

        LineData lineData = new LineData(dataSet);
        revenueChart.setData(lineData);
        revenueChart.invalidate();
    }
}
