package com.example.tms.routes;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RouteManagementActivity extends AppCompatActivity
        implements TransportRouteAdapter.OnRouteActionListener {

    private final List<TransportRoute> masterRoutes = new ArrayList<>();
    private TransportRouteAdapter adapter;
    private EditText etSearchRoutes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(com.example.tms.R.layout.activity_route_management);

        etSearchRoutes = findViewById(com.example.tms.R.id.etSearchRoutes);
        Button btnAddRoute = findViewById(com.example.tms.R.id.btnAddRoute);
        Button btnExportRoutes = findViewById(com.example.tms.R.id.btnExportRoutes);
        RecyclerView rvRoutes = findViewById(com.example.tms.R.id.rvRoutes);

        rvRoutes.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransportRouteAdapter(this);
        rvRoutes.setAdapter(adapter);

        seedRoutes();
        filterRoutes("");

        etSearchRoutes.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterRoutes(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnAddRoute.setOnClickListener(v -> showRouteFormDialog(null));
        btnExportRoutes.setOnClickListener(v -> RouteExportHelper.showChooseFormatDialog(this, masterRoutes));
    }

    private void seedRoutes() {
        masterRoutes.add(new TransportRoute("1", "Main Campus to City Campus", "Main Campus", "City Campus"));
        masterRoutes.add(new TransportRoute("2", "Campus to Airport", "Main Campus", "Multan Airport"));
        masterRoutes.add(new TransportRoute("3", "Bosan Town to Main Campus", "Bosan Town", "Main Campus"));
        masterRoutes.add(new TransportRoute("4", "Cantt Route", "Cantt", "Main Campus"));
    }

    private void filterRoutes(String query) {
        List<TransportRoute> filtered = new ArrayList<>();
        for (TransportRoute route : masterRoutes) {
            if (route.matchesQuery(query)) {
                filtered.add(route);
            }
        }
        adapter.setItems(filtered);
    }

    private void showRouteFormDialog(@androidx.annotation.Nullable TransportRoute existing) {
        View view = LayoutInflater.from(this).inflate(com.example.tms.R.layout.dialog_add_route, null);
        TextView tvTitle = view.findViewById(com.example.tms.R.id.tvRouteModalTitle);
        EditText etName = view.findViewById(com.example.tms.R.id.etRouteName);
        EditText etStart = view.findViewById(com.example.tms.R.id.etStartLocation);
        EditText etEnd = view.findViewById(com.example.tms.R.id.etEndLocation);
        Button btnCancel = view.findViewById(com.example.tms.R.id.btnCancelRouteModal);
        Button btnSave = view.findViewById(com.example.tms.R.id.btnSaveRouteModal);

        if (existing != null) {
            tvTitle.setText("Edit Route");
            btnSave.setText("Update");
            etName.setText(existing.getRouteName());
            etStart.setText(existing.getStartLocation());
            etEnd.setText(existing.getEndLocation());
        } else {
            tvTitle.setText("Add Route");
            btnSave.setText("Add");
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String start = etStart.getText().toString().trim();
            String end = etEnd.getText().toString().trim();

            if (TextUtils.isEmpty(name)) {
                etName.setError("Enter route name");
                etName.requestFocus();
                return;
            }
            if (TextUtils.isEmpty(start)) {
                etStart.setError("Enter start location");
                etStart.requestFocus();
                return;
            }
            if (TextUtils.isEmpty(end)) {
                etEnd.setError("Enter end location");
                etEnd.requestFocus();
                return;
            }

            if (existing == null) {
                masterRoutes.add(0, new TransportRoute(
                        UUID.randomUUID().toString().substring(0, 6), name, start, end
                ));
                Toast.makeText(this, "Route added: " + name, Toast.LENGTH_SHORT).show();
            } else {
                int index = masterRoutes.indexOf(existing);
                TransportRoute updated = new TransportRoute(existing.getId(), name, start, end);
                if (index >= 0) {
                    masterRoutes.set(index, updated);
                }
                Toast.makeText(this, "Route updated: " + name, Toast.LENGTH_SHORT).show();
            }

            filterRoutes(etSearchRoutes.getText().toString());
            dialog.dismiss();
        });

        dialog.show();
    }

    @Override
    public void onViewRoute(TransportRoute route) {
        new AlertDialog.Builder(this)
                .setTitle("Route Details")
                .setMessage("Route Name: " + route.getRouteName()
                        + "\nStart Location: " + route.getStartLocation()
                        + "\nEnd Location: " + route.getEndLocation())
                .setPositiveButton("Close", null)
                .show();
    }

    @Override
    public void onEditRoute(TransportRoute route) {
        showRouteFormDialog(route);
    }

    @Override
    public void onDeleteRoute(TransportRoute route) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Route")
                .setMessage("Are you sure you want to delete \"" + route.getRouteName() + "\"?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, w) -> {
                    masterRoutes.remove(route);
                    filterRoutes(etSearchRoutes.getText().toString());
                })
                .show();
    }
}
