package com.example.tms.maintenance;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tms.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class VehicleLogAdapter extends RecyclerView.Adapter<VehicleLogAdapter.LogViewHolder> {

    public interface OnLogActionListener {
        void onView(VehicleLogEntry log);
        void onEdit(VehicleLogEntry log, int position);
        void onDelete(VehicleLogEntry log, int position);
        void onPrint(VehicleLogEntry log);
    }

    private final List<VehicleLogEntry> list;
    private final List<VehicleLogEntry> fullList;
    private final OnLogActionListener listener;

    public VehicleLogAdapter(List<VehicleLogEntry> list, OnLogActionListener listener) {
        this.list = list;
        this.fullList = new ArrayList<>(list);
        this.listener = listener;
    }

    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_vehicle_log, parent, false);
        return new LogViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
        VehicleLogEntry item = list.get(position);
        holder.tvSrNo.setText(String.valueOf(position + 1));
        holder.tvVehicle.setText(item.getVehicleReg());
        holder.tvDate.setText(item.getLogDate());
        holder.tvVendor.setText(item.getVendorName());
        holder.tvType.setText(item.getLogType());
        holder.tvDetails.setText(item.getDetails());

        setLogTypeBadgeColor(holder.tvType, item.getLogType());

        holder.btnPrint.setOnClickListener(v -> listener.onPrint(item));
        holder.btnView.setOnClickListener(v -> listener.onView(item));
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(item, position));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(item, position));
    }

    private void setLogTypeBadgeColor(TextView tv, String type) {
        if (type == null) type = "";
        switch (type.toLowerCase()) {
            case "fuel":
                tv.setBackgroundColor(Color.parseColor("#0284C7"));
                break;
            case "repair":
                tv.setBackgroundColor(Color.parseColor("#D97706"));
                break;
            case "engine oil":
                tv.setBackgroundColor(Color.parseColor("#059669"));
                break;
            case "tyres":
                tv.setBackgroundColor(Color.parseColor("#4B5563"));
                break;
            case "battery":
                tv.setBackgroundColor(Color.parseColor("#7C3AED"));
                break;
            default:
                tv.setBackgroundColor(Color.parseColor("#241663"));
                break;
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public void addLog(VehicleLogEntry item) {
        fullList.add(0, item);
        list.add(0, item);
        notifyItemInserted(0);
    }

    public void updateLog(int position, VehicleLogEntry updated) {
        list.set(position, updated);
        for (int i = 0; i < fullList.size(); i++) {
            if (fullList.get(i).getId() == updated.getId()) {
                fullList.set(i, updated);
                break;
            }
        }
        notifyItemChanged(position);
    }

    public void removeLog(int position) {
        VehicleLogEntry removed = list.remove(position);
        fullList.remove(removed);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position, list.size());
    }

    public void applyFilters(String query, String selectedVehicle, String categoryFilter, boolean groupByVehicle) {
        String q = query == null ? "" : query.toLowerCase().trim();
        list.clear();

        for (VehicleLogEntry item : fullList) {
            boolean matchesSearch = q.isEmpty()
                    || item.getVehicleReg().toLowerCase().contains(q)
                    || item.getVendorName().toLowerCase().contains(q)
                    || item.getLogType().toLowerCase().contains(q)
                    || item.getDetails().toLowerCase().contains(q)
                    || item.getLogDate().toLowerCase().contains(q);

            boolean matchesVehicle = selectedVehicle == null
                    || "All Vehicles".equalsIgnoreCase(selectedVehicle)
                    || item.getVehicleReg().equalsIgnoreCase(selectedVehicle);

            boolean matchesCategory = categoryFilter == null
                    || "All".equalsIgnoreCase(categoryFilter)
                    || item.getLogType().equalsIgnoreCase(categoryFilter);

            if (matchesSearch && matchesVehicle && matchesCategory) {
                list.add(item);
            }
        }

        if (groupByVehicle) {
            Collections.sort(list, Comparator.comparing(VehicleLogEntry::getVehicleReg));
        }

        notifyDataSetChanged();
    }

    static class LogViewHolder extends RecyclerView.ViewHolder {
        TextView tvSrNo, tvVehicle, tvDate, tvVendor, tvType, tvDetails;
        ImageButton btnPrint, btnView, btnEdit, btnDelete;

        LogViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSrNo = itemView.findViewById(R.id.tvLogSrNo);
            tvVehicle = itemView.findViewById(R.id.tvLogVehicleReg);
            tvDate = itemView.findViewById(R.id.tvLogDate);
            tvVendor = itemView.findViewById(R.id.tvLogVendorName);
            tvType = itemView.findViewById(R.id.tvLogTypeBadge);
            tvDetails = itemView.findViewById(R.id.tvLogDetails);
            btnPrint = itemView.findViewById(R.id.btnPrintLog);
            btnView = itemView.findViewById(R.id.btnViewLog);
            btnEdit = itemView.findViewById(R.id.btnEditLog);
            btnDelete = itemView.findViewById(R.id.btnDeleteLog);
        }
    }
}
