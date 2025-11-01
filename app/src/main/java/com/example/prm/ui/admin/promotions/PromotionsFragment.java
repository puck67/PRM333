package com.example.prm.ui.admin.promotions;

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
import com.example.prm.models.admin.PromotionDetail;
import com.example.prm.network.AdminApiService;
import com.example.prm.network.RetrofitClient;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class PromotionsFragment extends Fragment {

    private RecyclerView rvPromotions;
    private PromotionsAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private FloatingActionButton fabAdd;
    private AdminApiService adminApiService;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_promotions, container, false);

        rvPromotions = view.findViewById(R.id.rv_promotions);
        swipeRefresh = view.findViewById(R.id.swipe_refresh);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmpty = view.findViewById(R.id.tv_empty);
        fabAdd = view.findViewById(R.id.fab_add);

        rvPromotions.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PromotionsAdapter(getMockPromotions());
        adapter.setOnPromotionClickListener(promotion -> {
            Toast.makeText(getContext(), "Promo: " + promotion.getCode(), Toast.LENGTH_SHORT).show();
        });
        rvPromotions.setAdapter(adapter);

        SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", requireContext().MODE_PRIVATE);
        String token = prefs.getString("token", "");
        
        if (token.isEmpty()) {
            SharedPreferences oldPrefs = requireActivity().getSharedPreferences("app_prefs", requireContext().MODE_PRIVATE);
            token = oldPrefs.getString("token", "");
        }
        
        adminApiService = RetrofitClient.getClient(token).create(AdminApiService.class);

        swipeRefresh.setOnRefreshListener(() -> {
            loadPromotions();
            swipeRefresh.setRefreshing(false);
        });
        
        fabAdd.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Thêm khuyến mãi mới", Toast.LENGTH_SHORT).show();
        });

        loadPromotions();
        return view;
    }

    private void loadPromotions() {
        List<PromotionDetail> promotions = getMockPromotions();
        adapter.updatePromotions(promotions);
        tvEmpty.setVisibility(promotions.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private List<PromotionDetail> getMockPromotions() {
        List<PromotionDetail> promotions = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        
        Date startDate = new Date();
        cal.add(Calendar.DAY_OF_MONTH, 30);
        Date endDate = cal.getTime();
        
        promotions.add(new PromotionDetail("SALE10", "Giảm 10% dịch vụ", 
            "Giảm 10% cho tất cả dịch vụ bảo dưỡng", 10, "PERCENTAGE", startDate, endDate, true));
        promotions.add(new PromotionDetail("NEWUSER", "Khách hàng mới", 
            "Giảm 500k cho khách hàng lần đầu", 500000, "FIXED", startDate, endDate, true));
        promotions.add(new PromotionDetail("SUMMER2025", "Khuyến mãi hè", 
            "Giảm 15% phụ tùng", 15, "PERCENTAGE", startDate, endDate, false));
        promotions.add(new PromotionDetail("VIP20", "VIP Member", 
            "Giảm 20% cho thành viên VIP", 20, "PERCENTAGE", startDate, endDate, true));
        return promotions;
    }
}
