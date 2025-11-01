package com.example.prm.ui.admin.orders;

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
import com.example.prm.models.admin.OrderDetail;
import com.example.prm.network.AdminApiService;
import com.example.prm.network.RetrofitClient;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class OrdersFragment extends Fragment {

    private RecyclerView rvOrders;
    private OrdersAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private AdminApiService adminApiService;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_orders, container, false);

        rvOrders = view.findViewById(R.id.rv_orders);
        swipeRefresh = view.findViewById(R.id.swipe_refresh);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmpty = view.findViewById(R.id.tv_empty);

        rvOrders.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new OrdersAdapter(getMockOrders());
        adapter.setOnOrderClickListener(order -> {
            Toast.makeText(getContext(), "Order: " + order.getOrderCode(), Toast.LENGTH_SHORT).show();
        });
        rvOrders.setAdapter(adapter);

        SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", requireContext().MODE_PRIVATE);
        String token = prefs.getString("token", "");
        
        if (token.isEmpty()) {
            SharedPreferences oldPrefs = requireActivity().getSharedPreferences("app_prefs", requireContext().MODE_PRIVATE);
            token = oldPrefs.getString("token", "");
        }
        
        adminApiService = RetrofitClient.getClient(token).create(AdminApiService.class);

        swipeRefresh.setOnRefreshListener(() -> {
            loadOrders();
            swipeRefresh.setRefreshing(false);
        });

        loadOrders();
        return view;
    }

    private void loadOrders() {
        List<OrderDetail> orders = getMockOrders();
        adapter.updateOrders(orders);
        tvEmpty.setVisibility(orders.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private List<OrderDetail> getMockOrders() {
        List<OrderDetail> orders = new ArrayList<>();
        orders.add(new OrderDetail("ORD001", "Nguyễn Văn A", 45000000, new Date(), "PAID", "Pin Lithium 72V x1"));
        orders.add(new OrderDetail("ORD002", "Trần Thị B", 3500000, new Date(), "PENDING", "Bộ sạc nhanh x1"));
        orders.add(new OrderDetail("ORD003", "Lê Văn C", 5000000, new Date(), "PROCESSING", "Bảo dưỡng cấp nhỏ"));
        orders.add(new OrderDetail("ORD004", "Phạm Thị D", 1500000, new Date(), "DELIVERED", "Phanh đĩa trước x2"));
        orders.add(new OrderDetail("ORD005", "Hoàng Văn E", 10000000, new Date(), "CANCELLED", "Bảo dưỡng cấp trung"));
        return orders;
    }
}
