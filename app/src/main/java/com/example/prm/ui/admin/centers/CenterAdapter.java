package com.example.prm.ui.admin.centers;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm.R;
import com.example.prm.models.admin.CenterDetail;

import java.util.List;

public class CenterAdapter extends RecyclerView.Adapter<CenterAdapter.ViewHolder> {
    
    private List<CenterDetail> centers;
    private OnCenterClickListener listener;

    public interface OnCenterClickListener {
        void onCenterClick(CenterDetail center);
    }

    public CenterAdapter(List<CenterDetail> centers) {
        this.centers = centers;
    }

    public void setOnCenterClickListener(OnCenterClickListener listener) {
        this.listener = listener;
    }

    public void updateCenters(List<CenterDetail> newCenters) {
        this.centers = newCenters;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_center_modern_admin, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(centers.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return centers.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAddress, tvPhone, tvEmail, tvManager, tvHours;
        com.google.android.material.chip.Chip chipStatus;

        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_center_name);
            tvAddress = itemView.findViewById(R.id.tv_center_address);
            tvPhone = itemView.findViewById(R.id.tv_center_phone);
            tvEmail = itemView.findViewById(R.id.tv_center_email);
            tvManager = itemView.findViewById(R.id.tv_center_manager);
            tvHours = itemView.findViewById(R.id.tv_center_hours);
            chipStatus = itemView.findViewById(R.id.chip_status);
        }

        void bind(CenterDetail center, OnCenterClickListener listener) {
            tvName.setText(center.getCenterName());
            
            String fullAddress = center.getAddress();
            if (center.getCity() != null && !center.getCity().isEmpty()) {
                fullAddress += ", " + center.getCity();
            }
            tvAddress.setText(fullAddress);
            
            tvPhone.setText(center.getPhoneNumber() != null ? center.getPhoneNumber() : "N/A");
            tvEmail.setText(center.getEmail() != null ? center.getEmail() : "N/A");
            tvManager.setText(center.getManagerName() != null ? center.getManagerName() : "Chưa có");
            
            String hours = (center.getOpeningTime() != null ? center.getOpeningTime() : "00:00") + 
                          " - " + 
                          (center.getClosingTime() != null ? center.getClosingTime() : "00:00");
            tvHours.setText(hours);
            
            // Status chip
            if (center.isActive()) {
                chipStatus.setText("Hoạt động");
                chipStatus.setChipBackgroundColorResource(R.color.success_color);
            } else {
                chipStatus.setText("Tạm nghỉ");
                chipStatus.setChipBackgroundColorResource(R.color.error_color);
            }
            
            // Click listener
            if (listener != null) {
                itemView.setOnClickListener(v -> listener.onCenterClick(center));
            }
        }
    }
}
