package com.example.prm.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm.R;
import com.example.prm.models.Service;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ServiceBookingAdapter extends RecyclerView.Adapter<ServiceBookingAdapter.ServiceViewHolder> {
    
    private List<Service> services = new ArrayList<>();
    private OnServiceClickListener listener;
    
    public interface OnServiceClickListener {
        void onServiceClick(Service service);
    }
    
    public void setOnServiceClickListener(OnServiceClickListener listener) {
        this.listener = listener;
    }
    
    public void updateServices(List<Service> newServices) {
        this.services = newServices;
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public ServiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_service, parent, false);
        return new ServiceViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ServiceViewHolder holder, int position) {
        Service service = services.get(position);
        holder.bind(service);
    }
    
    @Override
    public int getItemCount() {
        return services.size();
    }
    
    class ServiceViewHolder extends RecyclerView.ViewHolder {
        
        private CardView cardView;
        private CheckBox cbSelect;
        private ImageView ivServiceImage;
        private TextView tvServiceName;
        private TextView tvServiceDescription;
        private TextView tvServicePrice;
        private TextView tvServiceDuration;
        private TextView tvServiceCategory;
        
        public ServiceViewHolder(@NonNull View itemView) {
            super(itemView);
            
            cardView = (CardView) itemView;
            cbSelect = itemView.findViewById(R.id.cb_service_select);
            ivServiceImage = itemView.findViewById(R.id.iv_service_image);
            tvServiceName = itemView.findViewById(R.id.tv_service_name);
            tvServiceDescription = itemView.findViewById(R.id.tv_service_description);
            tvServicePrice = itemView.findViewById(R.id.tv_service_price);
            tvServiceDuration = itemView.findViewById(R.id.tv_service_duration);
            tvServiceCategory = itemView.findViewById(R.id.tv_service_category);
            
            // Hide checkbox for single selection
            cbSelect.setVisibility(View.GONE);
            
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    Service service = services.get(position);
                    listener.onServiceClick(service);
                }
            });
        }
        
        public void bind(Service service) {
            tvServiceName.setText(service.getName());
            
            if (service.getDescription() != null && !service.getDescription().isEmpty()) {
                tvServiceDescription.setVisibility(View.VISIBLE);
                tvServiceDescription.setText(service.getDescription());
            } else {
                tvServiceDescription.setVisibility(View.GONE);
            }
            
            // Format price
            if (service.getPrice() > 0) {
                NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
                tvServicePrice.setText(formatter.format(service.getPrice()) + " VNĐ");
            } else {
                tvServicePrice.setText("Liên hệ");
            }
            
            // Format duration
            if (service.getEstimatedDuration() > 0) {
                tvServiceDuration.setText(service.getEstimatedDuration() + " phút");
            } else {
                tvServiceDuration.setText("");
            }
            
            // Service category - hide for now
            tvServiceCategory.setVisibility(View.GONE);
        }
    }
}
