package com.example.prm.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.prm.R;
import com.example.prm.models.Center;
import java.util.ArrayList;
import java.util.List;

public class CenterModernAdapter extends RecyclerView.Adapter<CenterModernAdapter.CenterViewHolder> {
    
    private List<Center> centers;
    private Center selectedCenter;
    private OnCenterClickListener listener;
    
    public interface OnCenterClickListener {
        void onCenterClick(Center center);
    }
    
    public CenterModernAdapter(OnCenterClickListener listener) {
        this.centers = new ArrayList<>();
        this.listener = listener;
    }
    
    public void setCenters(List<Center> centers) {
        this.centers = centers;
        notifyDataSetChanged();
    }
    
    public void setSelectedCenter(Center center) {
        this.selectedCenter = center;
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public CenterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_center_modern, parent, false);
        return new CenterViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull CenterViewHolder holder, int position) {
        Center center = centers.get(position);
        holder.bind(center, center.equals(selectedCenter));
    }
    
    @Override
    public int getItemCount() {
        return centers.size();
    }
    
    class CenterViewHolder extends RecyclerView.ViewHolder {
        
        private CardView cardView;
        private TextView tvCenterName;
        private TextView tvAddress;
        private TextView tvOperatingHours;
        private CardView badgeSelected;
        private View selectionBorder;
        
        public CenterViewHolder(@NonNull View itemView) {
            super(itemView);
            
            cardView = itemView.findViewById(R.id.cardView);
            tvCenterName = itemView.findViewById(R.id.tv_center_name);
            tvAddress = itemView.findViewById(R.id.tv_address);
            tvOperatingHours = itemView.findViewById(R.id.tv_operating_hours);
            badgeSelected = itemView.findViewById(R.id.badge_selected);
            selectionBorder = itemView.findViewById(R.id.selection_border);
            
            cardView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    Center center = centers.get(position);
                    listener.onCenterClick(center);
                }
            });
        }
        
        public void bind(Center center, boolean isSelected) {
            tvCenterName.setText(center.getName());
            tvAddress.setText(center.getAddress());
            tvOperatingHours.setText(center.getOperatingHours());
            
            // Show/hide selected badge and border
            badgeSelected.setVisibility(isSelected ? View.VISIBLE : View.GONE);
            selectionBorder.setVisibility(isSelected ? View.VISIBLE : View.GONE);
            
            // Update card elevation
            cardView.setCardElevation(isSelected ? 4f : 1f);
        }
    }
}
