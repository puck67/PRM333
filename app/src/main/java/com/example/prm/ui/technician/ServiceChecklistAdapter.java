package com.example.prm.ui.technician;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm.R;
import com.example.prm.models.ChecklistItemWithStatus;
import com.example.prm.models.PartPhoto;
import com.example.prm.models.ServiceTemplateItem;
import com.example.prm.utils.PhotoStorageManager;
import com.google.android.material.button.MaterialButton;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import android.content.Intent;
import android.net.Uri;
import android.provider.MediaStore;

public class ServiceChecklistAdapter extends RecyclerView.Adapter<ServiceChecklistAdapter.ViewHolder> {
    
    private List<ChecklistItemWithStatus> items = new ArrayList<>();
    private OnPartEvaluateListener evaluateListener;
    private OnPhotoClickListener photoListener;
    private boolean isChecklistCompleted = false;
    private PhotoStorageManager photoStorageManager;
    private int bookingId;
    
    public interface OnPartEvaluateListener {
        void onEvaluatePart(int partId, String result);
    }
    
    public interface OnPhotoClickListener {
        void onTakePhotoBefore(int partId, int position);
        void onTakePhotoAfter(int partId, int position);
    }
    
    public ServiceChecklistAdapter(OnPartEvaluateListener listener, OnPhotoClickListener photoListener) {
        this.evaluateListener = listener;
        this.photoListener = photoListener;
    }
    
    public void setPhotoStorageManager(PhotoStorageManager manager) {
        this.photoStorageManager = manager;
    }
    
    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }
    
    public void setItems(List<ServiceTemplateItem> templateItems) {
        this.items.clear();
        if (templateItems != null) {
            for (ServiceTemplateItem item : templateItems) {
                this.items.add(new ChecklistItemWithStatus(item));
            }
        }
        notifyDataSetChanged();
    }
    
    public void setItemsWithStatus(List<ChecklistItemWithStatus> items) {
        this.items = items != null ? items : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    public void setChecklistCompleted(boolean completed) {
        this.isChecklistCompleted = completed;
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_checklist_part, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChecklistItemWithStatus item = items.get(position);
        holder.bind(item, evaluateListener, photoListener, isChecklistCompleted, position, 
                   photoStorageManager, bookingId);
    }
    
    @Override
    public int getItemCount() {
        return items.size();
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPartName;
        TextView tvPartNumber;
        TextView tvPartBrand;
        TextView tvPartPrice;
        TextView tvPartStatus;
        MaterialButton btnPass;
        MaterialButton btnFail;
        MaterialButton btnPhotoBefore;
        MaterialButton btnPhotoAfter;
        LinearLayout layoutPhotoThumbnails;
        LinearLayout layoutBeforePhoto;
        LinearLayout layoutAfterPhoto;
        ImageView imgBeforePhoto;
        ImageView imgAfterPhoto;
        
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPartName = itemView.findViewById(R.id.tvPartName);
            tvPartNumber = itemView.findViewById(R.id.tvPartNumber);
            tvPartBrand = itemView.findViewById(R.id.tvPartBrand);
            tvPartPrice = itemView.findViewById(R.id.tvPartPrice);
            tvPartStatus = itemView.findViewById(R.id.tvPartStatus);
            btnPass = itemView.findViewById(R.id.btnPass);
            btnFail = itemView.findViewById(R.id.btnFail);
            btnPhotoBefore = itemView.findViewById(R.id.btnPhotoBefore);
            btnPhotoAfter = itemView.findViewById(R.id.btnPhotoAfter);
            layoutPhotoThumbnails = itemView.findViewById(R.id.layoutPhotoThumbnails);
            layoutBeforePhoto = itemView.findViewById(R.id.layoutBeforePhoto);
            layoutAfterPhoto = itemView.findViewById(R.id.layoutAfterPhoto);
            imgBeforePhoto = itemView.findViewById(R.id.imgBeforePhoto);
            imgAfterPhoto = itemView.findViewById(R.id.imgAfterPhoto);
        }
        
        public void bind(ChecklistItemWithStatus item, OnPartEvaluateListener listener, 
                        OnPhotoClickListener photoListener, boolean isChecklistCompleted, int position,
                        PhotoStorageManager photoManager, int bookingId) {
            tvPartName.setText(item.getPartName());
            tvPartNumber.setText(item.getPartNumber());
            tvPartBrand.setText(item.getBrand());
            
            // Hiển thị giá nếu cần
            if (item.getPrice() > 0) {
                NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
                String priceText = "Giá: " + formatter.format(item.getPrice()) + " VNĐ";
                tvPartPrice.setText(priceText);
                tvPartPrice.setVisibility(View.VISIBLE);
            } else {
                tvPartPrice.setVisibility(View.GONE);
            }
            
            // Show status badge or buttons based on evaluation state
            if (item.hasResult() && !item.isPending()) {
                // Already evaluated - show badge
                tvPartStatus.setVisibility(View.VISIBLE);
                btnPass.setVisibility(View.GONE);
                btnFail.setVisibility(View.GONE);
                
                if (item.isPassed()) {
                    tvPartStatus.setText("ĐẠT");
                    tvPartStatus.setBackgroundResource(R.drawable.bg_badge_success);
                } else if (item.isFailed()) {
                    tvPartStatus.setText("KHÔNG ĐẠT");
                    tvPartStatus.setBackgroundResource(R.drawable.bg_badge_fail);
                } else {
                    tvPartStatus.setText("N/A");
                    tvPartStatus.setBackgroundResource(R.drawable.bg_badge_pending);
                }
            } else if (!isChecklistCompleted) {
                // Not evaluated and checklist not completed - show buttons
                tvPartStatus.setVisibility(View.GONE);
                btnPass.setVisibility(View.VISIBLE);
                btnFail.setVisibility(View.VISIBLE);
                
                // Button click listeners
                btnPass.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onEvaluatePart(item.getPartId(), "PASS");
                    }
                });
                
                btnFail.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onEvaluatePart(item.getPartId(), "FAIL");
                    }
                });
                
                // Camera button listeners
                btnPhotoBefore.setOnClickListener(v -> {
                    if (photoListener != null) {
                        photoListener.onTakePhotoBefore(item.getPartId(), position);
                    }
                });
                
                btnPhotoAfter.setOnClickListener(v -> {
                    if (photoListener != null) {
                        photoListener.onTakePhotoAfter(item.getPartId(), position);
                    }
                });
            } else {
                // Checklist completed but item not evaluated (shouldn't happen)
                tvPartStatus.setVisibility(View.VISIBLE);
                tvPartStatus.setText("CHƯA ĐÁNH GIÁ");
                tvPartStatus.setBackgroundResource(R.drawable.bg_badge_pending);
                btnPass.setVisibility(View.GONE);
                btnFail.setVisibility(View.GONE);
            }
            
            // Load and display photos
            loadPhotos(item.getPartId(), photoManager, bookingId);
        }
        
        private void loadPhotos(int partId, PhotoStorageManager photoManager, int bookingId) {
            if (photoManager == null) return;
            
            PartPhoto photo = photoManager.getPhoto(bookingId, partId);
            if (photo == null) {
                layoutPhotoThumbnails.setVisibility(View.GONE);
                return;
            }
            
            boolean hasAnyPhoto = false;
            
            // Load before photo
            if (photo.hasBeforePhoto() && photo.getBeforePhotoBase64() != null) {
                android.graphics.Bitmap beforeBitmap = photoManager.base64ToBitmap(photo.getBeforePhotoBase64());
                if (beforeBitmap != null) {
                    imgBeforePhoto.setImageBitmap(beforeBitmap);
                    layoutBeforePhoto.setVisibility(View.VISIBLE);
                    hasAnyPhoto = true;
                } else {
                    layoutBeforePhoto.setVisibility(View.GONE);
                }
            } else {
                layoutBeforePhoto.setVisibility(View.GONE);
            }
            
            // Load after photo
            if (photo.hasAfterPhoto() && photo.getAfterPhotoBase64() != null) {
                android.graphics.Bitmap afterBitmap = photoManager.base64ToBitmap(photo.getAfterPhotoBase64());
                if (afterBitmap != null) {
                    imgAfterPhoto.setImageBitmap(afterBitmap);
                    layoutAfterPhoto.setVisibility(View.VISIBLE);
                    hasAnyPhoto = true;
                } else {
                    layoutAfterPhoto.setVisibility(View.GONE);
                }
            } else {
                layoutAfterPhoto.setVisibility(View.GONE);
            }
            
            // Show thumbnails layout if has any photo
            layoutPhotoThumbnails.setVisibility(hasAnyPhoto ? View.VISIBLE : View.GONE);
        }
    }
}
