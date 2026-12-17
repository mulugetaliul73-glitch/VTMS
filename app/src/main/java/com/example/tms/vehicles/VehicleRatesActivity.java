package com.example.tms.vehicles;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tms.R;
import com.example.tms.db.TmsDbHelper;
import com.example.tms.util.CsvExportHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VehicleRatesActivity extends AppCompatActivity {

    private RecyclerView rvRates;
    private EditText etSearchRates;
    private Button btnAddRate, btnExportRates;
    private final List<RateItem> rateList = new ArrayList<>();
    private RateAdapter adapter;
    private TmsDbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehicle_rates);

        dbHelper = new TmsDbHelper(this);

        rvRates = findViewById(R.id.rvVehicleRates);
        etSearchRates = findViewById(R.id.etSearchRates);
        btnAddRate = findViewById(R.id.btnAddVehicleRate);
        btnExportRates = findViewById(R.id.btnExportRates);

        if (rvRates != null) {
            rvRates.setLayoutManager(new LinearLayoutManager(this));
        }

        seedInitialRates();

        adapter = new RateAdapter(rateList, new RateAdapter.OnRateActionListener() {
            @Override
            public void onEdit(RateItem item, int position) {
                showEditRateDialog(item, position);
            }

            @Override
            public void onDelete(RateItem item, int position) {
                rateList.remove(position);
                adapter.notifyItemRemoved(position);
                Toast.makeText(VehicleRatesActivity.this, "Rate deleted successfully", Toast.LENGTH_SHORT).show();
            }
        });

        if (rvRates != null) {
            rvRates.setAdapter(adapter);
        }

        if (etSearchRates != null) {
            etSearchRates.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterRates(s.toString());
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }

        if (btnAddRate != null) {
            btnAddRate.setOnClickListener(v -> showAddRateDialog());
        }

        if (btnExportRates != null) {
            btnExportRates.setOnClickListener(v -> {
                CsvExportHelper.generateCsvReport(this, "Vehicle_Rates_Report", "VehicleType,PerKmRate,DailyRate\nBus,50.0,15000.0\nCoaster,40.0,12000.0\nHiace,30.0,9000.0");
            });
        }
    }

    private void seedInitialRates() {
        rateList.clear();
        rateList.add(new RateItem("1", "Luxury Coach (55 Seater)", "Rs. 60.0 / km", "Rs. 18,000 / day", "Active"));
        rateList.add(new RateItem("2", "Coaster (29 Seater)", "Rs. 45.0 / km", "Rs. 13,000 / day", "Active"));
        rateList.add(new RateItem("3", "Hiace Van (14 Seater)", "Rs. 35.0 / km", "Rs. 9,500 / day", "Active"));
        rateList.add(new RateItem("4", "Admin Car (Sedan)", "Rs. 25.0 / km", "Rs. 6,000 / day", "Active"));
    }

    private void filterRates(String query) {
        List<RateItem> filtered = new ArrayList<>();
        for (RateItem item : rateList) {
            if (item.getVehicleType().toLowerCase(Locale.US).contains(query.toLowerCase(Locale.US))) {
                filtered.add(item);
            }
        }
        if (adapter != null) {
            adapter.updateList(filtered);
        }
    }

    private void showAddRateDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_vehicle_rate, null);
        EditText etType = view.findViewById(R.id.etRateVehicleType);
        EditText etKm = view.findViewById(R.id.etRatePerKm);
        EditText etDay = view.findViewById(R.id.etRatePerDay);

        new AlertDialog.Builder(this)
                .setTitle("Add New Vehicle Rate")
                .setView(view)
                .setPositiveButton("Save", (dialog, which) -> {
                    String type = etType != null && etType.getText() != null ? etType.getText().toString() : "Custom Vehicle";
                    String km = etKm != null && etKm.getText() != null ? "Rs. " + etKm.getText().toString() + " / km" : "Rs. 30.0 / km";
                    String day = etDay != null && etDay.getText() != null ? "Rs. " + etDay.getText().toString() + " / day" : "Rs. 8,000 / day";

                    rateList.add(new RateItem(String.valueOf(rateList.size() + 1), type, km, day, "Active"));
                    if (adapter != null) adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Vehicle Rate added successfully", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEditRateDialog(RateItem item, int position) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_vehicle_rate, null);
        EditText etType = view.findViewById(R.id.etRateVehicleType);
        EditText etKm = view.findViewById(R.id.etRatePerKm);
        EditText etDay = view.findViewById(R.id.etRatePerDay);

        if (etType != null) etType.setText(item.getVehicleType());

        new AlertDialog.Builder(this)
                .setTitle("Edit Vehicle Rate")
                .setView(view)
                .setPositiveButton("Update", (dialog, which) -> {
                    String type = etType != null && etType.getText() != null ? etType.getText().toString() : item.getVehicleType();
                    item.setVehicleType(type);
                    if (adapter != null) adapter.notifyItemChanged(position);
                    Toast.makeText(this, "Vehicle Rate updated", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public static class RateItem {
        private String id;
        private String vehicleType;
        private String perKmRate;
        private String perDayRate;
        private String status;

        public RateItem(String id, String vehicleType, String perKmRate, String perDayRate, String status) {
            this.id = id;
            this.vehicleType = vehicleType;
            this.perKmRate = perKmRate;
            this.perDayRate = perDayRate;
            this.status = status;
        }

        public String getId() { return id; }
        public String getVehicleType() { return vehicleType; }
        public String getPerKmRate() { return perKmRate; }
        public String getPerDayRate() { return perDayRate; }
        public String getStatus() { return status; }
        public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
    }

    public static class RateAdapter extends RecyclerView.Adapter<RateAdapter.RateViewHolder> {
        public interface OnRateActionListener {
            void onEdit(RateItem item, int position);
            void onDelete(RateItem item, int position);
        }

        private List<RateItem> list;
        private final OnRateActionListener listener;

        public RateAdapter(List<RateItem> list, OnRateActionListener listener) {
            this.list = list;
            this.listener = listener;
        }

        public void updateList(List<RateItem> newList) {
            this.list = newList;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public RateViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_vehicle_rate, parent, false);
            return new RateViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RateViewHolder holder, int position) {
            RateItem item = list.get(position);
            holder.tvType.setText(item.getVehicleType());
            holder.tvKm.setText(item.getPerKmRate());
            holder.tvDay.setText(item.getPerDayRate());
            holder.btnEdit.setOnClickListener(v -> listener.onEdit(item, position));
            holder.btnDelete.setOnClickListener(v -> listener.onDelete(item, position));
        }

        @Override
        public int getItemCount() { return list.size(); }

        static class RateViewHolder extends RecyclerView.ViewHolder {
            TextView tvType, tvKm, tvDay;
            Button btnEdit, btnDelete;
            RateViewHolder(@NonNull View itemView) {
                super(itemView);
                tvType = itemView.findViewById(R.id.tvRateType);
                tvKm = itemView.findViewById(R.id.tvRateKm);
                tvDay = itemView.findViewById(R.id.tvRateDay);
                btnEdit = itemView.findViewById(R.id.btnEditRate);
                btnDelete = itemView.findViewById(R.id.btnDeleteRate);
            }
        }
    }
}
