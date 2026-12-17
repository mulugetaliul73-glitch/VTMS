package com.example.tms.vehicles;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tms.R;
import com.example.tms.model.VehicleSale;

import java.util.List;
import java.util.Locale;

public class VehicleSalesAdapter extends RecyclerView.Adapter<VehicleSalesAdapter.SaleViewHolder> {

    public interface OnSaleActionListener {
        void onView(VehicleSale sale);
        void onEdit(VehicleSale sale, int position);
        void onDelete(VehicleSale sale, int position);
    }

    private final List<VehicleSale> list;
    private final OnSaleActionListener listener;

    public VehicleSalesAdapter(List<VehicleSale> list, OnSaleActionListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SaleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_vehicle_sale, parent, false);
        return new SaleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SaleViewHolder holder, int position) {
        VehicleSale sale = list.get(position);
        holder.tvSrNo.setText(String.valueOf(position + 1));
        holder.tvVehicle.setText(sale.getVehicleId());
        holder.tvDate.setText(sale.getSaleDate() != null ? sale.getSaleDate() : "12/10/2026");
        holder.tvPrice.setText(String.format(Locale.US, "Rs. %.2f", sale.getSalePrice()));
        holder.tvBuyer.setText(sale.getBuyerName());
        holder.tvNotes.setText(sale.getNotes() != null ? sale.getNotes() : "Vehicle Sale Record");

        if (listener != null) {
            holder.btnView.setOnClickListener(v -> listener.onView(sale));
            holder.btnEdit.setOnClickListener(v -> listener.onEdit(sale, position));
            holder.btnDelete.setOnClickListener(v -> listener.onDelete(sale, position));
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class SaleViewHolder extends RecyclerView.ViewHolder {
        TextView tvSrNo, tvVehicle, tvDate, tvPrice, tvBuyer, tvNotes;
        ImageButton btnView, btnEdit, btnDelete;

        SaleViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSrNo = itemView.findViewById(R.id.tvSaleSrNo);
            tvVehicle = itemView.findViewById(R.id.tvSaleVehicle);
            tvDate = itemView.findViewById(R.id.tvSaleDate);
            tvPrice = itemView.findViewById(R.id.tvSalePrice);
            tvBuyer = itemView.findViewById(R.id.tvSaleBuyer);
            tvNotes = itemView.findViewById(R.id.tvSaleNotes);
            btnView = itemView.findViewById(R.id.btnViewSale);
            btnEdit = itemView.findViewById(R.id.btnEditSale);
            btnDelete = itemView.findViewById(R.id.btnDeleteSale);
        }
    }
}
