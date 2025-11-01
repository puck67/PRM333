package com.example.prm.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm.R;
import com.example.prm.models.Vehicle;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VehicleSelectionAdapter extends RecyclerView.Adapter<VehicleSelectionAdapter.ViewHolder> {
    private List<Vehicle> vehicles = new ArrayList<>();
    private OnVehicleClickListener listener;

    public interface OnVehicleClickListener {
        void onVehicleClick(Vehicle vehicle);
    }

    public void setOnVehicleClickListener(OnVehicleClickListener listener) {
        this.listener = listener;
    }

    public void updateVehicles(List<Vehicle> newVehicles) {
        this.vehicles.clear();
        if (newVehicles != null) {
            this.vehicles.addAll(newVehicles);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_vehicle_selection, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Vehicle vehicle = vehicles.get(position);
        holder.bind(vehicle);
    }

    @Override
    public int getItemCount() {
        return vehicles.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final CardView cardView;
        private final TextView tvVin;
        private final TextView tvLicensePlate;
        private final TextView tvDetails;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            tvVin = itemView.findViewById(R.id.tv_vin);
            tvLicensePlate = itemView.findViewById(R.id.tv_license_plate);
            tvDetails = itemView.findViewById(R.id.tv_details);

            cardView.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onVehicleClick(vehicles.get(getAdapterPosition()));
                }
            });
        }

        public void bind(Vehicle vehicle) {
            tvVin.setText("VIN: " + vehicle.getVin());
            tvLicensePlate.setText(vehicle.getLicensePlate());
            
            NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.getDefault());
            String details = vehicle.getColor() + " • " + numberFormat.format(vehicle.getCurrentMileage()) + " km";
            tvDetails.setText(details);
        }
    }
}
