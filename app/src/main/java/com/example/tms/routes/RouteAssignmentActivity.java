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

import com.example.tms.R;
import com.example.tms.model.RouteAssignment;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class RouteAssignmentActivity extends AppCompatActivity {

    private RouteAssignmentAdapter adapter;
    private final List<RouteAssignment> initialData = new ArrayList<>();
    private int nextId = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_route_assignment);

        RecyclerView rvAssignments = findViewById(R.id.rvRouteAssignments);
        TextInputEditText etSearch = findViewById(R.id.etSearchAssignments);
        Button btnAddAssignment = findViewById(R.id.btnAddAssignment);
        Button btnExport = findViewById(R.id.btnExportAssignments);
        Button btnPrintSheet = findViewById(R.id.btnPrintRouteSheet);

        initialData.add(new RouteAssignment(1, "Bus-01", "Ahmed Ali", "Not Assigned",
                "Main Campus to City Campus", "12/10/2026"));
        initialData.add(new RouteAssignment(2, "Bus-04", "Bilal Khan", "Sara Tariq",
                "City Campus to Airport", "12/10/2026"));

        adapter = new RouteAssignmentAdapter(initialData, new RouteAssignmentAdapter.OnAssignmentActionListener() {
            @Override
            public void onView(RouteAssignment item) {
                showViewAssignmentModal(item);
            }

            @Override
            public void onEdit(RouteAssignment item, int position) {
                showAssignmentModal(item, position);
            }

            @Override
            public void onDelete(RouteAssignment item, int position) {
                showDeleteAssignmentModal(item, position);
            }
        });

        rvAssignments.setLayoutManager(new LinearLayoutManager(this));
        rvAssignments.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        rvAssignments.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnAddAssignment.setOnClickListener(v -> showAssignmentModal(null, -1));

        btnExport.setOnClickListener(v -> {
            View expView = LayoutInflater.from(this).inflate(R.layout.dialog_export_format, null);
            AlertDialog expDialog = new AlertDialog.Builder(this).setView(expView).create();
            expView.findViewById(R.id.cardExportExcel).setOnClickListener(view -> {
                expDialog.dismiss();
                Toast.makeText(this, "Exporting route assignments to Excel...", Toast.LENGTH_SHORT).show();
            });
            expView.findViewById(R.id.cardExportPdf).setOnClickListener(view -> {
                expDialog.dismiss();
                Toast.makeText(this, "Exporting route assignments to PDF...", Toast.LENGTH_SHORT).show();
            });
            expView.findViewById(R.id.btnCancelExport).setOnClickListener(view -> expDialog.dismiss());
            expDialog.show();
        });

        btnPrintSheet.setOnClickListener(v -> showPrintRouteSheetDialog());
    }

    private void showDatePicker(EditText targetEditText) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        new android.app.DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String formatted = String.format(java.util.Locale.US, "%02d/%02d/%04d",
                            month + 1, dayOfMonth, year);
                    targetEditText.setText(formatted);
                },
                cal.get(java.util.Calendar.YEAR),
                cal.get(java.util.Calendar.MONTH),
                cal.get(java.util.Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void showPrintRouteSheetDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_print_route_sheet, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        EditText etSheetDate = dialogView.findViewById(R.id.etSheetPrintDate);
        Button btnCancel = dialogView.findViewById(R.id.btnCancelSheetPrint);
        Button btnConfirm = dialogView.findViewById(R.id.btnConfirmGenerateSheet);

        etSheetDate.setText("12/10/2026");
        etSheetDate.setOnClickListener(v -> showDatePicker(etSheetDate));

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnConfirm.setOnClickListener(v -> {
            String selectedDate = etSheetDate.getText().toString().trim();
            dialog.dismiss();
            RouteSheetPrintManager.printRouteSheet(this, initialData, selectedDate);
        });

        dialog.show();
    }

    private void showViewAssignmentModal(RouteAssignment item) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_view_route_assignment, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();

        ((TextView) view.findViewById(R.id.tvDetailVehicle)).setText(item.getVehicle());
        ((TextView) view.findViewById(R.id.tvDetailDriver)).setText(item.getDriver());
        ((TextView) view.findViewById(R.id.tvDetailStaff)).setText(item.getStaff());
        ((TextView) view.findViewById(R.id.tvDetailAssignmentRoute)).setText(item.getRoute());
        ((TextView) view.findViewById(R.id.tvDetailAssignmentDate)).setText(item.getDate());

        view.findViewById(R.id.btnCloseAssignmentDetails).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void showDeleteAssignmentModal(RouteAssignment item, int position) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_delete_assignment, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();

        TextView tvPrompt = view.findViewById(R.id.tvDeleteAssignmentPrompt);
        tvPrompt.setText("Are you sure you want to delete this route assignment?\n("
                + item.getVehicle() + " - " + item.getRoute() + ")");

        view.findViewById(R.id.btnCancelDeleteAssignment).setOnClickListener(v -> dialog.dismiss());
        view.findViewById(R.id.btnConfirmDeleteAssignment).setOnClickListener(v -> {
            adapter.removeAssignment(position);
            dialog.dismiss();
            Toast.makeText(this, "Route assignment deleted", Toast.LENGTH_SHORT).show();
        });

        dialog.show();
    }

    private void showAssignmentModal(RouteAssignment existing, int position) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_assignment, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();

        TextView tvTitle = view.findViewById(R.id.tvAssignmentModalTitle);
        Spinner spinnerVehicle = view.findViewById(R.id.spinnerVehicle);
        Spinner spinnerDriver = view.findViewById(R.id.spinnerDriver);
        Spinner spinnerStaff = view.findViewById(R.id.spinnerStaff);
        Spinner spinnerRoute = view.findViewById(R.id.spinnerAssignmentRoute);
        EditText etDate = view.findViewById(R.id.etAssignmentDate);
        Button btnCancel = view.findViewById(R.id.btnCancelAssignment);
        Button btnSave = view.findViewById(R.id.btnSaveAssignment);

        String[] vehicles = {"Bus-01", "Bus-02", "Bus-03", "Bus-04"};
        String[] drivers = {"Ahmed Ali", "Bilal Khan", "Usman Raza"};
        String[] staffMembers = {"Not Assigned", "Sara Tariq", "Kamran Shah"};
        String[] routes = {"Main Campus to City Campus", "City Campus to Airport", "Faculty Colony Loop"};

        ArrayAdapter<String> vehicleAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, vehicles);
        ArrayAdapter<String> driverAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, drivers);
        ArrayAdapter<String> staffAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, staffMembers);
        ArrayAdapter<String> routeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, routes);

        spinnerVehicle.setAdapter(vehicleAdapter);
        spinnerDriver.setAdapter(driverAdapter);
        spinnerStaff.setAdapter(staffAdapter);
        spinnerRoute.setAdapter(routeAdapter);

        etDate.setOnClickListener(v -> showDatePicker(etDate));

        if (existing != null) {
            tvTitle.setText("Update Route Assignment");
            btnSave.setText("Update");
            int vIdx = vehicleAdapter.getPosition(existing.getVehicle());
            if (vIdx >= 0) spinnerVehicle.setSelection(vIdx);

            int dIdx = driverAdapter.getPosition(existing.getDriver());
            if (dIdx >= 0) spinnerDriver.setSelection(dIdx);

            int sIdx = staffAdapter.getPosition(existing.getStaff());
            if (sIdx >= 0) spinnerStaff.setSelection(sIdx);

            int rIdx = routeAdapter.getPosition(existing.getRoute());
            if (rIdx >= 0) spinnerRoute.setSelection(rIdx);

            etDate.setText(existing.getDate());
        } else {
            tvTitle.setText("Add Vehicle Route Assignment");
            btnSave.setText("Add Assignment");
            etDate.setText("12/10/2026");
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnSave.setOnClickListener(v -> {
            String vehicle = spinnerVehicle.getSelectedItem().toString();
            String driver = spinnerDriver.getSelectedItem().toString();
            String staff = spinnerStaff.getSelectedItem().toString();
            String route = spinnerRoute.getSelectedItem().toString();
            String date = etDate.getText().toString().trim();

            if (date.isEmpty()) {
                etDate.setError("Date is required");
                return;
            }

            if (existing != null) {
                existing.setVehicle(vehicle);
                existing.setDriver(driver);
                existing.setStaff(staff);
                existing.setRoute(route);
                existing.setDate(date);
                adapter.updateAssignment(position, existing);
                Toast.makeText(this, "Assignment updated", Toast.LENGTH_SHORT).show();
            } else {
                adapter.addAssignment(new RouteAssignment(nextId++, vehicle, driver, staff, route, date));
                Toast.makeText(this, "Assignment added", Toast.LENGTH_SHORT).show();
            }
            dialog.dismiss();
        });

        dialog.show();
    }
}
