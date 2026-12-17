package com.example.tms.routes;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tms.model.Area;
import com.example.tms.R;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class AreaManagementActivity extends AppCompatActivity {

    private AreaAdapter adapter;
    private int nextId = 6;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_area_management);

        RecyclerView rvAreas = findViewById(R.id.rvAreas);
        TextInputEditText etSearchArea = findViewById(R.id.etSearchArea);
        Button btnAddArea = findViewById(R.id.btnAddArea);
        Button btnExport = findViewById(R.id.btnExport);

        List<Area> initialAreas = new ArrayList<>();
        initialAreas.add(new Area(1, "Main Campus", "Active"));
        initialAreas.add(new Area(2, "City Campus", "Active"));
        initialAreas.add(new Area(3, "Faculty Colony", "Active"));
        initialAreas.add(new Area(4, "Airport", "Active"));
        initialAreas.add(new Area(5, "Market Area", "Inactive"));

        adapter = new AreaAdapter(initialAreas, new AreaAdapter.OnAreaActionListener() {
            @Override
            public void onView(Area area) {
                showAreaDetailsModal(area);
            }

            @Override
            public void onEdit(Area area, int position) {
                showAreaModal(area, position);
            }

            @Override
            public void onDelete(Area area, int position) {
                new AlertDialog.Builder(AreaManagementActivity.this)
                        .setTitle("Delete Area")
                        .setMessage("Are you sure you want to delete \"" + area.getAreaName() + "\"?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            adapter.removeArea(position);
                            Toast.makeText(AreaManagementActivity.this, "Area deleted", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            }
        });

        rvAreas.setLayoutManager(new LinearLayoutManager(this));
        rvAreas.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        rvAreas.setAdapter(adapter);

        etSearchArea.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnAddArea.setOnClickListener(v -> showAreaModal(null, -1));
        btnExport.setOnClickListener(v -> showExportFormatModal());
    }

    private void showAreaDetailsModal(Area area) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_area_details, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        TextView tvDetailAreaName = dialogView.findViewById(R.id.tvDetailAreaName);
        TextView tvDetailStatus = dialogView.findViewById(R.id.tvDetailStatus);
        Button btnCloseDetails = dialogView.findViewById(R.id.btnCloseDetails);

        tvDetailAreaName.setText(area.getAreaName());
        tvDetailStatus.setText(area.getStatus());

        if ("Active".equalsIgnoreCase(area.getStatus())) {
            tvDetailStatus.setBackgroundColor(android.graphics.Color.parseColor("#2E7D32"));
        } else {
            tvDetailStatus.setBackgroundColor(android.graphics.Color.parseColor("#EF6C00"));
        }

        btnCloseDetails.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void showExportFormatModal() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_export_format, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        View cardExportExcel = dialogView.findViewById(R.id.cardExportExcel);
        View cardExportPdf = dialogView.findViewById(R.id.cardExportPdf);
        Button btnCancelExport = dialogView.findViewById(R.id.btnCancelExport);

        cardExportExcel.setOnClickListener(v -> {
            dialog.dismiss();
            Toast.makeText(this, "Exporting areas to Excel (.csv/.xlsx)...", Toast.LENGTH_SHORT).show();
        });

        cardExportPdf.setOnClickListener(v -> {
            dialog.dismiss();
            Toast.makeText(this, "Generating BZU Transport PDF report...", Toast.LENGTH_SHORT).show();
        });

        btnCancelExport.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void showAreaModal(Area existingArea, int position) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_area, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(false)
                .create();

        TextView tvModalTitle = dialogView.findViewById(R.id.tvModalTitle);
        EditText etAreaName = dialogView.findViewById(R.id.etAreaName);
        Spinner spinnerStatus = dialogView.findViewById(R.id.spinnerStatus);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnSaveArea = dialogView.findViewById(R.id.btnSaveArea);

        String[] statuses = {"Active", "Inactive"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, statuses);
        spinnerStatus.setAdapter(spinnerAdapter);

        if (existingArea != null) {
            tvModalTitle.setText("Edit Area");
            btnSaveArea.setText("Update");
            etAreaName.setText(existingArea.getAreaName());
            if ("Inactive".equalsIgnoreCase(existingArea.getStatus())) {
                spinnerStatus.setSelection(1);
            } else {
                spinnerStatus.setSelection(0);
            }
        } else {
            tvModalTitle.setText("Add Area");
            btnSaveArea.setText("Add");
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSaveArea.setOnClickListener(v -> {
            String name = etAreaName.getText().toString().trim();
            String selectedStatus = spinnerStatus.getSelectedItem().toString();

            if (name.isEmpty()) {
                etAreaName.setError("Area Name is required");
                return;
            }

            if (existingArea != null) {
                existingArea.setAreaName(name);
                existingArea.setStatus(selectedStatus);
                adapter.updateArea(position, existingArea);
                Toast.makeText(this, "Area updated", Toast.LENGTH_SHORT).show();
            } else {
                Area newArea = new Area(nextId++, name, selectedStatus);
                adapter.addArea(newArea);
                Toast.makeText(this, "Area added", Toast.LENGTH_SHORT).show();
            }
            dialog.dismiss();
        });

        dialog.show();
    }
}
