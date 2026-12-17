package com.example.tms.drivers;

import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tms.R;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class DriverOvertimeTrackingActivity extends AppCompatActivity
        implements DriverOvertimeAdapter.OnOvertimeActionListener {

    private final List<DriverOvertimeRecord> records = new ArrayList<>();
    private DriverOvertimeAdapter adapter;

    private TextView tvTotalRecords;
    private TextView tvTotalOvertime;
    private TextView tvAvgHours;
    private TextView tvActiveDrivers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_overtime_tracking);

        tvTotalRecords = findViewById(R.id.tvMetricTotalRecords);
        tvTotalOvertime = findViewById(R.id.tvMetricTotalOvertime);
        tvAvgHours = findViewById(R.id.tvMetricAvgHours);
        tvActiveDrivers = findViewById(R.id.tvMetricActiveDrivers);

        RecyclerView rv = findViewById(R.id.rvDriverOvertime);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DriverOvertimeAdapter(this);
        rv.setAdapter(adapter);

        seedOvertimeRecords();
        refreshMetricsAndList();

        Button btnAddOvertime = findViewById(R.id.btnAddOvertimeRecord);
        btnAddOvertime.setOnClickListener(v -> showAddOvertimeDialog());

        Button btnExport = findViewById(R.id.btnExportOvertime);
        btnExport.setOnClickListener(v ->
                Toast.makeText(this, "Exporting " + records.size() + " overtime records (Excel / PDF)", Toast.LENGTH_SHORT).show()
        );
    }

    private void seedOvertimeRecords() {
        records.add(new DriverOvertimeRecord("1", "Hassan Butt", "12/08/2026", 8.0, 10.5, 2.5, "Approved"));
        records.add(new DriverOvertimeRecord("2", "Tariq Mahmood", "12/09/2026", 8.0, 9.5, 1.5, "Pending"));
    }

    private void refreshMetricsAndList() {
        int count = records.size();
        double totalOt = 0.0;
        Set<String> activeDriverNames = new HashSet<>();

        for (DriverOvertimeRecord r : records) {
            totalOt += r.getOvertimeHours();
            activeDriverNames.add(r.getDriverName());
        }

        double avg = count > 0 ? totalOt / count : 0.0;

        tvTotalRecords.setText(String.valueOf(count));
        tvTotalOvertime.setText(String.format(Locale.US, "%.1fh", totalOt));
        tvAvgHours.setText(String.format(Locale.US, "%.1fh", avg));
        tvActiveDrivers.setText(String.valueOf(activeDriverNames.size()));

        adapter.setItems(records);
    }

    private void showAddOvertimeDialog() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(40, 20, 40, 8);

        EditText etDriver = new EditText(this);
        etDriver.setHint("Driver Name");

        EditText etDate = new EditText(this);
        etDate.setHint("Date (mm/dd/yyyy)");

        EditText etScheduled = new EditText(this);
        etScheduled.setHint("Scheduled Hours (e.g. 8)");
        etScheduled.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

        EditText etActual = new EditText(this);
        etActual.setHint("Actual Hours (e.g. 10)");
        etActual.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

        container.addView(etDriver);
        container.addView(etDate);
        container.addView(etScheduled);
        container.addView(etActual);

        new AlertDialog.Builder(this)
                .setTitle("Add Overtime Record")
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = etDriver.getText().toString().trim();
                    String date = etDate.getText().toString().trim();
                    String schedStr = etScheduled.getText().toString().trim();
                    String actStr = etActual.getText().toString().trim();

                    if (TextUtils.isEmpty(name) || TextUtils.isEmpty(date)
                            || TextUtils.isEmpty(schedStr) || TextUtils.isEmpty(actStr)) {
                        Toast.makeText(this, "Please fill all overtime fields", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double scheduled = Double.parseDouble(schedStr);
                    double actual = Double.parseDouble(actStr);
                    double overtime = Math.max(0.0, actual - scheduled);

                    records.add(0, new DriverOvertimeRecord(
                            UUID.randomUUID().toString().substring(0, 6),
                            name, date, scheduled, actual, overtime, "Pending"
                    ));
                    refreshMetricsAndList();
                })
                .setNegativeButton("Cancel", null)
                .setView(container)
                .show();
    }

    @Override
    public void onEditOvertime(DriverOvertimeRecord record) {
        Toast.makeText(this, "Editing overtime for " + record.getDriverName(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDeleteOvertime(DriverOvertimeRecord record) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Overtime Record")
                .setMessage("Remove overtime entry for " + record.getDriverName() + " on " + record.getDate() + "?")
                .setPositiveButton("Delete", (d, w) -> {
                    records.remove(record);
                    refreshMetricsAndList();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
