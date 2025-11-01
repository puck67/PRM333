package com.example.prm.ui.admin.promotions;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm.R;
import com.example.prm.models.admin.PromotionDetail;
import com.google.android.material.chip.Chip;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class PromotionsAdapter extends RecyclerView.Adapter<PromotionsAdapter.ViewHolder> {
    
    private List<PromotionDetail> promotions;
    private OnPromotionClickListener listener;

    public interface OnPromotionClickListener {
        void onPromotionClick(PromotionDetail promotion);
    }

    public PromotionsAdapter(List<PromotionDetail> promotions) {
        this.promotions = promotions;
    }

    public void setOnPromotionClickListener(OnPromotionClickListener listener) {
        this.listener = listener;
    }

    public void updatePromotions(List<PromotionDetail> newPromotions) {
        this.promotions = newPromotions;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_promotion, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(promotions.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return promotions.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCode, tvName, tvDescription, tvDiscount, tvDates;
        Chip chipStatus;

        ViewHolder(View itemView) {
            super(itemView);
            tvCode = itemView.findViewById(R.id.tv_promo_code);
            tvName = itemView.findViewById(R.id.tv_promo_name);
            tvDescription = itemView.findViewById(R.id.tv_promo_description);
            tvDiscount = itemView.findViewById(R.id.tv_discount);
            tvDates = itemView.findViewById(R.id.tv_dates);
            chipStatus = itemView.findViewById(R.id.chip_status);
        }

        void bind(PromotionDetail promotion, OnPromotionClickListener listener) {
            tvCode.setText(promotion.getCode());
            tvName.setText(promotion.getName());
            tvDescription.setText(promotion.getDescription());
            
            // Discount display
            if (promotion.getDiscountType().equals("PERCENTAGE")) {
                tvDiscount.setText("Giảm " + (int)promotion.getDiscountValue() + "%");
            } else {
                NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
                tvDiscount.setText("Giảm " + formatter.format(promotion.getDiscountValue()));
            }
            
            // Dates
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            tvDates.setText(sdf.format(promotion.getStartDate()) + " - " + sdf.format(promotion.getEndDate()));
            
            // Status
            if (promotion.isExpired()) {
                chipStatus.setText("Hết hạn");
                chipStatus.setChipBackgroundColorResource(R.color.admin_text_secondary);
            } else if (promotion.isActive()) {
                chipStatus.setText("Đang hoạt động");
                chipStatus.setChipBackgroundColorResource(R.color.success_color);
            } else {
                chipStatus.setText("Tạm dừng");
                chipStatus.setChipBackgroundColorResource(R.color.warning_color);
            }
            
            if (listener != null) {
                itemView.setOnClickListener(v -> listener.onPromotionClick(promotion));
            }
        }
    }
}
