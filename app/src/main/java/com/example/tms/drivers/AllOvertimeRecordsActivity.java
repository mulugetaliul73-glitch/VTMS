package com.example.tms.drivers;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tms.R;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class AllOvertimeRecordsActivity extends AppCompatActivity
        implements DriverOvertimeAdapter.OnOvertimeActionListener {

    public static final String EXTRA_ALL_OVERTIME_RECORDS = "extra_all_overtime_records";

    private final List<DriverOvertimeRecord> allRecords = new ArrayList<>();
    private DriverOvertimeAdapter adapter;

    private TextView tvTotalOvertime;
    private TextView tvAvgHours;
    private TextView tvTotalRecords;
    private TextView tvActiveDrivers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_overtime_records);

        tvTotalOvertime = findViewById(R.id.tvAllTotalOvertimeHours);
        tvAvgHours = findViewById(R.id.tvAllAvgHoursPerRecord);
        tvTotalRecords = findViewById(R.id.tvAllTotalRecordsCount);
        tvActiveDrivers = findViewById(R.id.tvAllActiveDriversCount);

        Serializable passed = getIntent().getSerializableExtra(EXTRA_ALL_OVERTIME_RECORDS);
        if (passed instanceof List<?>) {
            for (Object obj : (List<?>) passed) {
                if (obj instanceof DriverOvertimeRecord) {
                    allRecords.add((DriverOvertimeRecord) obj);
                }
            }
        }

        if (allRecords.isEmpty()) {
            allRecords.add(new DriverOvertimeRecord("1", "Hassan Butt", "12/08/2026", 8.0, 10.5, 2.5, "Approved"));
            allRecords.add(new DriverOvertimeRecord("2", "Tariq Mahmood", "12/09/2026", 8.0, 9.5, 1.5, "Pending"));
        }

        RecyclerView rv = findViewById(R.id.rvAllOvertimeRecords);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DriverOvertimeAdapter(this);
        rv.setAdapter(adapter);

        Button btnExportAll = findViewById(R.id.btnExportAllOvertime);
        btnExportAll.setOnClickListener(v ->
                OvertimeRecordsExportHelper.showChooseExportFormatDialog(
                        this, allRecords, "BZU_All_Driver_Overtime_Records"
                )
        );

        renderSummaryAndRecords();
    }

    private void renderSummaryAndRecords() {
        int totalCount = allRecords.size();
        double totalOvertime = 0.0;
        Set<String> activeDrivers = new HashSet<>();

        for (DriverOvertimeRecord r : allRecords) {
            totalOvertime += r.getOvertimeHours();
            activeDrivers.add(r.getDriverName());
        }

        double avg = totalCount > 0 ? totalOvertime / totalCount : 0.0;

        tvTotalOvertime.setText(String.format(Locale.US, "%.1fh", totalOvertime));
        tvAvgHours.setText(String.format(Locale.US, "%.1fh", avg));
        tvTotalRecords.setText(String.valueOf(totalCount));
        tvActiveDrivers.setText(String.valueOf(activeDrivers.size()));

        adapter.setItems(allRecords);
    }

    @Override
    public void onEditOvertime(DriverOvertimeRecord record) {
        Toast.makeText(this, "Editing record for " + record.getDriverName(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDeleteOvertime(DriverOvertimeRecord record) {
        DeleteOvertimeRecordDialog.show(this, record, confirmed -> {
            allRecords.remove(confirmed);
            renderSummaryAndRecords();
        });
    }
}
