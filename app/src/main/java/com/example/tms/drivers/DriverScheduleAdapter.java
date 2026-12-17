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

public class DriverScheduleAdapter extends RecyclerView.Adapter<DriverScheduleAdapter.ScheduleViewHolder> {

    public interface OnScheduleActionListener {
        void onEditSchedule(DriverShiftSchedule schedule);
        void onDeleteSchedule(DriverShiftSchedule schedule);
    }

    private final List<DriverShiftSchedule> items = new ArrayList<>();
    private final OnScheduleActionListener listener;

    public DriverScheduleAdapter(OnScheduleActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<DriverShiftSchedule> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ScheduleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(com.example.tms.R.layout.item_driver_schedule, parent, false);
        return new ScheduleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ScheduleViewHolder holder, int position) {
        DriverShiftSchedule s = items.get(position);
        holder.tvShiftDate.setText("Date: " + s.getDate());
        holder.tvShiftWindow.setText("Shift Start: " + s.getShiftStart() + "  |  Shift End: " + s.getShiftEnd());
        holder.tvShiftRoute.setText("Route: " + s.getRoute());

        holder.btnEditShift.setOnClickListener(v -> listener.onEditSchedule(s));
        holder.btnDeleteShift.setOnClickListener(v -> listener.onDeleteSchedule(s));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ScheduleViewHolder extends RecyclerView.ViewHolder {
        final TextView tvShiftDate;
        final TextView tvShiftWindow;
        final TextView tvShiftRoute;
        final Button btnEditShift;
        final Button btnDeleteShift;

        ScheduleViewHolder(@NonNull View itemView) {
            super(itemView);
            tvShiftDate = itemView.findViewById(com.example.tms.R.id.tvShiftDate);
            tvShiftWindow = itemView.findViewById(com.example.tms.R.id.tvShiftWindow);
            tvShiftRoute = itemView.findViewById(com.example.tms.R.id.tvShiftRoute);
            btnEditShift = itemView.findViewById(com.example.tms.R.id.btnEditShift);
            btnDeleteShift = itemView.findViewById(com.example.tms.R.id.btnDeleteShift);
        }
    }
}
