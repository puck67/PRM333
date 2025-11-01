package com.example.prm.ui.admin.bookings;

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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.prm.R;
import com.example.prm.models.admin.BookingDetail;
import com.example.prm.network.AdminApiService;
import com.example.prm.network.RetrofitClient;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class BookingsFragment extends Fragment {

    private RecyclerView rvBookings;
    private BookingsAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private ChipGroup chipGroupStatus;
    private AdminApiService adminApiService;
    private String currentStatus = "ALL";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_bookings, container, false);

        rvBookings = view.findViewById(R.id.rv_bookings);
        swipeRefresh = view.findViewById(R.id.swipe_refresh);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmpty = view.findViewById(R.id.tv_empty);
        chipGroupStatus = view.findViewById(R.id.chip_group_status);

        rvBookings.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new BookingsAdapter(getMockBookings());
        adapter.setOnBookingClickListener(booking -> {
            Toast.makeText(getContext(), "Booking: " + booking.getBookingCode(), Toast.LENGTH_SHORT).show();
        });
        rvBookings.setAdapter(adapter);

        SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", requireContext().MODE_PRIVATE);
        String token = prefs.getString("token", "");
        
        if (token.isEmpty()) {
            SharedPreferences oldPrefs = requireActivity().getSharedPreferences("app_prefs", requireContext().MODE_PRIVATE);
            token = oldPrefs.getString("token", "");
        }
        
        adminApiService = RetrofitClient.getClient(token).create(AdminApiService.class);

        setupStatusChips();
        swipeRefresh.setOnRefreshListener(() -> {
            loadBookings();
            swipeRefresh.setRefreshing(false);
        });

        loadBookings();
        return view;
    }

    private void setupStatusChips() {
        chipGroupStatus.setOnCheckedChangeListener((group, checkedId) -> {
            Chip chip = group.findViewById(checkedId);
            if (chip != null) {
                currentStatus = chip.getText().toString().toUpperCase();
                loadBookings();
            }
        });
    }

    private void loadBookings() {
        // Mock data - replace with API call when available
        List<BookingDetail> bookings = getMockBookings();
        if (!currentStatus.equals("ALL")) {
            List<BookingDetail> filtered = new ArrayList<>();
            for (BookingDetail booking : bookings) {
                if (booking.getStatus().equalsIgnoreCase(currentStatus)) {
                    filtered.add(booking);
                }
            }
            bookings = filtered;
        }
        adapter.updateBookings(bookings);
        tvEmpty.setVisibility(bookings.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private List<BookingDetail> getMockBookings() {
        List<BookingDetail> bookings = new ArrayList<>();
        bookings.add(new BookingDetail("BK0001", "Nguyễn Văn A", "Honda SH 150i", 
            "Bảo dưỡng cấp nhỏ", "Chi nhánh Q1", new Date(), "PENDING"));
        bookings.add(new BookingDetail("BK0002", "Trần Thị B", "VinFast Feliz", 
            "Thay pin", "Chi nhánh Q7", new Date(), "CONFIRMED"));
        bookings.add(new BookingDetail("BK0003", "Lê Văn C", "Yamaha Janus", 
            "Sửa chữa phanh", "Chi nhánh Q12", new Date(), "IN_PROGRESS"));
        bookings.add(new BookingDetail("BK0004", "Phạm Thị D", "Honda Vision", 
            "Bảo dưỡng cấp trung", "Chi nhánh Q1", new Date(), "COMPLETED"));
        bookings.add(new BookingDetail("BK0005", "Hoàng Văn E", "VinFast Klara", 
            "Kiểm tra tổng quát", "Chi nhánh Q7", new Date(), "CANCELLED"));
        return bookings;
    }
}
