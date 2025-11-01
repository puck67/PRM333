package com.example.prm.ui.admin.parts;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm.R;
import com.example.prm.models.admin.PartDetail;
import com.google.android.material.chip.Chip;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class PartsAdapter extends RecyclerView.Adapter<PartsAdapter.ViewHolder> {
    
    private List<PartDetail> parts;
    private OnPartClickListener listener;

    public interface OnPartClickListener {
        void onPartClick(PartDetail part);
    }

    public PartsAdapter(List<PartDetail> parts) {
        this.parts = parts;
    }

    public void setOnPartClickListener(OnPartClickListener listener) {
        this.listener = listener;
    }

    public void updateParts(List<PartDetail> newParts) {
        this.parts = newParts;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_part, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(parts.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return parts.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCode, tvPrice, tvQuantity, tvCategory;
        Chip chipStock;

        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_part_name);
            tvCode = itemView.findViewById(R.id.tv_part_code);
            tvPrice = itemView.findViewById(R.id.tv_part_price);
            tvQuantity = itemView.findViewById(R.id.tv_part_quantity);
            tvCategory = itemView.findViewById(R.id.tv_part_category);
            chipStock = itemView.findViewById(R.id.chip_stock);
        }

        void bind(PartDetail part, OnPartClickListener listener) {
            tvName.setText(part.getPartName());
            tvCode.setText("Mã: " + part.getPartCode());
            
            NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
            tvPrice.setText(formatter.format(part.getPrice()));
            
            tvQuantity.setText("Tồn kho: " + part.getQuantity() + " cái");
            tvCategory.setText(part.getCategory());
            
            // Stock status
            if (part.isLowStock()) {
                chipStock.setText("Sắp hết");
                chipStock.setChipBackgroundColorResource(R.color.warning_color);
            } else {
                chipStock.setText("Còn hàng");
                chipStock.setChipBackgroundColorResource(R.color.success_color);
            }
            
            if (listener != null) {
                itemView.setOnClickListener(v -> listener.onPartClick(part));
            }
        }
    }
}
