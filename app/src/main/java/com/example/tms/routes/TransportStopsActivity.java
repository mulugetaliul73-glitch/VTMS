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

import com.example.tms.model.TransportStop;
import com.example.tms.R;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class TransportStopsActivity extends AppCompatActivity {

    private TransportStopAdapter adapter;
    private int nextId = 4;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transport_stops);

        RecyclerView rvStops = findViewById(R.id.rvTransportStops);
        TextInputEditText etSearch = findViewById(R.id.etSearchStops);
        Button btnAddStop = findViewById(R.id.btnAddStop);
        Button btnExportStops = findViewById(R.id.btnExportStops);

        List<TransportStop> initialStops = new ArrayList<>();
        initialStops.add(new TransportStop(1, "Central Gate", "Route 1", 1, "Main Road", "Main Campus", "Active"));
        initialStops.add(new TransportStop(2, "Library Square", "Route 1", 2, "East Wing", "Main Campus", "Active"));
        initialStops.add(new TransportStop(3, "City Plaza", "Route 2", 1, "Downtown", "City Campus", "Active"));

        adapter = new TransportStopAdapter(initialStops, new TransportStopAdapter.OnStopActionListener() {
            @Override
            public void onView(TransportStop stop) {
                showStopDetailsModal(stop);
            }

            @Override
            public void onEdit(TransportStop stop, int position) {
                showStopModal(stop, position);
            }

            @Override
            public void onDelete(TransportStop stop, int position) {
                View delView = LayoutInflater.from(TransportStopsActivity.this)
                        .inflate(R.layout.dialog_delete_area, null);
                AlertDialog delDialog = new AlertDialog.Builder(TransportStopsActivity.this)
                        .setView(delView)
                        .create();

                TextView tvMsg = delView.findViewById(R.id.tvDeleteMessage);
                Button btnCancel = delView.findViewById(R.id.btnCancelDelete);
                Button btnConfirm = delView.findViewById(R.id.btnConfirmDelete);

                tvMsg.setText("Are you sure you want to delete \"" + stop.getStopName() + "\"?");
                btnCancel.setOnClickListener(v -> delDialog.dismiss());
                btnConfirm.setOnClickListener(v -> {
                    adapter.removeStop(position);
                    delDialog.dismiss();
                    Toast.makeText(TransportStopsActivity.this, "Stop deleted", Toast.LENGTH_SHORT).show();
                });
                delDialog.show();
            }
        });

        rvStops.setLayoutManager(new LinearLayoutManager(this));
        rvStops.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        rvStops.setAdapter(adapter);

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

        btnAddStop.setOnClickListener(v -> showStopModal(null, -1));

        btnExportStops.setOnClickListener(v -> {
            View expView = LayoutInflater.from(this).inflate(R.layout.dialog_export_format, null);
            AlertDialog expDialog = new AlertDialog.Builder(this).setView(expView).create();
            expView.findViewById(R.id.cardExportExcel).setOnClickListener(view -> {
                expDialog.dismiss();
                Toast.makeText(this, "Exporting transport stops to Excel...", Toast.LENGTH_SHORT).show();
            });
            expView.findViewById(R.id.cardExportPdf).setOnClickListener(view -> {
                expDialog.dismiss();
                Toast.makeText(this, "Exporting transport stops to PDF...", Toast.LENGTH_SHORT).show();
            });
            expView.findViewById(R.id.btnCancelExport).setOnClickListener(view -> expDialog.dismiss());
            expDialog.show();
        });
    }

    private void showStopDetailsModal(TransportStop stop) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_stop_details, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();

        TextView tvName = view.findViewById(R.id.tvDetailStopName);
        TextView tvRoute = view.findViewById(R.id.tvDetailRoute);
        TextView tvSeq = view.findViewById(R.id.tvDetailSequence);
        TextView tvLoc = view.findViewById(R.id.tvDetailLocation);
        TextView tvArea = view.findViewById(R.id.tvDetailArea);
        TextView tvStatus = view.findViewById(R.id.tvDetailStopStatus);
        Button btnClose = view.findViewById(R.id.btnCloseStopDetails);

        tvName.setText(stop.getStopName());
        tvRoute.setText(stop.getRoute());
        tvSeq.setText(String.valueOf(stop.getSequence()));
        tvLoc.setText(stop.getLocation());
        tvArea.setText(stop.getArea());
        tvStatus.setText(stop.getStatus());

        if ("Active".equalsIgnoreCase(stop.getStatus())) {
            tvStatus.setBackgroundColor(android.graphics.Color.parseColor("#2E7D32"));
        } else {
            tvStatus.setBackgroundColor(android.graphics.Color.parseColor("#EF6C00"));
        }

        btnClose.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void showStopModal(TransportStop existing, int position) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_stop, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();

        TextView tvTitle = view.findViewById(R.id.tvStopModalTitle);
        EditText etStopName = view.findViewById(R.id.etStopName);
        Spinner spinnerRoute = view.findViewById(R.id.spinnerRoute);
        EditText etSequence = view.findViewById(R.id.etSequence);
        EditText etLocation = view.findViewById(R.id.etLocation);
        Spinner spinnerArea = view.findViewById(R.id.spinnerArea);
        Spinner spinnerStatus = view.findViewById(R.id.spinnerStopStatus);
        Button btnCancel = view.findViewById(R.id.btnCancelStop);
        Button btnSave = view.findViewById(R.id.btnSaveStop);

        String[] routes = {"Main Campus to City Campus", "City Campus to Airport", "Faculty Colony Loop"};
        String[] areas = {"Main Campus", "City Campus", "Faculty Colony", "Airport", "Market Area"};
        String[] statuses = {"Active", "Inactive"};

        ArrayAdapter<String> routeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, routes);
        ArrayAdapter<String> areaAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, areas);
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, statuses);

        spinnerRoute.setAdapter(routeAdapter);
        spinnerArea.setAdapter(areaAdapter);
        spinnerStatus.setAdapter(statusAdapter);

        if (existing != null) {
            tvTitle.setText("Update Transport Stop");
            btnSave.setText("Update");
            etStopName.setText(existing.getStopName());
            etSequence.setText(String.valueOf(existing.getSequence()));
            etLocation.setText(existing.getLocation());

            int routeIdx = routeAdapter.getPosition(existing.getRoute());
            if (routeIdx >= 0) spinnerRoute.setSelection(routeIdx);

            int areaIdx = areaAdapter.getPosition(existing.getArea());
            if (areaIdx >= 0) spinnerArea.setSelection(areaIdx);

            spinnerStatus.setSelection("Inactive".equalsIgnoreCase(existing.getStatus()) ? 1 : 0);
        } else {
            tvTitle.setText("Add Transport Stop");
            btnSave.setText("Add");
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnSave.setOnClickListener(v -> {
            String name = etStopName.getText().toString().trim();
            String route = spinnerRoute.getSelectedItem().toString();
            String seqStr = etSequence.getText().toString().trim();
            String loc = etLocation.getText().toString().trim();
            String area = spinnerArea.getSelectedItem().toString();
            String status = spinnerStatus.getSelectedItem().toString();

            if (name.isEmpty()) {
                etStopName.setError("Stop Name is required");
                return;
            }
            int seq = seqStr.isEmpty() ? 1 : Integer.parseInt(seqStr);

            if (existing != null) {
                existing.setStopName(name);
                existing.setRoute(route);
                existing.setSequence(seq);
                existing.setLocation(loc);
                existing.setArea(area);
                existing.setStatus(status);
                adapter.updateStop(position, existing);
                Toast.makeText(this, "Transport stop updated", Toast.LENGTH_SHORT).show();
            } else {
                adapter.addStop(new TransportStop(nextId++, name, route, seq, loc, area, status));
                Toast.makeText(this, "Transport stop added", Toast.LENGTH_SHORT).show();
            }
            dialog.dismiss();
        });

        dialog.show();
    }
}
