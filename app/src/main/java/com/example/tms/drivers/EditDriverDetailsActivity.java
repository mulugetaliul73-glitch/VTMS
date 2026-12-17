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

public class EditDriverDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_DRIVER_TO_EDIT = "extra_driver_to_edit";
    public static final String EXTRA_UPDATED_DRIVER = "extra_updated_driver";

    private static final List<String> STATUS_LIST = Arrays.asList("Active", "Inactive");

    private EditText etName;
    private EditText etLicense;
    private EditText etPhone;
    private EditText etDesignation;
    private EditText etJoiningDate;
    private Spinner spStatus;

    private DriverProfileInfo originalDriver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_driver_details);

        etName = findViewById(R.id.etEditDriverName);
        etLicense = findViewById(R.id.etEditLicenseNumber);
        etPhone = findViewById(R.id.etEditPhoneNumber);
        etDesignation = findViewById(R.id.etEditDesignation);
        etJoiningDate = findViewById(R.id.etEditJoiningDate);
        spStatus = findViewById(R.id.spEditDriverStatus);

        Button btnCancel = findViewById(R.id.btnCancelEditDriver);
        Button btnUpdate = findViewById(R.id.btnSaveEditDriver);

        spStatus.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, STATUS_LIST
        ));

        originalDriver = (DriverProfileInfo) getIntent().getSerializableExtra(EXTRA_DRIVER_TO_EDIT);
        if (originalDriver != null) {
            etName.setText(originalDriver.getDriverName());
            etLicense.setText(originalDriver.getLicenseNumber());
            etPhone.setText(originalDriver.getPhoneNumber());
            etDesignation.setText("-".equals(originalDriver.getDesignationOrDash()) ? "" : originalDriver.getDesignationOrDash());
            etJoiningDate.setText(originalDriver.getJoiningDate());

            for (int i = 0; i < STATUS_LIST.size(); i++) {
                if (STATUS_LIST.get(i).equalsIgnoreCase(originalDriver.getStatus())) {
                    spStatus.setSelection(i);
                    break;
                }
            }
        }

        etJoiningDate.setOnClickListener(v -> showDatePicker());
        btnCancel.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
        btnUpdate.setOnClickListener(v -> updateDriver());
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String formatted = String.format(
                            Locale.US, "%02d/%02d/%04d", month + 1, dayOfMonth, year
                    );
                    etJoiningDate.setText(formatted);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void updateDriver() {
        String name = etName.getText().toString().trim();
        String license = etLicense.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String designation = etDesignation.getText().toString().trim();
        String joiningDate = etJoiningDate.getText().toString().trim();
        String status = (String) spStatus.getSelectedItem();

        if (TextUtils.isEmpty(name)) {
            etName.setError("Driver name is required");
            etName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(license)) {
            etLicense.setError("License number is required");
            etLicense.requestFocus();
            return;
        }

        DriverProfileInfo updated = new DriverProfileInfo(
                originalDriver != null ? originalDriver.getId() : "",
                name,
                license,
                phone,
                joiningDate,
                designation,
                status
        );

        Intent result = new Intent();
        result.putExtra(EXTRA_UPDATED_DRIVER, updated);
        setResult(RESULT_OK, result);

        Toast.makeText(this, "Driver updated: " + name, Toast.LENGTH_SHORT).show();
        finish();
    }
}
