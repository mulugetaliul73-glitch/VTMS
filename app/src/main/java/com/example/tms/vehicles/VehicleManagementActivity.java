package com.example.tms.vehicles;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tms.R;

import java.util.ArrayList;
import java.util.List;

public class VehicleManagementActivity extends AppCompatActivity
        implements VehicleAdapter.OnVehicleActionListener {

    private final List<VehicleRecord> allVehicles = new ArrayList<>();
    private VehicleAdapter adapter;
    private EditText etSearchVehicle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehicle_management);

        RecyclerView rvVehicles = findViewById(R.id.rvVehicles);
        rvVehicles.setLayoutManager(new LinearLayoutManager(this));

        adapter = new VehicleAdapter(this);
        rvVehicles.setAdapter(adapter);

        etSearchVehicle = findViewById(R.id.etSearchVehicle);
        Button btnAddVehicle = findViewById(R.id.btnAddVehicle);

        seedSampleVehicles();
        adapter.setItems(allVehicles);

        etSearchVehicle.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterVehicles(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnAddVehicle.setOnClickListener(v ->
                Toast.makeText(this, "Open Add Vehicle form", Toast.LENGTH_SHORT).show()
        );
    }

    private void seedSampleVehicles() {
        allVehicles.add(new VehicleRecord(
                "1",
                "BZU-101",
                "Toyota Coaster",
                "Diesel",
                "Active",
                "PASS-2026-01",
                android.R.drawable.ic_menu_directions
        ));
        allVehicles.add(new VehicleRecord(
                "2",
                "BZU-204",
                "Higer Bus",
                "Diesel",
                "Active",
                "PASS-2026-02",
                android.R.drawable.ic_menu_directions
        ));
        allVehicles.add(new VehicleRecord(
                "3",
                "BZU-309",
                "Suzuki Alto",
                "Petrol",
                "Inactive",
                "PASS-2026-03",
                android.R.drawable.ic_menu_directions
        ));
    }

    private void filterVehicles(String query) {
        List<VehicleRecord> filtered = new ArrayList<>();
        for (VehicleRecord record : allVehicles) {
            if (record.matchesQuery(query)) {
                filtered.add(record);
            }
        }
        adapter.setItems(filtered);
    }

    @Override
    public void onViewVehicle(VehicleRecord vehicle) {
        String details = "Registration: " + vehicle.getRegistrationNumber()
                + "\nMake & Model: " + vehicle.getMakeAndModel()
                + "\nFuel Type: " + vehicle.getFuelType()
                + "\nStatus: " + vehicle.getStatus()
                + "\nVehicle Pass: " + vehicle.getVehiclePassCode();

        new AlertDialog.Builder(this)
                .setTitle("Vehicle Details")
                .setMessage(details)
                .setPositiveButton("Close", null)
                .show();
    }

    @Override
    public void onEditVehicle(VehicleRecord vehicle) {
        Toast.makeText(
                this,
                "Editing " + vehicle.getRegistrationNumber() + " (" + vehicle.getMakeAndModel() + ")",
                Toast.LENGTH_SHORT
        ).show();
    }
}
