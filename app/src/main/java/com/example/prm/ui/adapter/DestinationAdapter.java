package com.example.prm.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.prm.R;
import com.example.prm.models.Destination;
import com.example.prm.models.Vehicle;
import java.util.ArrayList;
import java.util.List;

public class DestinationAdapter extends RecyclerView.Adapter<DestinationAdapter.DestinationViewHolder> {
    
    private List<Destination> destinations = new ArrayList<>();
    private OnDestinationClickListener onClickListener;
    
    public interface OnDestinationClickListener {
        void onDestinationClick(Destination destination);
        void onSeeMoreClick(Destination destination);
        void onFavoriteClick(Destination destination);
    }
    
    public void setOnClickListener(OnDestinationClickListener listener) {
        this.onClickListener = listener;
    }
    
    public void setDestinations(List<Destination> destinations) {
        this.destinations = destinations;
        notifyDataSetChanged();
    }
    
    // Method to convert vehicles to destinations for UI display
    public void setVehiclesAsDestinations(List<Vehicle> vehicles) {
        destinations.clear();
        if (vehicles != null && !vehicles.isEmpty()) {
            for (Vehicle vehicle : vehicles) {
                destinations.add(new Destination(vehicle));
            }
        } else {
            // Add mock data when no vehicles
            destinations.add(new Destination("Brazil", "Rio de Janeiro", "", 5.0, 143));
            destinations.add(new Destination("Argentina", "Buenos Aires", "", 4.8, 89));
            destinations.add(new Destination("Peru", "Cusco", "", 4.9, 256));
        }
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public DestinationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_destination_card, parent, false);
        return new DestinationViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull DestinationViewHolder holder, int position) {
        Destination destination = destinations.get(position);
        holder.bind(destination);
    }
    
    @Override
    public int getItemCount() {
        return destinations.size();
    }
    
    class DestinationViewHolder extends RecyclerView.ViewHolder {
        private TextView tvCountry, tvDestinationName, tvRating, tvReviews;
        private ImageView ivDestinationImage, ivFavorite;
        private CardView cvSeeMore;
        
        DestinationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCountry = itemView.findViewById(R.id.tvCountry);
            tvDestinationName = itemView.findViewById(R.id.tvDestinationName);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvReviews = itemView.findViewById(R.id.tvReviews);
            ivDestinationImage = itemView.findViewById(R.id.ivDestinationImage);
            ivFavorite = itemView.findViewById(R.id.ivFavorite);
            cvSeeMore = itemView.findViewById(R.id.cvSeeMore);
        }
        
        void bind(Destination destination) {
            tvCountry.setText(destination.getCountry());
            tvDestinationName.setText(destination.getCity());
            tvRating.setText(String.valueOf(destination.getRating()));
            tvReviews.setText(destination.getReviews() + " reviews");
            
            // Set favorite icon
            if (destination.isFavorite()) {
                ivFavorite.setImageResource(R.drawable.ic_heart_filled);
            } else {
                ivFavorite.setImageResource(R.drawable.ic_heart_outline);
            }
            
            // Click listeners
            itemView.setOnClickListener(v -> {
                if (onClickListener != null) {
                    onClickListener.onDestinationClick(destination);
                }
            });
            
            cvSeeMore.setOnClickListener(v -> {
                if (onClickListener != null) {
                    onClickListener.onSeeMoreClick(destination);
                }
            });
            
            ivFavorite.setOnClickListener(v -> {
                destination.setFavorite(!destination.isFavorite());
                notifyItemChanged(getAdapterPosition());
                if (onClickListener != null) {
                    onClickListener.onFavoriteClick(destination);
                }
            });
        }
    }
}
