package com.example.tms.routes;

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

public class TransportRouteAdapter extends RecyclerView.Adapter<TransportRouteAdapter.RouteViewHolder> {

    public interface OnRouteActionListener {
        void onViewRoute(TransportRoute route);
        void onEditRoute(TransportRoute route);
        void onDeleteRoute(TransportRoute route);
    }

    private final List<TransportRoute> items = new ArrayList<>();
    private final OnRouteActionListener listener;

    public TransportRouteAdapter(OnRouteActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<TransportRoute> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RouteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transport_route, parent, false);
        return new RouteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RouteViewHolder holder, int position) {
        TransportRoute route = items.get(position);
        holder.tvRouteName.setText("Route Name: " + route.getRouteName());
        holder.tvStartLocation.setText("Start Location: " + route.getStartLocation());
        holder.tvEndLocation.setText("End Location: " + route.getEndLocation());

        holder.btnView.setOnClickListener(v -> listener.onViewRoute(route));
        holder.btnEdit.setOnClickListener(v -> listener.onEditRoute(route));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteRoute(route));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class RouteViewHolder extends RecyclerView.ViewHolder {
        final TextView tvRouteName;
        final TextView tvStartLocation;
        final TextView tvEndLocation;
        final Button btnView;
        final Button btnEdit;
        final Button btnDelete;

        RouteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRouteName = itemView.findViewById(R.id.tvRouteName);
            tvStartLocation = itemView.findViewById(R.id.tvStartLocation);
            tvEndLocation = itemView.findViewById(R.id.tvEndLocation);
            btnView = itemView.findViewById(R.id.btnViewRoute);
            btnEdit = itemView.findViewById(R.id.btnEditRoute);
            btnDelete = itemView.findViewById(R.id.btnDeleteRoute);
        }
    }
}
