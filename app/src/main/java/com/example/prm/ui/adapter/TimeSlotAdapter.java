package com.example.prm.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm.R;
import com.example.prm.models.TimeSlot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TimeSlotAdapter extends RecyclerView.Adapter<TimeSlotAdapter.ViewHolder> {
    private List<TimeSlot> timeSlots = new ArrayList<>();
    private OnTimeSlotClickListener listener;
    private int selectedPosition = -1;
    private String selectedDate; // yyyy-MM-dd

    public interface OnTimeSlotClickListener {
        void onTimeSlotClick(TimeSlot timeSlot);
    }

    public void setOnTimeSlotClickListener(OnTimeSlotClickListener listener) {
        this.listener = listener;
    }

    public void updateTimeSlots(List<TimeSlot> newTimeSlots) {
        this.timeSlots.clear();
        if (newTimeSlots != null) {
            this.timeSlots.addAll(newTimeSlots);
        }
        selectedPosition = -1;
        notifyDataSetChanged();
    }
    
    public void setSelectedDate(String date) {
        this.selectedDate = date;
    }
    
    private boolean isSlotPassed(TimeSlot timeSlot) {
        if (selectedDate == null || timeSlot.getSlotTime() == null) return false;
        
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date slotDate = dateFormat.parse(selectedDate);
            Date today = new Date();
            
            // Nếu slot là ngày mai trở đi -> chưa qua
            Calendar slotCal = Calendar.getInstance();
            Calendar todayCal = Calendar.getInstance();
            slotCal.setTime(slotDate);
            todayCal.setTime(today);
            
            if (slotCal.get(Calendar.YEAR) > todayCal.get(Calendar.YEAR) ||
                slotCal.get(Calendar.DAY_OF_YEAR) > todayCal.get(Calendar.DAY_OF_YEAR)) {
                return false; // Slot trong tương lai
            }
            
            // Nếu là hôm nay, check giờ
            if (slotCal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
                slotCal.get(Calendar.DAY_OF_YEAR) == todayCal.get(Calendar.DAY_OF_YEAR)) {
                
                // Parse slot time (8:00 SA, 2:30 CH, etc.)
                String timeStr = timeSlot.getSlotTime();
                String[] parts = timeStr.split(" ");
                if (parts.length < 2) return false;
                
                String[] timeParts = parts[0].split(":");
                if (timeParts.length < 2) return false;
                
                int hour = Integer.parseInt(timeParts[0]);
                int minute = Integer.parseInt(timeParts[1]);
                
                // Convert SA/CH to 24h
                if (parts[1].equals("CH") && hour != 12) {
                    hour += 12;
                } else if (parts[1].equals("SA") && hour == 12) {
                    hour = 0;
                }
                
                Calendar now = Calendar.getInstance();
                int nowHour = now.get(Calendar.HOUR_OF_DAY);
                int nowMinute = now.get(Calendar.MINUTE);
                
                // Check nếu slot đã qua giờ hiện tại
                if (hour < nowHour || (hour == nowHour && minute <= nowMinute)) {
                    return true;
                }
            }
            
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_time_slot, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TimeSlot timeSlot = timeSlots.get(position);
        holder.bind(timeSlot, position == selectedPosition);
    }

    @Override
    public int getItemCount() {
        return timeSlots.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final CardView cardView;
        private final TextView tvTime;
        private final TextView tvStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvStatus = itemView.findViewById(R.id.tv_status);

            cardView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    TimeSlot timeSlot = timeSlots.get(position);
                    // Check available và chưa qua giờ
                    if (timeSlot.isAvailable() && !isSlotPassed(timeSlot)) {
                        selectedPosition = position;
                        notifyDataSetChanged();
                        if (listener != null) {
                            listener.onTimeSlotClick(timeSlot);
                        }
                    }
                }
            });
        }

        public void bind(TimeSlot timeSlot, boolean isSelected) {
            tvTime.setText(timeSlot.getDisplayTime());
            
            boolean isPassed = isSlotPassed(timeSlot);
            
            if (isPassed) {
                // Slot đã qua giờ
                cardView.setCardBackgroundColor(ContextCompat.getColor(itemView.getContext(), android.R.color.darker_gray));
                tvTime.setTextColor(ContextCompat.getColor(itemView.getContext(), android.R.color.white));
                tvStatus.setVisibility(View.VISIBLE);
                tvStatus.setText("Đã qua");
                tvStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), android.R.color.white));
                cardView.setEnabled(false);
                cardView.setAlpha(0.4f);
            } else if (!timeSlot.isAvailable()) {
                // Slot not available
                cardView.setCardBackgroundColor(ContextCompat.getColor(itemView.getContext(), android.R.color.darker_gray));
                tvTime.setTextColor(ContextCompat.getColor(itemView.getContext(), android.R.color.white));
                tvStatus.setVisibility(View.VISIBLE);
                tvStatus.setText("Đã đặt");
                tvStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), android.R.color.white));
                cardView.setEnabled(false);
                cardView.setAlpha(0.5f);
            } else if (isSelected) {
                // Selected slot
                cardView.setCardBackgroundColor(ContextCompat.getColor(itemView.getContext(), R.color.primary_color));
                tvTime.setTextColor(ContextCompat.getColor(itemView.getContext(), android.R.color.white));
                tvStatus.setVisibility(View.VISIBLE);
                tvStatus.setText("Đã chọn");
                tvStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), android.R.color.white));
                cardView.setEnabled(true);
                cardView.setAlpha(1.0f);
            } else {
                // Available slot - hiển thị số lượng tech available
                cardView.setCardBackgroundColor(ContextCompat.getColor(itemView.getContext(), android.R.color.white));
                tvTime.setTextColor(ContextCompat.getColor(itemView.getContext(), android.R.color.black));
                tvStatus.setVisibility(View.VISIBLE);
                tvStatus.setText("Còn " + timeSlot.getAvailabilityDisplay());
                tvStatus.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.primary_color));
                cardView.setEnabled(true);
                cardView.setAlpha(1.0f);
            }
        }
    }
}
