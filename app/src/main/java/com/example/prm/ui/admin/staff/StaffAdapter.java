package com.example.prm.ui.admin.staff;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm.R;
import com.example.prm.models.admin.StaffDetail;
import com.google.android.material.chip.Chip;

import java.util.List;

public class StaffAdapter extends RecyclerView.Adapter<StaffAdapter.ViewHolder> {
    
    private List<StaffDetail> staffList;
    private OnStaffClickListener listener;

    public interface OnStaffClickListener {
        void onStaffClick(StaffDetail staff);
    }

    public StaffAdapter(List<StaffDetail> staffList) {
        this.staffList = staffList;
    }

    public void setOnStaffClickListener(OnStaffClickListener listener) {
        this.listener = listener;
    }

    public void updateStaff(List<StaffDetail> newStaff) {
        this.staffList = newStaff;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_staff_modern, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StaffDetail staff = staffList.get(position);
        holder.bind(staff, listener);
    }

    @Override
    public int getItemCount() {
        return staffList.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvPhone, tvCenter, tvAvatar;
        Chip chipPosition;
        View statusIndicator;

        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_staff_name);
            tvEmail = itemView.findViewById(R.id.tv_staff_email);
            tvPhone = itemView.findViewById(R.id.tv_staff_phone);
            tvCenter = itemView.findViewById(R.id.tv_staff_center);
            tvAvatar = itemView.findViewById(R.id.tv_avatar);
            chipPosition = itemView.findViewById(R.id.chip_position);
            statusIndicator = itemView.findViewById(R.id.status_indicator);
        }

        void bind(StaffDetail staff, OnStaffClickListener listener) {
            tvName.setText(staff.getFullName());
            tvEmail.setText(staff.getEmail() != null ? staff.getEmail() : "N/A");
            tvPhone.setText(staff.getPhoneNumber() != null ? staff.getPhoneNumber() : "N/A");
            tvCenter.setText(staff.getCenterName() != null ? staff.getCenterName() : "N/A");
            
            // Avatar initial
            String initial = staff.getFullName() != null && !staff.getFullName().isEmpty() 
                ? staff.getFullName().substring(0, 1).toUpperCase() : "S";
            tvAvatar.setText(initial);
            
            // Position
            chipPosition.setText(staff.getPosition() != null ? staff.getPosition() : "STAFF");
            
            // Status
            statusIndicator.setBackgroundResource(staff.isActive() ? 
                R.drawable.bg_status_indicator : R.drawable.bg_status_inactive);
            
            // Click listener
            if (listener != null) {
                itemView.setOnClickListener(v -> listener.onStaffClick(staff));
            }
        }
    }
}
