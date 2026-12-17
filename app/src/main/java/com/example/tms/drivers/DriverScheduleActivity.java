package com.example.tms.drivers;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class DriverScheduleActivity extends AppCompatActivity
        implements DriverScheduleAdapter.OnScheduleActionListener {

    public static final String EXTRA_SCHEDULE_DRIVER = "extra_schedule_driver";

    private static final List<String> ROUTE_OPTIONS = Arrays.asList(
            "City Campus -> Main Campus",
            "Main Campus -> Old Campus",
            "Cantt Route",
            "Gulgasht Route"
    );

    private DriverProfileInfo driver;
    private final List<DriverShiftSchedule> schedules = new ArrayList<>();
    private DriverScheduleAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(com.example.tms.R.layout.activity_driver_schedule);

        driver = (DriverProfileInfo) getIntent().getSerializableExtra(EXTRA_SCHEDULE_DRIVER);
        if (driver == null) {
            driver = new DriverProfileInfo(
                    "1", "Hassan Butt", "LIC002", "+923000000002", "07 Sept 2021", "-", "Active"
            );
        }

        ((TextView) findViewById(com.example.tms.R.id.tvScheduleDriverName))
                .setText("Driver Name: " + driver.getDriverName());
        ((TextView) findViewById(com.example.tms.R.id.tvScheduleLicenseNumber))
                .setText("License Number: " + driver.getLicenseNumber());

        RecyclerView rvSchedules = findViewById(com.example.tms.R.id.rvDriverSchedules);
        rvSchedules.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DriverScheduleAdapter(this);
        rvSchedules.setAdapter(adapter);

        seedInitialSchedules();
        adapter.setItems(schedules);

        Button btnAdd = findViewById(com.example.tms.R.id.btnAddDriverSchedule);
        btnAdd.setOnClickListener(v -> showAddScheduleDialog());
    }

    private void seedInitialSchedules() {
        schedules.add(new DriverShiftSchedule(
                "1", driver.getDriverName(), driver.getLicenseNumber(),
                "12/10/2026", "07:00 AM", "03:00 PM", ROUTE_OPTIONS.get(0)
        ));
    }

    private void showAddScheduleDialog() {
        View dialogView = LayoutInflater.from(this).inflate(com.example.tms.R.layout.dialog_add_driver_schedule, null);

        EditText etDate = dialogView.findViewById(com.example.tms.R.id.etScheduleDate);
        Spinner spRoute = dialogView.findViewById(com.example.tms.R.id.spScheduleRoute);
        EditText etStart = dialogView.findViewById(com.example.tms.R.id.etShiftStart);
        EditText etEnd = dialogView.findViewById(com.example.tms.R.id.etShiftEnd);
        Button btnCancel = dialogView.findViewById(com.example.tms.R.id.btnCancelAddSchedule);
        Button btnAdd = dialogView.findViewById(com.example.tms.R.id.btnConfirmAddSchedule);

        spRoute.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, ROUTE_OPTIONS
        ));

        etDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> etDate.setText(String.format(
                            Locale.US, "%02d/%02d/%04d", month + 1, dayOfMonth, year
                    )),
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        etStart.setOnClickListener(v -> showTimePicker(etStart));
        etEnd.setOnClickListener(v -> showTimePicker(etEnd));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnAdd.setOnClickListener(v -> {
            String date = etDate.getText().toString().trim();
            String route = (String) spRoute.getSelectedItem();
            String start = etStart.getText().toString().trim();
            String end = etEnd.getText().toString().trim();

            if (TextUtils.isEmpty(date)) {
                etDate.setError("Select date");
                etDate.requestFocus();
                return;
            }
            if (TextUtils.isEmpty(start)) {
                etStart.setError("Select shift start");
                etStart.requestFocus();
                return;
            }
            if (TextUtils.isEmpty(end)) {
                etEnd.setError("Select shift end");
                etEnd.requestFocus();
                return;
            }

            schedules.add(0, new DriverShiftSchedule(
                    UUID.randomUUID().toString().substring(0, 6),
                    driver.getDriverName(),
                    driver.getLicenseNumber(),
                    date,
                    start,
                    end,
                    route
            ));
            adapter.setItems(schedules);
            dialog.dismiss();
            Toast.makeText(this, "Schedule added for " + driver.getDriverName(), Toast.LENGTH_SHORT).show();
        });

        dialog.show();
    }

    private void showTimePicker(EditText target) {
        Calendar cal = Calendar.getInstance();
        new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    String amPm = hourOfDay >= 12 ? "PM" : "AM";
                    int hour12 = hourOfDay % 12;
                    if (hour12 == 0) hour12 = 12;
                    target.setText(String.format(Locale.US, "%02d:%02d %s", hour12, minute, amPm));
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                false
        ).show();
    }

    @Override
    public void onEditSchedule(DriverShiftSchedule schedule) {
        Toast.makeText(this, "Editing shift on " + schedule.getDate(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDeleteSchedule(DriverShiftSchedule schedule) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Schedule")
                .setMessage("Remove shift on " + schedule.getDate() + " (" + schedule.getRoute() + ")?")
                .setPositiveButton("Delete", (d, w) -> {
                    schedules.remove(schedule);
                    adapter.setItems(schedules);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
