package com.example.tms.requests;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tms.R;
import com.example.tms.model.VehicleRequest;

import java.util.List;
import java.util.Locale;

public class VehicleRequestsAdapter extends RecyclerView.Adapter<VehicleRequestsAdapter.RequestViewHolder> {

    public interface OnRequestActionListener {
        void onApprove(VehicleRequest request, int position);
        void onReject(VehicleRequest request, int position);
        void onViewRemarks(VehicleRequest request);
    }

    private final List<VehicleRequest> list;
    private final OnRequestActionListener listener;

    public VehicleRequestsAdapter(List<VehicleRequest> list, OnRequestActionListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_vehicle_request, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        VehicleRequest req = list.get(position);
        holder.tvDestination.setText(String.format(Locale.US, "Trip to %s", req.getDestination()));
        holder.tvReqId.setText(String.format(Locale.US, "Req #%s", req.getRequestId()));
        holder.tvPassenger.setText(String.format(Locale.US, "Passenger: %s", req.getRequesterId() != null ? req.getRequesterId() : "Instructor Staff"));
        holder.tvScope.setText(String.format(Locale.US, "Travel Scope: %s", req.isOutsideMultan() ? "Outside Multan" : "Inside Multan"));
        holder.tvStatusBadge.setText(req.getStatus() != null ? req.getStatus() : "PENDING");

        if (listener != null) {
            holder.btnApprove.setOnClickListener(v -> listener.onApprove(req, position));
            holder.btnReject.setOnClickListener(v -> listener.onReject(req, position));
            holder.btnViewRemarks.setOnClickListener(v -> listener.onViewRemarks(req));
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class RequestViewHolder extends RecyclerView.ViewHolder {
        TextView tvDestination, tvReqId, tvPassenger, tvScope, tvStatusBadge;
        Button btnApprove, btnReject, btnViewRemarks;

        RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDestination = itemView.findViewById(R.id.tvReqCardDestination);
            tvReqId = itemView.findViewById(R.id.tvReqCardId);
            tvPassenger = itemView.findViewById(R.id.tvReqCardPassenger);
            tvScope = itemView.findViewById(R.id.tvReqCardScope);
            tvStatusBadge = itemView.findViewById(R.id.tvReqCardStatusBadge);
            btnApprove = itemView.findViewById(R.id.btnApproveRequest);
            btnReject = itemView.findViewById(R.id.btnRejectRequest);
            btnViewRemarks = itemView.findViewById(R.id.btnViewRemarks);
        }
    }
}
