package com.example.tms.routes;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tms.model.TransportStop;
import com.example.tms.R;

import java.util.ArrayList;
import java.util.List;

public class TransportStopAdapter extends RecyclerView.Adapter<TransportStopAdapter.StopViewHolder> {

    public interface OnStopActionListener {
        void onView(TransportStop stop);
        void onEdit(TransportStop stop, int position);
        void onDelete(TransportStop stop, int position);
    }

    private final List<TransportStop> stopList;
    private final List<TransportStop> fullList;
    private final OnStopActionListener listener;

    public TransportStopAdapter(List<TransportStop> stopList, OnStopActionListener listener) {
        this.stopList = stopList;
        this.fullList = new ArrayList<>(stopList);
        this.listener = listener;
    }

    @NonNull
    @Override
    public StopViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transport_stop, parent, false);
        return new StopViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StopViewHolder holder, int position) {
        TransportStop stop = stopList.get(position);
        holder.tvSrNo.setText(String.valueOf(position + 1));
        holder.tvStopName.setText(stop.getStopName());
        holder.tvRoute.setText(stop.getRoute());
        holder.tvSequence.setText(String.valueOf(stop.getSequence()));
        holder.tvLocation.setText(stop.getLocation());
        holder.tvArea.setText(stop.getArea());
        holder.tvStatus.setText(stop.getStatus());

        if ("Active".equalsIgnoreCase(stop.getStatus())) {
            holder.tvStatus.setBackgroundColor(Color.parseColor("#2E7D32"));
        } else {
            holder.tvStatus.setBackgroundColor(Color.parseColor("#EF6C00"));
        }

        holder.btnViewStop.setOnClickListener(v -> listener.onView(stop));
        holder.btnEditStop.setOnClickListener(v -> listener.onEdit(stop, position));
        holder.btnDeleteStop.setOnClickListener(v -> listener.onDelete(stop, position));
    }

    @Override
    public int getItemCount() {
        return stopList.size();
    }

    public void addStop(TransportStop stop) {
        fullList.add(stop);
        stopList.add(stop);
        notifyItemInserted(stopList.size() - 1);
    }

    public void updateStop(int position, TransportStop updated) {
        stopList.set(position, updated);
        for (int i = 0; i < fullList.size(); i++) {
            if (fullList.get(i).getId() == updated.getId()) {
                fullList.set(i, updated);
                break;
            }
        }
        notifyItemChanged(position);
    }

    public void removeStop(int position) {
        TransportStop removed = stopList.remove(position);
        fullList.remove(removed);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position, stopList.size());
    }

    public void filter(String query) {
        String q = query.toLowerCase().trim();
        stopList.clear();
        if (q.isEmpty()) {
            stopList.addAll(fullList);
        } else {
            for (TransportStop s : fullList) {
                if (s.getStopName().toLowerCase().contains(q)
                        || s.getRoute().toLowerCase().contains(q)
                        || s.getLocation().toLowerCase().contains(q)
                        || s.getArea().toLowerCase().contains(q)
                        || s.getStatus().toLowerCase().contains(q)) {
                    stopList.add(s);
                }
            }
        }
        notifyDataSetChanged();
    }

    static class StopViewHolder extends RecyclerView.ViewHolder {
        TextView tvSrNo, tvStopName, tvRoute, tvSequence, tvLocation, tvArea, tvStatus;
        ImageButton btnViewStop, btnEditStop, btnDeleteStop;

        StopViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSrNo = itemView.findViewById(R.id.tvSrNo);
            tvStopName = itemView.findViewById(R.id.tvStopName);
            tvRoute = itemView.findViewById(R.id.tvRoute);
            tvSequence = itemView.findViewById(R.id.tvSequence);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvArea = itemView.findViewById(R.id.tvArea);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnViewStop = itemView.findViewById(R.id.btnViewStop);
            btnEditStop = itemView.findViewById(R.id.btnEditStop);
            btnDeleteStop = itemView.findViewById(R.id.btnDeleteStop);
        }
    }
}
