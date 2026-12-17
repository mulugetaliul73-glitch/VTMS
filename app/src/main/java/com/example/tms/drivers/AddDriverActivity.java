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
import java.util.Locale;
import java.util.UUID;

public class AddDriverActivity extends AppCompatActivity {

    public static final String EXTRA_CREATED_DRIVER = "extra_created_driver";

    private EditText etDriverName;
    private EditText etLicenseNumber;
    private EditText etPhoneNumber;
    private EditText etJoiningDate;
    private EditText etDesignation;
    private Spinner spStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_driver);

        etDriverName = findViewById(R.id.etAddDriverName);
        etLicenseNumber = findViewById(R.id.etAddDriverLicense);
        etPhoneNumber = findViewById(R.id.etAddDriverPhone);
        etJoiningDate = findViewById(R.id.etAddDriverJoiningDate);
        etDesignation = findViewById(R.id.etAddDriverDesignation);
        spStatus = findViewById(R.id.spAddDriverStatus);

        Button btnCancel = findViewById(R.id.btnCancelAddDriver);
        Button btnAdd = findViewById(R.id.btnSubmitAddDriver);

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                Arrays.asList("Active", "Inactive")
        );
        spStatus.setAdapter(statusAdapter);

        etJoiningDate.setOnClickListener(v -> showJoiningDatePicker());
        btnCancel.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
        btnAdd.setOnClickListener(v -> validateAndAddDriver());
    }

    private void showJoiningDatePicker() {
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

    private void validateAndAddDriver() {
        String name = etDriverName.getText().toString().trim();
        String license = etLicenseNumber.getText().toString().trim();
        String phone = etPhoneNumber.getText().toString().trim();
        String joiningDate = etJoiningDate.getText().toString().trim();
        String designation = etDesignation.getText().toString().trim();
        String status = (String) spStatus.getSelectedItem();

        if (TextUtils.isEmpty(name)) {
            etDriverName.setError("Enter driver name");
            etDriverName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(license)) {
            etLicenseNumber.setError("Enter license number");
            etLicenseNumber.requestFocus();
            return;
        }

        String digitsOnlyPhone = phone.replaceAll("[^0-9]", "");
        if (digitsOnlyPhone.length() < 7 || digitsOnlyPhone.length() > 15) {
            etPhoneNumber.setError("Enter phone number (7-15 digits)");
            etPhoneNumber.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(joiningDate)) {
            etJoiningDate.setError("Select joining date (mm/dd/yyyy)");
            etJoiningDate.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(designation)) {
            etDesignation.setError("Enter designation");
            etDesignation.requestFocus();
            return;
        }

        DriverRecord created = new DriverRecord(
                UUID.randomUUID().toString().substring(0, 6),
                "Driver",
                name,
                license,
                designation,
                status,
                "Joined: " + joiningDate + " | Tel: " + digitsOnlyPhone,
                0.0
        );

        Intent resultIntent = new Intent();
        resultIntent.putExtra(EXTRA_CREATED_DRIVER, created);
        setResult(RESULT_OK, resultIntent);

        Toast.makeText(this, "Driver added: " + name, Toast.LENGTH_SHORT).show();
        finish();
    }
}
