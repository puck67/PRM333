package com.example.prm.ui.admin.feedbacks;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm.R;
import com.example.prm.models.admin.FeedbackDetail;
import com.google.android.material.chip.Chip;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class FeedbacksAdapter extends RecyclerView.Adapter<FeedbacksAdapter.ViewHolder> {
    
    private List<FeedbackDetail> feedbacks;
    private OnFeedbackClickListener listener;

    public interface OnFeedbackClickListener {
        void onFeedbackClick(FeedbackDetail feedback);
    }

    public FeedbacksAdapter(List<FeedbackDetail> feedbacks) {
        this.feedbacks = feedbacks;
    }

    public void setOnFeedbackClickListener(OnFeedbackClickListener listener) {
        this.listener = listener;
    }

    public void updateFeedbacks(List<FeedbackDetail> newFeedbacks) {
        this.feedbacks = newFeedbacks;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_feedback, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(feedbacks.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return feedbacks.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCustomer, tvService, tvComment, tvDate;
        RatingBar ratingBar;
        Chip chipResponded;

        ViewHolder(View itemView) {
            super(itemView);
            tvCustomer = itemView.findViewById(R.id.tv_customer_name);
            tvService = itemView.findViewById(R.id.tv_service_name);
            tvComment = itemView.findViewById(R.id.tv_comment);
            tvDate = itemView.findViewById(R.id.tv_feedback_date);
            ratingBar = itemView.findViewById(R.id.rating_bar);
            chipResponded = itemView.findViewById(R.id.chip_responded);
        }

        void bind(FeedbackDetail feedback, OnFeedbackClickListener listener) {
            tvCustomer.setText(feedback.getCustomerName());
            tvService.setText(feedback.getServiceName());
            tvComment.setText(feedback.getComment());
            
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            tvDate.setText(sdf.format(feedback.getFeedbackDate()));
            
            ratingBar.setRating(feedback.getRating());
            
            // Response status
            if (feedback.isResponded()) {
                chipResponded.setText("Đã phản hồi");
                chipResponded.setChipBackgroundColorResource(R.color.success_color);
            } else {
                chipResponded.setText("Chưa phản hồi");
                chipResponded.setChipBackgroundColorResource(R.color.warning_color);
            }
            
            if (listener != null) {
                itemView.setOnClickListener(v -> listener.onFeedbackClick(feedback));
            }
        }
    }
}
