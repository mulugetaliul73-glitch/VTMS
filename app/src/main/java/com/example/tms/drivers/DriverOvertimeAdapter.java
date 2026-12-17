package com.example.tms.drivers;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tms.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DriverOvertimeAdapter extends RecyclerView.Adapter<DriverOvertimeAdapter.OvertimeViewHolder> {

    public interface OnOvertimeActionListener {
        void onEditOvertime(DriverOvertimeRecord record);
        void onDeleteOvertime(DriverOvertimeRecord record);
    }

    private final List<DriverOvertimeRecord> items = new ArrayList<>();
    private final OnOvertimeActionListener listener;

    public DriverOvertimeAdapter(OnOvertimeActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<DriverOvertimeRecord> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OvertimeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_driver_overtime, parent, false);
        return new OvertimeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OvertimeViewHolder holder, int position) {
        DriverOvertimeRecord r = items.get(position);
        holder.tvDriverDate.setText(r.getDriverName() + "  •  " + r.getDate());
        holder.tvBreakdown.setText(String.format(
                Locale.US,
                "Scheduled: %.1fh | Actual: %.1fh | Overtime: %.1fh",
                r.getScheduledHours(), r.getActualHours(), r.getOvertimeHours()
        ));
        holder.tvStatus.setText("Status: " + r.getStatus());

        holder.btnEdit.setOnClickListener(v -> listener.onEditOvertime(r));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteOvertime(r));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class OvertimeViewHolder extends RecyclerView.ViewHolder {
        final TextView tvDriverDate;
        final TextView tvBreakdown;
        final TextView tvStatus;
        final Button btnEdit;
        final Button btnDelete;

        OvertimeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDriverDate = itemView.findViewById(R.id.tvOvertimeDriverDate);
            tvBreakdown = itemView.findViewById(R.id.tvOvertimeHoursBreakdown);
            tvStatus = itemView.findViewById(R.id.tvOvertimeStatus);
            btnEdit = itemView.findViewById(R.id.btnEditOvertime);
            btnDelete = itemView.findViewById(R.id.btnDeleteOvertime);
        }
    }
}
