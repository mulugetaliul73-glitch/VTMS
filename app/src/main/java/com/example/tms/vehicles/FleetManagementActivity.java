package com.example.tms.vehicles;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class FleetManagementActivity extends AppCompatActivity
        implements FleetVehicleAdapter.OnFleetActionListener {

    private static final List<String> VEHICLE_TYPES = Arrays.asList(
            "All", "Bus", "Coaster", "Hiace Van", "Car", "Motorcycle", "Generator", "Tractor", "Ambulance"
    );

    private final List<VehicleFleetItem> masterList = new ArrayList<>();
    private FleetVehicleAdapter adapter;
    private EditText etSearchVehicles;
    private Button btnFilterStatus;

    private String selectedVehicleType = "All";
    private String selectedStatusFilter = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(com.example.tms.R.layout.activity_fleet_management);

        etSearchVehicles = findViewById(com.example.tms.R.id.etSearchVehicles);
        btnFilterStatus = findViewById(com.example.tms.R.id.btnFilterStatus);
        Button btnExport = findViewById(com.example.tms.R.id.btnExportVehicles);
        Button btnAddVehicle = findViewById(com.example.tms.R.id.btnOpenAddVehicle);
        LinearLayout typeChipsContainer = findViewById(com.example.tms.R.id.typeChipsContainer);

        RecyclerView rv = findViewById(com.example.tms.R.id.rvFleetVehicles);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FleetVehicleAdapter(this);
        rv.setAdapter(adapter);

        buildVehicleTypeButtons(typeChipsContainer);
        seedSampleData();
        applyFilters();

        etSearchVehicles.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnFilterStatus.setOnClickListener(v -> {
            String[] statuses = {"All", "Active", "Inactive"};
            new AlertDialog.Builder(this)
                    .setTitle("Filter by Status")
                    .setItems(statuses, (dialog, which) -> {
                        selectedStatusFilter = statuses[which];
                        btnFilterStatus.setText("Filters: " + selectedStatusFilter);
                        applyFilters();
                    })
                    .show();
        });

        btnExport.setOnClickListener(v ->
                Toast.makeText(this, "Exporting " + masterList.size() + " vehicles...", Toast.LENGTH_SHORT).show()
        );

        btnAddVehicle.setOnClickListener(v -> showAddOrEditVehicleDialog(null));
    }

    private void buildVehicleTypeButtons(LinearLayout container) {
        container.removeAllViews();
        for (String type : VEHICLE_TYPES) {
            Button chip = new Button(this);
            chip.setText(type);
            chip.setAllCaps(false);
            chip.setOnClickListener(v -> {
                selectedVehicleType = type;
                applyFilters();
                Toast.makeText(this, "Vehicle Type: " + type, Toast.LENGTH_SHORT).show();
            });
            container.addView(chip);
        }
    }

    private void seedSampleData() {
        masterList.add(new VehicleFleetItem("1", "BZU-11", "Toyota", "Coaster", "Diesel", "Active", "Coaster", "PASS-11", android.R.drawable.ic_menu_directions));
        masterList.add(new VehicleFleetItem("2", "BZU-22", "Higer", "Coach", "Diesel", "Active", "Bus", "PASS-22", android.R.drawable.ic_menu_directions));
        masterList.add(new VehicleFleetItem("3", "BZU-33", "Toyota", "Hiace", "Diesel", "Active", "Hiace Van", "PASS-33", android.R.drawable.ic_menu_directions));
        masterList.add(new VehicleFleetItem("4", "BZU-44", "Honda", "CG125", "Petrol", "Inactive", "Motorcycle", "PASS-44", android.R.drawable.ic_menu_directions));
    }

    private void applyFilters() {
        String query = etSearchVehicles.getText().toString();
        List<VehicleFleetItem> filtered = new ArrayList<>();
        for (VehicleFleetItem item : masterList) {
            if (item.matches(query, selectedVehicleType, selectedStatusFilter)) {
                filtered.add(item);
            }
        }
        adapter.setItems(filtered);
    }

    private void showAddOrEditVehicleDialog(VehicleFleetItem existing) {
        View dialogView = LayoutInflater.from(this).inflate(com.example.tms.R.layout.dialog_add_vehicle, null);
        Spinner spType = dialogView.findViewById(com.example.tms.R.id.spVehicleType);
        EditText etReg = dialogView.findViewById(com.example.tms.R.id.etRegNumber);
        EditText etMake = dialogView.findViewById(com.example.tms.R.id.etMake);
        EditText etModel = dialogView.findViewById(com.example.tms.R.id.etModel);
        EditText etFuel = dialogView.findViewById(com.example.tms.R.id.etFuelType);
        Spinner spStatus = dialogView.findViewById(com.example.tms.R.id.spStatus);

        List<String> selectableTypes = VEHICLE_TYPES.subList(1, VEHICLE_TYPES.size());
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, selectableTypes);
        spType.setAdapter(typeAdapter);

        List<String> statusOptions = Arrays.asList("Active", "Inactive");
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statusOptions);
        spStatus.setAdapter(statusAdapter);

        if (existing != null) {
            etReg.setText(existing.getRegistrationNumber());
            etMake.setText(existing.getMake());
            etModel.setText(existing.getModel());
            etFuel.setText(existing.getFuelType());
            int tIdx = selectableTypes.indexOf(existing.getVehicleType());
            if (tIdx >= 0) spType.setSelection(tIdx);
            int sIdx = statusOptions.indexOf(existing.getStatus());
            if (sIdx >= 0) spStatus.setSelection(sIdx);
        }

        new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Add New Vehicle" : "Edit Vehicle")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String reg = etReg.getText().toString().trim();
                    String make = etMake.getText().toString().trim();
                    String model = etModel.getText().toString().trim();
                    String fuel = etFuel.getText().toString().trim();
                    String type = (String) spType.getSelectedItem();
                    String status = (String) spStatus.getSelectedItem();

                    if (TextUtils.isEmpty(reg) || TextUtils.isEmpty(make) || TextUtils.isEmpty(model) || TextUtils.isEmpty(fuel)) {
                        Toast.makeText(this, "Please fill all vehicle fields", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (existing == null) {
                        String id = UUID.randomUUID().toString().substring(0, 6);
                        masterList.add(0, new VehicleFleetItem(
                                id, reg, make, model, fuel, status, type, "PASS-" + reg, android.R.drawable.ic_menu_directions
                        ));
                    } else {
                        int idx = masterList.indexOf(existing);
                        if (idx >= 0) {
                            masterList.set(idx, new VehicleFleetItem(
                                    existing.getId(), reg, make, model, fuel, status, type, existing.getVehiclePassCode(), existing.getImageResId()
                            ));
                        }
                    }
                    applyFilters();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onView(VehicleFleetItem item) {
        String info = "Type: " + item.getVehicleType()
                + "\nRegistration: " + item.getRegistrationNumber()
                + "\nMake & Model: " + item.getMake() + " " + item.getModel()
                + "\nFuel Type: " + item.getFuelType()
                + "\nStatus: " + item.getStatus()
                + "\nVehicle Pass: " + item.getVehiclePassCode();

        new AlertDialog.Builder(this)
                .setTitle("Vehicle Record")
                .setMessage(info)
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    public void onEdit(VehicleFleetItem item) {
        showAddOrEditVehicleDialog(item);
    }

    @Override
    public void onDelete(VehicleFleetItem item) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Vehicle")
                .setMessage("Remove vehicle " + item.getRegistrationNumber() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    masterList.remove(item);
                    applyFilters();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
