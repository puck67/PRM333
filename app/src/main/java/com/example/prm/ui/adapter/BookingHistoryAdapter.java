package com.example.prm.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm.R;
import com.example.prm.models.BookingHistoryListResponse;

import java.util.List;

public class BookingHistoryAdapter extends RecyclerView.Adapter<BookingHistoryAdapter.ViewHolder> {

    private Context context;
    private List<BookingHistoryListResponse.BookingHistorySummary> bookings;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(BookingHistoryListResponse.BookingHistorySummary booking);
    }

    public BookingHistoryAdapter(Context context, List<BookingHistoryListResponse.BookingHistorySummary> bookings) {
        this.context = context;
        this.bookings = bookings;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_booking_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BookingHistoryListResponse.BookingHistorySummary booking = bookings.get(position);

        holder.tvBookingId.setText("#" + booking.getBookingId());
        holder.tvServiceName.setText(booking.getServiceName() != null ? booking.getServiceName() : "N/A");
        holder.tvCenterName.setText(booking.getCenterName() != null ? booking.getCenterName() : "N/A");
        holder.tvBookingDate.setText(booking.getBookingDate() != null ? booking.getBookingDate() : "N/A");
        holder.tvTimeSlot.setText(booking.getTimeSlotInfo() != null ? 
            booking.getTimeSlotInfo().getTimeRange() : "N/A");

        // Vehicle info
        if (booking.getVehicleInfo() != null) {
            holder.tvVehicle.setText(booking.getVehicleInfo().getDisplayName());
        } else {
            holder.tvVehicle.setText("N/A");
        }

        // Status
        holder.tvStatus.setText(booking.getStatusDisplay());
        holder.tvStatus.setTextColor(booking.getStatusColor());

        // Cost - For summary view, we don't have cost info
        holder.tvCost.setVisibility(View.GONE);

        // Click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(booking);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvBookingId, tvServiceName, tvCenterName, tvBookingDate;
        TextView tvTimeSlot, tvVehicle, tvStatus, tvCost;

        ViewHolder(View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.card_view);
            tvBookingId = itemView.findViewById(R.id.tv_booking_id);
            tvServiceName = itemView.findViewById(R.id.tv_service_name);
            tvCenterName = itemView.findViewById(R.id.tv_center_name);
            tvBookingDate = itemView.findViewById(R.id.tv_booking_date);
            tvTimeSlot = itemView.findViewById(R.id.tv_time_slot);
            tvVehicle = itemView.findViewById(R.id.tv_vehicle);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvCost = itemView.findViewById(R.id.tv_cost);
        }
    }
}
