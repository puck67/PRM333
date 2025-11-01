package com.example.prm.ui.admin.parts;

import android.content.Intent;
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
import com.example.prm.models.admin.PartDetail;
import com.example.prm.network.AdminApiService;
import com.example.prm.network.RetrofitClient;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class PartsFragment extends Fragment {

    private RecyclerView rvParts;
    private PartsAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private FloatingActionButton fabAdd;
    private AdminApiService adminApiService;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_parts, container, false);

        rvParts = view.findViewById(R.id.rv_parts);
        swipeRefresh = view.findViewById(R.id.swipe_refresh);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmpty = view.findViewById(R.id.tv_empty);
        fabAdd = view.findViewById(R.id.fab_add);

        rvParts.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PartsAdapter(getMockParts());
        adapter.setOnPartClickListener(part -> {
            Toast.makeText(getContext(), "Part: " + part.getPartName(), Toast.LENGTH_SHORT).show();
        });
        rvParts.setAdapter(adapter);

        SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", requireContext().MODE_PRIVATE);
        String token = prefs.getString("token", "");
        
        if (token.isEmpty()) {
            SharedPreferences oldPrefs = requireActivity().getSharedPreferences("app_prefs", requireContext().MODE_PRIVATE);
            token = oldPrefs.getString("token", "");
        }
        
        adminApiService = RetrofitClient.getClient(token).create(AdminApiService.class);

        swipeRefresh.setOnRefreshListener(() -> {
            loadParts();
            swipeRefresh.setRefreshing(false);
        });
        
        fabAdd.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Thêm phụ tùng mới", Toast.LENGTH_SHORT).show();
        });

        loadParts();
        return view;
    }

    private void loadParts() {
        // Mock data - replace with API call when available
        List<PartDetail> parts = getMockParts();
        adapter.updateParts(parts);
        tvEmpty.setVisibility(parts.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private List<PartDetail> getMockParts() {
        List<PartDetail> parts = new ArrayList<>();
        parts.add(new PartDetail(1, "Pin Lithium 72V", "PIN001", 15000000, 5, 2, "Pin"));
        parts.add(new PartDetail(2, "Bộ sạc nhanh", "CHARGER001", 3500000, 10, 5, "Sạc"));
        parts.add(new PartDetail(3, "Động cơ điện", "MOTOR001", 25000000, 3, 1, "Động cơ"));
        parts.add(new PartDetail(4, "Phanh đĩa trước", "BRAKE001", 1500000, 20, 10, "Phanh"));
        parts.add(new PartDetail(5, "Lốp xe 16 inch", "TIRE001", 800000, 50, 20, "Lốp"));
        return parts;
    }
}
