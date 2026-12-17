package com.example.tms.drivers;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class AddDriverOvertimeRecordActivity extends AppCompatActivity {

    public static final String EXTRA_CREATED_OVERTIME_RECORD = "extra_created_overtime_record";

    private AutoCompleteTextView actvDriver;
    private EditText etDate;
    private EditText etSchedStart;
    private EditText etSchedEnd;
    private EditText etActualStart;
    private EditText etActualEnd;
    private EditText etTotalHoursWorked;
    private EditText etOvertimeHours;
    private EditText etRemarks;

    private int schedStartMinutes = -1;
    private int schedEndMinutes = -1;
    private int actualStartMinutes = -1;
    private int actualEndMinutes = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(com.example.tms.R.layout.activity_add_driver_overtime_record);

        actvDriver = findViewById(com.example.tms.R.id.actvSearchDriver);
        etDate = findViewById(com.example.tms.R.id.etOvertimeDate);
        etSchedStart = findViewById(com.example.tms.R.id.etScheduledStartTime);
        etSchedEnd = findViewById(com.example.tms.R.id.etScheduledEndTime);
        etActualStart = findViewById(com.example.tms.R.id.etActualStartTime);
        etActualEnd = findViewById(com.example.tms.R.id.etActualEndTime);
        etTotalHoursWorked = findViewById(com.example.tms.R.id.etTotalHoursWorked);
        etOvertimeHours = findViewById(com.example.tms.R.id.etOvertimeHoursSummary);
        etRemarks = findViewById(com.example.tms.R.id.etOvertimeRemarks);

        Button btnCalculate = findViewById(com.example.tms.R.id.btnCalculateOvertimeHours);
        Button btnCancel = findViewById(com.example.tms.R.id.btnCancelOvertimeRecord);
        Button btnCreate = findViewById(com.example.tms.R.id.btnCreateOvertimeRecord);

        List<String> searchableDrivers = Arrays.asList(
                "Hassan Butt (EMP-102 - Driver)",
                "Tariq Mahmood (EMP-105 - Driver)",
                "Bilal Ahmad (EMP-108 - Driver)",
                "Kamran Ali (EMP-201 - Other Staff)"
        );
        ArrayAdapter<String> driverAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, searchableDrivers
        );
        actvDriver.setAdapter(driverAdapter);
        actvDriver.setOnClickListener(v -> actvDriver.showDropDown());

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

        etSchedStart.setOnClickListener(v -> pickTime(etSchedStart, mins -> schedStartMinutes = mins));
        etSchedEnd.setOnClickListener(v -> pickTime(etSchedEnd, mins -> schedEndMinutes = mins));
        etActualStart.setOnClickListener(v -> pickTime(etActualStart, mins -> actualStartMinutes = mins));
        etActualEnd.setOnClickListener(v -> pickTime(etActualEnd, mins -> actualEndMinutes = mins));

        btnCalculate.setOnClickListener(v -> calculateHoursSummary());
        btnCancel.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
        btnCreate.setOnClickListener(v -> createOvertimeRecord());
    }

    private interface OnMinutesSelected {
        void onMinutes(int minutesFromMidnight);
    }

    private void pickTime(EditText target, OnMinutesSelected callback) {
        Calendar cal = Calendar.getInstance();
        new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    String amPm = hourOfDay >= 12 ? "PM" : "AM";
                    int hour12 = hourOfDay % 12;
                    if (hour12 == 0) hour12 = 12;
                    target.setText(String.format(Locale.US, "%02d:%02d %s", hour12, minute, amPm));
                    callback.onMinutes(hourOfDay * 60 + minute);
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                false
        ).show();
    }

    private void calculateHoursSummary() {
        if (actualStartMinutes < 0 || actualEndMinutes < 0) {
            Toast.makeText(this, "Select Actual Start Time and Actual End Time first", Toast.LENGTH_SHORT).show();
            return;
        }

        int actualDiff = actualEndMinutes - actualStartMinutes;
        if (actualDiff < 0) {
            actualDiff += 24 * 60;
        }
        double actualHours = actualDiff / 60.0;

        double scheduledHours = 8.0;
        if (schedStartMinutes >= 0 && schedEndMinutes >= 0) {
            int schedDiff = schedEndMinutes - schedStartMinutes;
            if (schedDiff < 0) {
                schedDiff += 24 * 60;
            }
            scheduledHours = schedDiff / 60.0;
        }

        double overtimeHours = Math.max(0.0, actualHours - scheduledHours);

        etTotalHoursWorked.setText(String.format(Locale.US, "%.2f", actualHours));
        etOvertimeHours.setText(String.format(Locale.US, "%.2f", overtimeHours));
    }

    private void createOvertimeRecord() {
        String driverSelection = actvDriver.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String totalWorkedStr = etTotalHoursWorked.getText().toString().trim();
        String overtimeStr = etOvertimeHours.getText().toString().trim();
        String remarks = etRemarks.getText().toString().trim();

        if (TextUtils.isEmpty(driverSelection)) {
            actvDriver.setError("Search and select a driver");
            actvDriver.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(date)) {
            etDate.setError("Select date (mm/dd/yyyy)");
            etDate.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(totalWorkedStr) || TextUtils.isEmpty(overtimeStr)) {
            calculateHoursSummary();
            totalWorkedStr = etTotalHoursWorked.getText().toString().trim();
            overtimeStr = etOvertimeHours.getText().toString().trim();
            if (TextUtils.isEmpty(totalWorkedStr) || TextUtils.isEmpty(overtimeStr)) {
                Toast.makeText(this, "Enter or calculate Total Hours Worked and Overtime Hours", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        double actualHours = Double.parseDouble(totalWorkedStr);
        double overtimeHours = Double.parseDouble(overtimeStr);
        double scheduledHours = Math.max(0.0, actualHours - overtimeHours);

        String cleanDriverName = driverSelection.contains(" (")
                ? driverSelection.substring(0, driverSelection.indexOf(" ("))
                : driverSelection;

        DriverOvertimeRecord record = new DriverOvertimeRecord(
                UUID.randomUUID().toString().substring(0, 6),
                cleanDriverName,
                date,
                scheduledHours,
                actualHours,
                overtimeHours,
                TextUtils.isEmpty(remarks) ? "Pending" : "Pending (" + remarks + ")"
        );

        Intent result = new Intent();
        result.putExtra(EXTRA_CREATED_OVERTIME_RECORD, record);
        setResult(RESULT_OK, result);

        Toast.makeText(this, "Overtime record created for " + cleanDriverName, Toast.LENGTH_SHORT).show();
        finish();
    }
}
