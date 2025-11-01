package com.example.prm.ui.admin.services;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm.R;
import com.example.prm.models.admin.ServiceDetail;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ServiceAdapter extends RecyclerView.Adapter<ServiceAdapter.ViewHolder> {
    
    private List<ServiceDetail> services;
    private OnServiceClickListener listener;

    public interface OnServiceClickListener {
        void onServiceClick(ServiceDetail service);
    }

    public ServiceAdapter(List<ServiceDetail> services) {
        this.services = services;
    }

    public void setOnServiceClickListener(OnServiceClickListener listener) {
        this.listener = listener;
    }

    public void updateServices(List<ServiceDetail> newServices) {
        this.services = newServices;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_service, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(services.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return services.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPrice, tvDuration, tvDescription;

        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_name);
            tvPrice = itemView.findViewById(R.id.tv_price);
            tvDuration = itemView.findViewById(R.id.tv_duration);
            tvDescription = itemView.findViewById(R.id.tv_description);
        }

        void bind(ServiceDetail service, OnServiceClickListener listener) {
            tvName.setText(service.getServiceName());
            tvPrice.setText(NumberFormat.getCurrencyInstance(new Locale("vi", "VN"))
                    .format(service.getBasePrice()));
            tvDuration.setText(service.getEstimatedDuration() + " phút");
            tvDescription.setText(service.getDescription());
            
            if (listener != null) {
                itemView.setOnClickListener(v -> listener.onServiceClick(service));
            }
        }
    }
}
