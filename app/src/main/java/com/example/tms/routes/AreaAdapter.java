package com.example.tms.routes;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tms.model.Area;
import com.example.tms.R;

import java.util.ArrayList;
import java.util.List;

public class AreaAdapter extends RecyclerView.Adapter<AreaAdapter.AreaViewHolder> {

    public interface OnAreaActionListener {
        void onView(Area area);
        void onEdit(Area area, int position);
        void onDelete(Area area, int position);
    }

    private final List<Area> areaList;
    private final List<Area> fullList;
    private final OnAreaActionListener listener;

    public AreaAdapter(List<Area> areaList, OnAreaActionListener listener) {
        this.areaList = areaList;
        this.fullList = new ArrayList<>(areaList);
        this.listener = listener;
    }

    @NonNull
    @Override
    public AreaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_area, parent, false);
        return new AreaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AreaViewHolder holder, int position) {
        Area area = areaList.get(position);
        holder.tvSrNo.setText(String.valueOf(position + 1));
        holder.tvAreaName.setText(area.getAreaName());
        holder.tvStatus.setText(area.getStatus());

        if ("Active".equalsIgnoreCase(area.getStatus())) {
            holder.tvStatus.setBackgroundColor(Color.parseColor("#2E7D32"));
        } else {
            holder.tvStatus.setBackgroundColor(Color.parseColor("#EF6C00"));
        }

        holder.btnView.setOnClickListener(v -> listener.onView(area));
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(area, position));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(area, position));
    }

    @Override
    public int getItemCount() {
        return areaList.size();
    }

    public void addArea(Area area) {
        fullList.add(area);
        areaList.add(area);
        notifyItemInserted(areaList.size() - 1);
    }

    public void updateArea(int position, Area updatedArea) {
        areaList.set(position, updatedArea);
        for (int i = 0; i < fullList.size(); i++) {
            if (fullList.get(i).getId() == updatedArea.getId()) {
                fullList.set(i, updatedArea);
                break;
            }
        }
        notifyItemChanged(position);
    }

    public void removeArea(int position) {
        Area removed = areaList.remove(position);
        fullList.remove(removed);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position, areaList.size());
    }

    public void filter(String query) {
        String lower = query.toLowerCase().trim();
        areaList.clear();
        if (lower.isEmpty()) {
            areaList.addAll(fullList);
        } else {
            for (Area a : fullList) {
                if (a.getAreaName().toLowerCase().contains(lower)
                        || a.getStatus().toLowerCase().contains(lower)) {
                    areaList.add(a);
                }
            }
        }
        notifyDataSetChanged();
    }

    static class AreaViewHolder extends RecyclerView.ViewHolder {
        TextView tvSrNo, tvAreaName, tvStatus;
        ImageButton btnView, btnEdit, btnDelete;

        AreaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSrNo = itemView.findViewById(R.id.tvSrNo);
            tvAreaName = itemView.findViewById(R.id.tvAreaName);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnView = itemView.findViewById(R.id.btnView);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
