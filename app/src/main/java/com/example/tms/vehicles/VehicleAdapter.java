package com.example.tms.vehicles;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tms.R;

import java.util.ArrayList;
import java.util.List;

public class VehicleAdapter extends RecyclerView.Adapter<VehicleAdapter.VehicleViewHolder> {

    public interface OnVehicleActionListener {
        void onViewVehicle(VehicleRecord vehicle);
        void onEditVehicle(VehicleRecord vehicle);
    }

    private final List<VehicleRecord> items = new ArrayList<>();
    private final OnVehicleActionListener listener;

    public VehicleAdapter(OnVehicleActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<VehicleRecord> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VehicleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_vehicle_record, parent, false);
        return new VehicleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VehicleViewHolder holder, int position) {
        VehicleRecord item = items.get(position);
        holder.ivVehicleImage.setImageResource(item.getImageResId());
        holder.tvRegistrationNumber.setText("Registration Number: " + item.getRegistrationNumber());
        holder.tvMakeAndModel.setText("Make & Model: " + item.getMakeAndModel());
        holder.tvFuelType.setText("Fuel Type: " + item.getFuelType());
        holder.tvStatus.setText("Status: " + item.getStatus());
        holder.tvVehiclePass.setText("Vehicle Pass: " + item.getVehiclePassCode());

        holder.btnViewVehicle.setOnClickListener(v -> listener.onViewVehicle(item));
        holder.btnEditVehicle.setOnClickListener(v -> listener.onEditVehicle(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VehicleViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivVehicleImage;
        final TextView tvRegistrationNumber;
        final TextView tvMakeAndModel;
        final TextView tvFuelType;
        final TextView tvStatus;
        final TextView tvVehiclePass;
        final Button btnViewVehicle;
        final Button btnEditVehicle;

        VehicleViewHolder(@NonNull View itemView) {
            super(itemView);
            ivVehicleImage = itemView.findViewById(R.id.ivVehicleImage);
            tvRegistrationNumber = itemView.findViewById(R.id.tvRegistrationNumber);
            tvMakeAndModel = itemView.findViewById(R.id.tvMakeAndModel);
            tvFuelType = itemView.findViewById(R.id.tvFuelType);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvVehiclePass = itemView.findViewById(R.id.tvVehiclePass);
            btnViewVehicle = itemView.findViewById(R.id.btnViewVehicle);
            btnEditVehicle = itemView.findViewById(R.id.btnEditVehicle);
        }
    }
}
