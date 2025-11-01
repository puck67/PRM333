package com.example.prm.ui.admin.bookings;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm.R;
import com.example.prm.models.admin.BookingDetail;
import com.google.android.material.chip.Chip;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class BookingsAdapter extends RecyclerView.Adapter<BookingsAdapter.ViewHolder> {
    
    private List<BookingDetail> bookings;
    private OnBookingClickListener listener;

    public interface OnBookingClickListener {
        void onBookingClick(BookingDetail booking);
    }

    public BookingsAdapter(List<BookingDetail> bookings) {
        this.bookings = bookings;
    }

    public void setOnBookingClickListener(OnBookingClickListener listener) {
        this.listener = listener;
    }

    public void updateBookings(List<BookingDetail> newBookings) {
        this.bookings = newBookings;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_booking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(bookings.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCode, tvCustomer, tvVehicle, tvService, tvCenter, tvDate;
        Chip chipStatus;

        ViewHolder(View itemView) {
            super(itemView);
            tvCode = itemView.findViewById(R.id.tv_booking_code);
            tvCustomer = itemView.findViewById(R.id.tv_customer_name);
            tvVehicle = itemView.findViewById(R.id.tv_vehicle);
            tvService = itemView.findViewById(R.id.tv_service);
            tvCenter = itemView.findViewById(R.id.tv_center);
            tvDate = itemView.findViewById(R.id.tv_booking_date);
            chipStatus = itemView.findViewById(R.id.chip_status);
        }

        void bind(BookingDetail booking, OnBookingClickListener listener) {
            tvCode.setText(booking.getBookingCode());
            tvCustomer.setText(booking.getCustomerName());
            tvVehicle.setText(booking.getVehicleName());
            tvService.setText(booking.getServiceName());
            tvCenter.setText(booking.getCenterName());
            
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            tvDate.setText(sdf.format(booking.getBookingDate()));
            
            // Status chip
            chipStatus.setText(getStatusText(booking.getStatus()));
            chipStatus.setChipBackgroundColorResource(getStatusColor(booking.getStatus()));
            
            if (listener != null) {
                itemView.setOnClickListener(v -> listener.onBookingClick(booking));
            }
        }
        
        private String getStatusText(String status) {
            switch (status) {
                case "PENDING": return "Chờ xác nhận";
                case "CONFIRMED": return "Đã xác nhận";
                case "IN_PROGRESS": return "Đang xử lý";
                case "COMPLETED": return "Hoàn thành";
                case "CANCELLED": return "Đã hủy";
                default: return status;
            }
        }
        
        private int getStatusColor(String status) {
            switch (status) {
                case "PENDING": return R.color.warning_color;
                case "CONFIRMED": return R.color.admin_primary;
                case "IN_PROGRESS": return R.color.admin_accent;
                case "COMPLETED": return R.color.success_color;
                case "CANCELLED": return R.color.error_color;
                default: return R.color.admin_text_secondary;
            }
        }
    }
}
