package com.example.prm.ui.technician;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.prm.R;
import com.example.prm.models.Part;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PartsAdapter extends RecyclerView.Adapter<PartsAdapter.PartViewHolder> {
    
    private List<Part> partsList;
    private List<Part> partsListFull; // For search
    private OnPartClickListener listener;
    
    public interface OnPartClickListener {
        void onPartClick(Part part);
    }
    
    public PartsAdapter(OnPartClickListener listener) {
        this.partsList = new ArrayList<>();
        this.partsListFull = new ArrayList<>();
        this.listener = listener;
    }
    
    public void setParts(List<Part> parts) {
        this.partsList = parts;
        this.partsListFull = new ArrayList<>(parts);
        notifyDataSetChanged();
    }
    
    public void filter(String query) {
        partsList.clear();
        if (query == null || query.isEmpty()) {
            partsList.addAll(partsListFull);
        } else {
            String lowerCaseQuery = query.toLowerCase();
            for (Part part : partsListFull) {
                if (part.getPartName().toLowerCase().contains(lowerCaseQuery) ||
                    part.getPartNumber().toLowerCase().contains(lowerCaseQuery) ||
                    part.getBrand().toLowerCase().contains(lowerCaseQuery)) {
                    partsList.add(part);
                }
            }
        }
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public PartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_part, parent, false);
        return new PartViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull PartViewHolder holder, int position) {
        Part part = partsList.get(position);
        holder.bind(part);
    }
    
    @Override
    public int getItemCount() {
        return partsList.size();
    }
    
    class PartViewHolder extends RecyclerView.ViewHolder {
        TextView tvPartName;
        TextView tvPartNumber;
        TextView tvPartPrice;
        TextView tvStock;
        ImageView ivPartImage;
        
        public PartViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPartName = itemView.findViewById(R.id.tvPartName);
            tvPartNumber = itemView.findViewById(R.id.tvPartNumber);
            tvPartPrice = itemView.findViewById(R.id.tvPartPrice);
            tvStock = itemView.findViewById(R.id.tvStock);
            ivPartImage = itemView.findViewById(R.id.ivPartImage);
            
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onPartClick(partsList.get(position));
                }
            });
        }
        
        public void bind(Part part) {
            tvPartName.setText(part.getPartName());
            tvPartNumber.setText(part.getPartNumber() + " • " + part.getBrand());
            
            // Format price
            NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
            tvPartPrice.setText("Giá: " + formatter.format(part.getPrice()) + " VNĐ");
            
            // Stock status with quantity
            if (part.isInStock()) {
                String stockText = "Còn hàng";
                if (part.getTotalStock() != null && part.getTotalStock() > 0) {
                    stockText = "Còn: " + part.getTotalStock();
                }
                tvStock.setText(stockText);
                tvStock.setBackgroundResource(android.R.color.transparent);
                tvStock.setBackgroundColor(0xFFDCFCE7); // Green background
                tvStock.setTextColor(0xFF16A34A); // Green text
            } else {
                tvStock.setText("Hết hàng");
                tvStock.setBackgroundResource(android.R.color.transparent);
                tvStock.setBackgroundColor(0xFFFEE2E2); // Red background
                tvStock.setTextColor(0xFFDC2626); // Red text
            }
            
            // TODO: Load image with Glide/Picasso if imageUrl available
            // For now, using default icon
        }
    }
}
