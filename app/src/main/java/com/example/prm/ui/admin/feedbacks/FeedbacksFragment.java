package com.example.prm.ui.admin.feedbacks;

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
import com.example.prm.models.admin.FeedbackDetail;
import com.example.prm.network.AdminApiService;
import com.example.prm.network.RetrofitClient;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class FeedbacksFragment extends Fragment {

    private RecyclerView rvFeedbacks;
    private FeedbacksAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private AdminApiService adminApiService;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_feedbacks, container, false);

        rvFeedbacks = view.findViewById(R.id.rv_feedbacks);
        swipeRefresh = view.findViewById(R.id.swipe_refresh);
        progressBar = view.findViewById(R.id.progress_bar);
        tvEmpty = view.findViewById(R.id.tv_empty);

        rvFeedbacks.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new FeedbacksAdapter(getMockFeedbacks());
        adapter.setOnFeedbackClickListener(feedback -> {
            Toast.makeText(getContext(), "Feedback từ: " + feedback.getCustomerName(), Toast.LENGTH_SHORT).show();
        });
        rvFeedbacks.setAdapter(adapter);

        SharedPreferences prefs = requireActivity().getSharedPreferences("AppPrefs", requireContext().MODE_PRIVATE);
        String token = prefs.getString("token", "");
        
        if (token.isEmpty()) {
            SharedPreferences oldPrefs = requireActivity().getSharedPreferences("app_prefs", requireContext().MODE_PRIVATE);
            token = oldPrefs.getString("token", "");
        }
        
        adminApiService = RetrofitClient.getClient(token).create(AdminApiService.class);

        swipeRefresh.setOnRefreshListener(() -> {
            loadFeedbacks();
            swipeRefresh.setRefreshing(false);
        });

        loadFeedbacks();
        return view;
    }

    private void loadFeedbacks() {
        List<FeedbackDetail> feedbacks = getMockFeedbacks();
        adapter.updateFeedbacks(feedbacks);
        tvEmpty.setVisibility(feedbacks.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private List<FeedbackDetail> getMockFeedbacks() {
        List<FeedbackDetail> feedbacks = new ArrayList<>();
        feedbacks.add(new FeedbackDetail(1, "Nguyễn Văn A", "Bảo dưỡng cấp nhỏ", 
            5, "Dịch vụ rất tốt, nhân viên nhiệt tình!", new Date(), false));
        feedbacks.add(new FeedbackDetail(2, "Trần Thị B", "Thay pin", 
            4, "Pin chất lượng, giá hợp lý. Thời gian lắp đặt nhanh.", new Date(), true));
        feedbacks.add(new FeedbackDetail(3, "Lê Văn C", "Sửa chữa phanh", 
            3, "Cần cải thiện thời gian chờ, nhưng kết quả sửa chữa tốt.", new Date(), false));
        feedbacks.add(new FeedbackDetail(4, "Phạm Thị D", "Bảo dưỡng cấp trung", 
            5, "Xuất sắc! Xe chạy êm hơn sau bảo dưỡng.", new Date(), true));
        feedbacks.add(new FeedbackDetail(5, "Hoàng Văn E", "Kiểm tra tổng quát", 
            2, "Thời gian chờ lâu, cần cải thiện quy trình.", new Date(), false));
        return feedbacks;
    }
}
