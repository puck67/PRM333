package com.example.prm.ui.technician;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm.R;
import com.example.prm.models.TechnicianBooking;
import com.google.android.material.chip.Chip;

import java.util.List;

public class TechnicianBookingAdapter extends RecyclerView.Adapter<TechnicianBookingAdapter.ViewHolder> {
    
    private List<TechnicianBooking> bookings;
    private final OnBookingClickListener listener;
    
    public interface OnBookingClickListener {
        void onBookingClick(TechnicianBooking booking);
    }
    
    public TechnicianBookingAdapter(List<TechnicianBooking> bookings, OnBookingClickListener listener) {
        this.bookings = bookings;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_technician_booking, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TechnicianBooking booking = bookings.get(position);
        holder.bind(booking);
    }
    
    @Override
    public int getItemCount() {
        return bookings.size();
    }
    
    public void updateData(List<TechnicianBooking> newBookings) {
        this.bookings = newBookings;
        notifyDataSetChanged();
    }
    
    class ViewHolder extends RecyclerView.ViewHolder {
        private final CardView cardView;
        private final TextView tvBookingCode;
        private final TextView tvCustomerName;
        private final TextView tvCustomerPhone;
        private final TextView tvServiceName;
        private final TextView tvVehiclePlate;
        private final TextView tvSlotTime;
        private final Chip chipStatus;
        
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            tvBookingCode = itemView.findViewById(R.id.tvBookingCode);
            tvCustomerName = itemView.findViewById(R.id.tvCustomerName);
            tvCustomerPhone = itemView.findViewById(R.id.tvCustomerPhone);
            tvServiceName = itemView.findViewById(R.id.tvServiceName);
            tvVehiclePlate = itemView.findViewById(R.id.tvVehiclePlate);
            tvSlotTime = itemView.findViewById(R.id.tvSlotTime);
            chipStatus = itemView.findViewById(R.id.chipStatus);
        }
        
        void bind(TechnicianBooking booking) {
            // Set booking code
            String bookingCode = booking.getBookingCode();
            if (bookingCode == null || bookingCode.isEmpty()) {
                bookingCode = String.format("BK%04d", booking.getBookingId());
            }
            tvBookingCode.setText(bookingCode);
            
            // Set customer info
            tvCustomerName.setText(booking.getCustomerName());
            tvCustomerPhone.setText(booking.getCustomerPhone());
            
            // Set service info
            tvServiceName.setText(booking.getServiceName());
            tvVehiclePlate.setText(booking.getVehiclePlate());
            tvSlotTime.setText(booking.getSlotTime());
            
            // Set status chip
            chipStatus.setText(booking.getStatusVietnamese());
            chipStatus.setChipBackgroundColor(ColorStateList.valueOf(booking.getStatusColor()));
            
            // Set click listener
            cardView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onBookingClick(booking);
                }
            });
        }
    }
}
