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

public class FleetVehicleAdapter extends RecyclerView.Adapter<FleetVehicleAdapter.FleetViewHolder> {

    public interface OnFleetActionListener {
        void onView(VehicleFleetItem item);
        void onEdit(VehicleFleetItem item);
        void onDelete(VehicleFleetItem item);
    }

    private final List<VehicleFleetItem> items = new ArrayList<>();
    private final OnFleetActionListener listener;

    public FleetVehicleAdapter(OnFleetActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<VehicleFleetItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FleetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_fleet_vehicle, parent, false);
        return new FleetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FleetViewHolder holder, int position) {
        VehicleFleetItem item = items.get(position);
        holder.ivThumb.setImageResource(item.getImageResId());
        holder.tvSrAndReg.setText("#" + (position + 1) + " | Reg: " + item.getRegistrationNumber() + " (" + item.getVehicleType() + ")");
        holder.tvMakeModelFuel.setText("Make: " + item.getMake() + " | Model: " + item.getModel() + " | Fuel: " + item.getFuelType());
        holder.tvStatusAndPass.setText("Status: " + item.getStatus() + " | Pass: " + item.getVehiclePassCode());

        holder.btnActionView.setOnClickListener(v -> listener.onView(item));
        holder.btnActionEdit.setOnClickListener(v -> listener.onEdit(item));
        holder.btnActionDelete.setOnClickListener(v -> listener.onDelete(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class FleetViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivThumb;
        final TextView tvSrAndReg;
        final TextView tvMakeModelFuel;
        final TextView tvStatusAndPass;
        final Button btnActionView;
        final Button btnActionEdit;
        final Button btnActionDelete;

        FleetViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumb = itemView.findViewById(R.id.ivThumb);
            tvSrAndReg = itemView.findViewById(R.id.tvSrAndReg);
            tvMakeModelFuel = itemView.findViewById(R.id.tvMakeModelFuel);
            tvStatusAndPass = itemView.findViewById(R.id.tvStatusAndPass);
            btnActionView = itemView.findViewById(R.id.btnActionView);
            btnActionEdit = itemView.findViewById(R.id.btnActionEdit);
            btnActionDelete = itemView.findViewById(R.id.btnActionDelete);
        }
    }
}
