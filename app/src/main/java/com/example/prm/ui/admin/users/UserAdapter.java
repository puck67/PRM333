package com.example.prm.ui.admin.users;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm.R;
import com.example.prm.models.admin.UserDetail;
import com.google.android.material.chip.Chip;

import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {
    
    private List<UserDetail> users;
    private OnUserClickListener listener;

    public interface OnUserClickListener {
        void onUserClick(UserDetail user);
        void onActivateUser(UserDetail user);
        void onDeactivateUser(UserDetail user);
    }

    public UserAdapter(List<UserDetail> users, OnUserClickListener listener) {
        this.users = users;
        this.listener = listener;
    }

    public void updateUsers(List<UserDetail> newUsers) {
        this.users = newUsers;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user_modern, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        UserDetail user = users.get(position);
        holder.bind(user, listener);
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvPhone, tvAvatar;
        Chip chipRole;
        View avatarBg, statusIndicator;

        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_user_name);
            tvEmail = itemView.findViewById(R.id.tv_user_email);
            tvPhone = itemView.findViewById(R.id.tv_user_phone);
            tvAvatar = itemView.findViewById(R.id.tv_avatar);
            chipRole = itemView.findViewById(R.id.chip_role);
            avatarBg = itemView.findViewById(R.id.avatar_bg);
            statusIndicator = itemView.findViewById(R.id.status_indicator);
        }

        void bind(UserDetail user, OnUserClickListener listener) {
            tvName.setText(user.getFullName());
            tvEmail.setText(user.getEmail());
            tvPhone.setText(user.getPhoneNumber());
            chipRole.setText(user.getRole());
            
            // Set avatar initial
            String initial = user.getFullName() != null && !user.getFullName().isEmpty() 
                ? user.getFullName().substring(0, 1).toUpperCase() 
                : "U";
            tvAvatar.setText(initial);
            
            // Set role chip color
            int chipColor = getRoleColor(user.getRole());
            chipRole.setChipBackgroundColorResource(chipColor);
            
            // Set status indicator color
            statusIndicator.setBackgroundResource(user.isActive() ? 
                R.drawable.bg_status_indicator : R.drawable.bg_status_inactive);
            
            itemView.setOnClickListener(v -> listener.onUserClick(user));
        }
        
        private int getRoleColor(String role) {
            if (role == null) return R.color.admin_text_secondary;
            switch (role.toUpperCase()) {
                case "ADMIN": return R.color.admin_error;
                case "STAFF": return R.color.admin_primary;
                case "TECHNICIAN": return R.color.admin_accent;
                default: return R.color.admin_text_secondary;
            }
        }
    }
}
