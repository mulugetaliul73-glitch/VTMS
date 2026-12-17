package com.example.tms.drivers;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class DriverAdapter extends RecyclerView.Adapter<DriverAdapter.DriverViewHolder> {

    public interface OnDriverActionListener {
        void onViewDriver(DriverRecord driver);
        void onEditDriver(DriverRecord driver);
        void onDeleteDriver(DriverRecord driver);
    }

    private final List<DriverRecord> items = new ArrayList<>();
    private final OnDriverActionListener listener;

    public DriverAdapter(OnDriverActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<DriverRecord> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DriverViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(com.example.tms.R.layout.item_driver_record, parent, false);
        return new DriverViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DriverViewHolder holder, int position) {
        DriverRecord driver = items.get(position);
        holder.tvDriverName.setText("Driver Name: " + driver.getDriverName());
        holder.tvLicenseNumber.setText("License Number: " + driver.getLicenseNumber());
        holder.tvDesignation.setText("Designation: " + driver.getDesignation());
        holder.tvDriverStatus.setText("Status: " + driver.getStatus());
        holder.tvDriverSchedule.setText("Driver Schedule: " + driver.getDriverSchedule());

        holder.btnViewDriver.setOnClickListener(v -> listener.onViewDriver(driver));
        holder.btnEditDriver.setOnClickListener(v -> listener.onEditDriver(driver));
        holder.btnDeleteDriver.setOnClickListener(v -> listener.onDeleteDriver(driver));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class DriverViewHolder extends RecyclerView.ViewHolder {
        final TextView tvDriverName;
        final TextView tvLicenseNumber;
        final TextView tvDesignation;
        final TextView tvDriverStatus;
        final TextView tvDriverSchedule;
        final Button btnViewDriver;
        final Button btnEditDriver;
        final Button btnDeleteDriver;

        DriverViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDriverName = itemView.findViewById(com.example.tms.R.id.tvDriverName);
            tvLicenseNumber = itemView.findViewById(com.example.tms.R.id.tvLicenseNumber);
            tvDesignation = itemView.findViewById(com.example.tms.R.id.tvDesignation);
            tvDriverStatus = itemView.findViewById(com.example.tms.R.id.tvDriverStatus);
            tvDriverSchedule = itemView.findViewById(com.example.tms.R.id.tvDriverSchedule);
            btnViewDriver = itemView.findViewById(com.example.tms.R.id.btnViewDriver);
            btnEditDriver = itemView.findViewById(com.example.tms.R.id.btnEditDriver);
            btnDeleteDriver = itemView.findViewById(com.example.tms.R.id.btnDeleteDriver);
        }
    }
}
