package com.example.prm.ui.admin.orders;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm.R;
import com.example.prm.models.admin.OrderDetail;
import com.google.android.material.chip.Chip;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class OrdersAdapter extends RecyclerView.Adapter<OrdersAdapter.ViewHolder> {
    
    private List<OrderDetail> orders;
    private OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(OrderDetail order);
    }

    public OrdersAdapter(List<OrderDetail> orders) {
        this.orders = orders;
    }

    public void setOnOrderClickListener(OnOrderClickListener listener) {
        this.listener = listener;
    }

    public void updateOrders(List<OrderDetail> newOrders) {
        this.orders = newOrders;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(orders.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCode, tvCustomer, tvAmount, tvDate, tvItems;
        Chip chipStatus;

        ViewHolder(View itemView) {
            super(itemView);
            tvCode = itemView.findViewById(R.id.tv_order_code);
            tvCustomer = itemView.findViewById(R.id.tv_customer_name);
            tvAmount = itemView.findViewById(R.id.tv_total_amount);
            tvDate = itemView.findViewById(R.id.tv_order_date);
            tvItems = itemView.findViewById(R.id.tv_items);
            chipStatus = itemView.findViewById(R.id.chip_status);
        }

        void bind(OrderDetail order, OnOrderClickListener listener) {
            tvCode.setText(order.getOrderCode());
            tvCustomer.setText(order.getCustomerName());
            
            NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
            tvAmount.setText(formatter.format(order.getTotalAmount()));
            
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            tvDate.setText(sdf.format(order.getOrderDate()));
            
            tvItems.setText(order.getItems());
            
            // Status chip
            chipStatus.setText(getStatusText(order.getStatus()));
            chipStatus.setChipBackgroundColorResource(getStatusColor(order.getStatus()));
            
            if (listener != null) {
                itemView.setOnClickListener(v -> listener.onOrderClick(order));
            }
        }
        
        private String getStatusText(String status) {
            switch (status) {
                case "PENDING": return "Chờ thanh toán";
                case "PAID": return "Đã thanh toán";
                case "PROCESSING": return "Đang xử lý";
                case "DELIVERED": return "Đã giao";
                case "CANCELLED": return "Đã hủy";
                default: return status;
            }
        }
        
        private int getStatusColor(String status) {
            switch (status) {
                case "PENDING": return R.color.warning_color;
                case "PAID": return R.color.success_color;
                case "PROCESSING": return R.color.admin_accent;
                case "DELIVERED": return R.color.admin_primary;
                case "CANCELLED": return R.color.error_color;
                default: return R.color.admin_text_secondary;
            }
        }
    }
}
