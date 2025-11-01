package com.example.prm.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm.R;
import com.example.prm.models.Center;

import java.util.ArrayList;
import java.util.List;

public class CenterCardAdapter extends RecyclerView.Adapter<CenterCardAdapter.ViewHolder> {

    private List<Center> centers = new ArrayList<>();
    private OnCenterClickListener listener;

    public interface OnCenterClickListener {
        void onCenterClick(Center center);
    }

    public void setCenters(List<Center> centers) {
        this.centers = centers != null ? centers : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setOnCenterClickListener(OnCenterClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_center_card_white, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Center center = centers.get(position);
        holder.bind(center, listener);
    }

    @Override
    public int getItemCount() {
        return centers.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardCenter;
        ImageView imgLogo;
        TextView tvCenterName;
        TextView tvRating;
        TextView tvReviews;
        TextView tvBadge;
        TextView tvAddress;
        TextView tvOperatingHours;
        TextView tvPhone;
        TextView tvDistance;
        Button btnBookService;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardCenter = itemView.findViewById(R.id.cardCenter);
            imgLogo = itemView.findViewById(R.id.imgLogo);
            tvCenterName = itemView.findViewById(R.id.tvCenterName);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvReviews = itemView.findViewById(R.id.tvReviews);
            tvBadge = itemView.findViewById(R.id.tvBadge);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvOperatingHours = itemView.findViewById(R.id.tvOperatingHours);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            tvDistance = itemView.findViewById(R.id.tvDistance);
            btnBookService = itemView.findViewById(R.id.btnBookService);
        }

        public void bind(Center center, OnCenterClickListener listener) {
            // Set data
            tvCenterName.setText(center.getCenterName());
            tvAddress.setText(center.getAddress());
            tvPhone.setText(center.getPhoneNumber());

            // Rating (mock data - API không có)
            float rating = center.getRating() > 0 ? center.getRating() : 4.8f;
            int reviews = center.getTotalReviews() > 0 ? center.getTotalReviews() : 273;
            tvRating.setText(String.format("%.1f", rating));
            tvReviews.setText(reviews + " đánh giá");

            // Operating hours
            String hours = center.getOperatingHours();
            if (hours != null && !hours.isEmpty()) {
                tvOperatingHours.setText(hours);
            } else {
                tvOperatingHours.setText("08:00 - 19:00");
            }

            // Distance (mock - cần tính từ GPS)
            tvDistance.setText("2.0 km");

            // Badge - ẩn nếu không có
            tvBadge.setVisibility(View.GONE);

            // Click listeners
            cardCenter.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCenterClick(center);
                }
            });

            btnBookService.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCenterClick(center);
                }
            });
        }
    }
}
