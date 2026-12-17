package com.example.tms.vehicles;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class VehicleTypeManagementActivity extends AppCompatActivity
        implements FleetVehicleAdapter.OnFleetActionListener {

    public static final String EXTRA_SELECTED_VEHICLE_TYPE = "extra_selected_vehicle_type";

    private String vehicleType;
    private final List<VehicleFleetItem> allTypeVehicles = new ArrayList<>();
    private FleetVehicleAdapter adapter;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(com.example.tms.R.layout.activity_fleet_management);

        vehicleType = getIntent().getStringExtra(EXTRA_SELECTED_VEHICLE_TYPE);
        if (vehicleType == null || vehicleType.trim().isEmpty()) {
            vehicleType = "Bus";
        }

        setTitle(vehicleType + " Management");
        etSearch = findViewById(com.example.tms.R.id.etSearchVehicles);
        etSearch.setHint("Search " + vehicleType.toLowerCase() + " records...");

        Button btnFilter = findViewById(com.example.tms.R.id.btnFilterStatus);
        Button btnExport = findViewById(com.example.tms.R.id.btnExportVehicles);
        Button btnAdd = findViewById(com.example.tms.R.id.btnOpenAddVehicle);
        btnAdd.setText("+ Add " + vehicleType);

        RecyclerView rv = findViewById(com.example.tms.R.id.rvFleetVehicles);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FleetVehicleAdapter(this);
        rv.setAdapter(adapter);

        seedVehiclesForType(vehicleType);
        filterList("");

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterList(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnFilter.setOnClickListener(v ->
                Toast.makeText(this, "Filtering " + vehicleType + " records", Toast.LENGTH_SHORT).show()
        );

        btnExport.setOnClickListener(v -> {
            List<VehicleDetailInfo> detailList = toDetailList(allTypeVehicles);
            ChooseExportFormatDialog.showForVehicles(
                    this,
                    detailList,
                    "BZU_" + vehicleType.replaceAll("\\s+", "_") + "_Records"
            );
        });

        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddBusDetailsActivity.class);
            intent.putExtra(AddBusDetailsActivity.EXTRA_PRESELECTED_TYPE, vehicleType);
            startActivity(intent);
        });
    }

    private void seedVehiclesForType(String type) {
        allTypeVehicles.add(new VehicleFleetItem(
                "1", "BZU-101", "Toyota", "Coaster", "Diesel", "Active",
                type, "PASS-" + type.toUpperCase() + "-01", android.R.drawable.ic_menu_directions
        ));
        allTypeVehicles.add(new VehicleFleetItem(
                "2", "BZU-102", "Higer", "Coach", "Diesel", "Active",
                type, "PASS-" + type.toUpperCase() + "-02", android.R.drawable.ic_menu_directions
        ));
    }

    private void filterList(String query) {
        List<VehicleFleetItem> result = new ArrayList<>();
        for (VehicleFleetItem item : allTypeVehicles) {
            if (item.matches(query, vehicleType, "All")) {
                result.add(item);
            }
        }
        adapter.setItems(result);
    }

    private VehicleDetailInfo toDetail(VehicleFleetItem item) {
        return new VehicleDetailInfo(
                item.getRegistrationNumber(),
                item.getMake(),
                item.getModel(),
                item.getVehicleType(),
                item.getFuelType(),
                "60",
                item.getStatus(),
                null,
                item.getImageResId(),
                "ENG-001",
                "CHS-001",
                "01/01/2020",
                "BZU Transport Department",
                "-"
        );
    }

    private List<VehicleDetailInfo> toDetailList(List<VehicleFleetItem> source) {
        List<VehicleDetailInfo> out = new ArrayList<>();
        for (VehicleFleetItem item : source) {
            out.add(toDetail(item));
        }
        return out;
    }

    @Override
    public void onView(VehicleFleetItem item) {
        ViewVehicleDetailsDialog.show(this, toDetail(item));
    }

    @Override
    public void onEdit(VehicleFleetItem item) {
        Intent intent = new Intent(this, UpdateVehicleActivity.class);
        intent.putExtra(UpdateVehicleActivity.EXTRA_VEHICLE_TO_EDIT, toDetail(item));
        startActivity(intent);
    }

    @Override
    public void onDelete(VehicleFleetItem item) {
        DeleteVehicleDialog.show(this, toDetail(item), confirmed -> {
            allTypeVehicles.remove(item);
            filterList(etSearch.getText().toString());
        });
    }
}
