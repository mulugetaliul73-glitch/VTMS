package com.example.tms.drivers;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tms.R;

import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class UpdateDriverModalActivity extends AppCompatActivity {

    public static final String EXTRA_DRIVER_INPUT = "extra_driver_input";
    public static final String EXTRA_DRIVER_RESULT = "extra_driver_result";

    private static final List<String> STATUS_OPTIONS = Arrays.asList("Active", "Inactive");

    private EditText etDriverName;
    private EditText etLicenseNumber;
    private EditText etPhoneNumber;
    private EditText etDesignation;
    private EditText etJoiningDate;
    private Spinner spStatus;

    private DriverProfileInfo existingDriver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_driver_modal);

        etDriverName = findViewById(R.id.etUpdateDriverName);
        etLicenseNumber = findViewById(R.id.etUpdateLicenseNumber);
        etPhoneNumber = findViewById(R.id.etUpdatePhoneNumber);
        etDesignation = findViewById(R.id.etUpdateDesignation);
        etJoiningDate = findViewById(R.id.etUpdateJoiningDate);
        spStatus = findViewById(R.id.spUpdateDriverStatus);

        Button btnCancel = findViewById(R.id.btnCancelUpdateDriver);
        Button btnUpdate = findViewById(R.id.btnConfirmUpdateDriver);

        spStatus.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, STATUS_OPTIONS
        ));

        existingDriver = (DriverProfileInfo) getIntent().getSerializableExtra(EXTRA_DRIVER_INPUT);
        if (existingDriver != null) {
            etDriverName.setText(existingDriver.getDriverName());
            etLicenseNumber.setText(existingDriver.getLicenseNumber());
            etPhoneNumber.setText(existingDriver.getPhoneNumber());
            etDesignation.setText("-".equals(existingDriver.getDesignationOrDash()) ? "" : existingDriver.getDesignationOrDash());
            etJoiningDate.setText(existingDriver.getJoiningDate());

            for (int i = 0; i < STATUS_OPTIONS.size(); i++) {
                if (STATUS_OPTIONS.get(i).equalsIgnoreCase(existingDriver.getStatus())) {
                    spStatus.setSelection(i);
                    break;
                }
            }
        }

        etJoiningDate.setOnClickListener(v -> openJoiningDatePicker());
        btnCancel.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
        btnUpdate.setOnClickListener(v -> submitDriverUpdate());
    }

    private void openJoiningDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String dateStr = String.format(
                            Locale.US, "%02d/%02d/%04d", month + 1, dayOfMonth, year
                    );
                    etJoiningDate.setText(dateStr);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void submitDriverUpdate() {
        String name = etDriverName.getText().toString().trim();
        String license = etLicenseNumber.getText().toString().trim();
        String phone = etPhoneNumber.getText().toString().trim();
        String designation = etDesignation.getText().toString().trim();
        String joiningDate = etJoiningDate.getText().toString().trim();
        String status = (String) spStatus.getSelectedItem();

        if (TextUtils.isEmpty(name)) {
            etDriverName.setError("Please enter driver name");
            etDriverName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(license)) {
            etLicenseNumber.setError("Please enter license number");
            etLicenseNumber.requestFocus();
            return;
        }

        DriverProfileInfo updatedDriver = new DriverProfileInfo(
                existingDriver != null ? existingDriver.getId() : "",
                name,
                license,
                phone,
                joiningDate,
                designation,
                status
        );

        Intent resultIntent = new Intent();
        resultIntent.putExtra(EXTRA_DRIVER_RESULT, updatedDriver);
        setResult(RESULT_OK, resultIntent);

        Toast.makeText(this, "Driver details updated", Toast.LENGTH_SHORT).show();
        finish();
    }
}
