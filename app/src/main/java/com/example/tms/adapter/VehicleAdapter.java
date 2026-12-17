package com.example.tms.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tms.R;
import com.example.tms.model.Vehicle;

import java.util.ArrayList;
import java.util.List;

public class VehicleAdapter extends RecyclerView.Adapter<VehicleAdapter.VehicleViewHolder> {

    public interface OnVehicleActionListener {
        void onPassClick(Vehicle vehicle);
        void onEditClick(Vehicle vehicle);
        void onDeleteClick(Vehicle vehicle);
    }

    private final List<Vehicle> items = new ArrayList<>();
    private final OnVehicleActionListener listener;

    public VehicleAdapter(OnVehicleActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Vehicle> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VehicleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_vehicle, parent, false);
        return new VehicleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VehicleViewHolder holder, int position) {
        Vehicle v = items.get(position);
        holder.tvRegMakeModel.setText(v.getRegistrationNumber() + " • " + v.getMake() + " " + v.getModel());
        holder.tvTypeFuelCap.setText(v.getVehicleType() + " | " + v.getFuelType() + " | Capacity: " + v.getCapacity());

        String ownerText = (v.getOwnerName() != null && !v.getOwnerName().isEmpty())
                ? " • Owner: " + v.getOwnerName() : "";
        holder.tvStatusOwner.setText("Status: " + v.getStatus() + ownerText);

        holder.btnPass.setOnClickListener(view -> listener.onPassClick(v));
        holder.btnEdit.setOnClickListener(view -> listener.onEditClick(v));
        holder.btnDelete.setOnClickListener(view -> listener.onDeleteClick(v));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VehicleViewHolder extends RecyclerView.ViewHolder {
        TextView tvRegMakeModel, tvTypeFuelCap, tvStatusOwner;
        Button btnPass, btnEdit, btnDelete;

        VehicleViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRegMakeModel = itemView.findViewById(R.id.tvRegMakeModel);
            tvTypeFuelCap = itemView.findViewById(R.id.tvTypeFuelCap);
            tvStatusOwner = itemView.findViewById(R.id.tvStatusOwner);
            btnPass = itemView.findViewById(R.id.btnPass);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}