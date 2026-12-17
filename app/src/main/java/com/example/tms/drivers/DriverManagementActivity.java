package com.example.tms.drivers;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DriverManagementActivity extends AppCompatActivity
        implements DriverAdapter.OnDriverActionListener {

    private final List<DriverRecord> masterDrivers = new ArrayList<>();
    private DriverAdapter adapter;
    private EditText etSearchDrivers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(com.example.tms.R.layout.activity_driver_management);

        etSearchDrivers = findViewById(com.example.tms.R.id.etSearchDrivers);
        Button btnAddStaffDriver = findViewById(com.example.tms.R.id.btnAddStaffDriver);
        RecyclerView rvDrivers = findViewById(com.example.tms.R.id.rvDrivers);

        rvDrivers.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DriverAdapter(this);
        rvDrivers.setAdapter(adapter);

        seedDrivers();
        filterDrivers("");

        etSearchDrivers.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterDrivers(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnAddStaffDriver.setOnClickListener(v -> showSelectStaffTypeDialog());
    }

    private void seedDrivers() {
        masterDrivers.add(new DriverRecord(
                "1", "Driver", "Tariq Mahmood", "LIC-88412", "Senior Bus Driver", "Active", "Route A (07:00 - 15:00)", 4.5
        ));
        masterDrivers.add(new DriverRecord(
                "2", "Driver", "Bilal Ahmad", "LIC-55920", "Coaster Driver", "Active", "Route B (08:00 - 16:00)", 2.0
        ));
    }

    private void filterDrivers(String query) {
        List<DriverRecord> filtered = new ArrayList<>();
        for (DriverRecord record : masterDrivers) {
            if (record.matchesQuery(query)) {
                filtered.add(record);
            }
        }
        adapter.setItems(filtered);
    }

    private void showSelectStaffTypeDialog() {
        String[] staffTypes = {"Driver", "Conductor / Helper", "Transport Staff"};
        new AlertDialog.Builder(this)
                .setTitle("Select Staff Type")
                .setItems(staffTypes, (dialog, which) -> showAddStaffDriverForm(staffTypes[which]))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAddStaffDriverForm(String staffType) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(40, 24, 40, 8);

        EditText etName = new EditText(this);
        etName.setHint("Full Name");

        EditText etLicense = new EditText(this);
        etLicense.setHint("License Number");

        EditText etDesignation = new EditText(this);
        etDesignation.setHint("Designation (e.g. Bus Driver)");

        EditText etSchedule = new EditText(this);
        etSchedule.setHint("Assigned Schedule");

        form.addView(etName);
        form.addView(etLicense);
        form.addView(etDesignation);
        form.addView(etSchedule);

        new AlertDialog.Builder(this)
                .setTitle("Add " + staffType)
                .setView(form)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String license = etLicense.getText().toString().trim();
                    String designation = etDesignation.getText().toString().trim();
                    String schedule = etSchedule.getText().toString().trim();

                    if (TextUtils.isEmpty(name)) {
                        Toast.makeText(this, "Please enter a name", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    masterDrivers.add(0, new DriverRecord(
                            UUID.randomUUID().toString().substring(0, 6),
                            staffType,
                            name,
                            TextUtils.isEmpty(license) ? "-" : license,
                            TextUtils.isEmpty(designation) ? staffType : designation,
                            "Active",
                            TextUtils.isEmpty(schedule) ? "Unassigned" : schedule,
                            0.0
                    ));
                    filterDrivers(etSearchDrivers.getText().toString());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onViewDriver(DriverRecord driver) {
        String info = "Staff Type: " + driver.getStaffType()
                + "\nDriver Name: " + driver.getDriverName()
                + "\nLicense Number: " + driver.getLicenseNumber()
                + "\nDesignation: " + driver.getDesignation()
                + "\nStatus: " + driver.getStatus()
                + "\nSchedule: " + driver.getDriverSchedule()
                + "\nOvertime Hours: " + driver.getOvertimeHours();

        new AlertDialog.Builder(this)
                .setTitle("Driver Details")
                .setMessage(info)
                .setPositiveButton("Close", null)
                .show();
    }

    @Override
    public void onEditDriver(DriverRecord driver) {
        Toast.makeText(this, "Editing driver: " + driver.getDriverName(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDeleteDriver(DriverRecord driver) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Driver")
                .setMessage("Remove " + driver.getDriverName() + "?")
                .setPositiveButton("Delete", (d, w) -> {
                    masterDrivers.remove(driver);
                    filterDrivers(etSearchDrivers.getText().toString());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
