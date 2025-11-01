package com.example.prm.ui.admin.technicians;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prm.R;
import com.example.prm.models.admin.TechnicianDetail;

import java.util.List;

public class TechnicianAdapter extends RecyclerView.Adapter<TechnicianAdapter.ViewHolder> {
    
    private List<TechnicianDetail> technicians;

    public TechnicianAdapter(List<TechnicianDetail> technicians) {
        this.technicians = technicians;
    }

    public void updateTechnicians(List<TechnicianDetail> newTechs) {
        this.technicians = newTechs;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_technician, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(technicians.get(position));
    }

    @Override
    public int getItemCount() {
        return technicians.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvSpecialization, tvExperience;

        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_name);
            tvSpecialization = itemView.findViewById(R.id.tv_specialization);
            tvExperience = itemView.findViewById(R.id.tv_experience);
        }

        void bind(TechnicianDetail tech) {
            tvName.setText(tech.getFullName());
            tvSpecialization.setText(tech.getSpecialization());
            tvExperience.setText(tech.getYearsOfExperience() + " năm");
        }
    }
}
