package com.example.tms.routes;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tms.model.RouteAssignment;
import com.example.tms.R;

import java.util.ArrayList;
import java.util.List;

public class RouteAssignmentAdapter extends RecyclerView.Adapter<RouteAssignmentAdapter.AssignmentViewHolder> {

    public interface OnAssignmentActionListener {
        void onView(RouteAssignment assignment);
        void onEdit(RouteAssignment assignment, int position);
        void onDelete(RouteAssignment assignment, int position);
    }

    private final List<RouteAssignment> list;
    private final List<RouteAssignment> fullList;
    private final OnAssignmentActionListener listener;

    public RouteAssignmentAdapter(List<RouteAssignment> list, OnAssignmentActionListener listener) {
        this.list = list;
        this.fullList = new ArrayList<>(list);
        this.listener = listener;
    }

    @NonNull
    @Override
    public AssignmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_route_assignment, parent, false);
        return new AssignmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AssignmentViewHolder holder, int position) {
        RouteAssignment item = list.get(position);
        holder.tvSrNo.setText(String.valueOf(position + 1));
        holder.tvVehicle.setText(item.getVehicle());
        holder.tvDriver.setText(item.getDriver());
        holder.tvStaff.setText(item.getStaff());
        holder.tvRoute.setText(item.getRoute());
        holder.tvDate.setText(item.getDate());

        holder.btnViewAssignment.setOnClickListener(v -> listener.onView(item));
        holder.btnEditAssignment.setOnClickListener(v -> listener.onEdit(item, position));
        holder.btnDeleteAssignment.setOnClickListener(v -> listener.onDelete(item, position));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public void addAssignment(RouteAssignment item) {
        fullList.add(item);
        list.add(item);
        notifyItemInserted(list.size() - 1);
    }

    public void updateAssignment(int position, RouteAssignment updated) {
        list.set(position, updated);
        for (int i = 0; i < fullList.size(); i++) {
            if (fullList.get(i).getId() == updated.getId()) {
                fullList.set(i, updated);
                break;
            }
        }
        notifyItemChanged(position);
    }

    public void removeAssignment(int position) {
        RouteAssignment removed = list.remove(position);
        fullList.remove(removed);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position, list.size());
    }

    public void filter(String query) {
        String q = query.toLowerCase().trim();
        list.clear();
        if (q.isEmpty()) {
            list.addAll(fullList);
        } else {
            for (RouteAssignment item : fullList) {
                if (item.getVehicle().toLowerCase().contains(q)
                        || item.getDriver().toLowerCase().contains(q)
                        || item.getStaff().toLowerCase().contains(q)
                        || item.getRoute().toLowerCase().contains(q)
                        || item.getDate().toLowerCase().contains(q)) {
                    list.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    static class AssignmentViewHolder extends RecyclerView.ViewHolder {
        TextView tvSrNo, tvVehicle, tvDriver, tvStaff, tvRoute, tvDate;
        ImageButton btnViewAssignment, btnEditAssignment, btnDeleteAssignment;

        AssignmentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSrNo = itemView.findViewById(R.id.tvSrNo);
            tvVehicle = itemView.findViewById(R.id.tvVehicle);
            tvDriver = itemView.findViewById(R.id.tvDriver);
            tvStaff = itemView.findViewById(R.id.tvStaff);
            tvRoute = itemView.findViewById(R.id.tvRoute);
            tvDate = itemView.findViewById(R.id.tvDate);
            btnViewAssignment = itemView.findViewById(R.id.btnViewAssignment);
            btnEditAssignment = itemView.findViewById(R.id.btnEditAssignment);
            btnDeleteAssignment = itemView.findViewById(R.id.btnDeleteAssignment);
        }
    }
}
