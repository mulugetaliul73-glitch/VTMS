package com.example.tms.vehicles;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddBusDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_PRESELECTED_TYPE = "extra_preselected_type";
    public static final String EXTRA_CREATED_BUS_RECORD = "extra_created_bus_record";

    private static final List<String> VEHICLE_TYPES = Arrays.asList(
            "Bus", "Coaster", "Hiace Van", "Car", "Motorcycle", "Generator", "Tractor", "Ambulance"
    );
    private static final List<String> FUEL_TYPES = Arrays.asList(
            "Diesel", "Petrol", "Electric", "Hybrid"
    );
    private static final List<String> STATUS_OPTIONS = Arrays.asList(
            "Active", "Inactive"
    );

    private Spinner spVehicleType;
    private EditText etRegistrationNumber;
    private EditText etMake;
    private EditText etModel;
    private Spinner spFuelType;
    private EditText etSeatingCapacity;
    private EditText etChassisNumber;
    private EditText etEngineNumber;
    private EditText etPurchaseDate;
    private Spinner spStatus;
    private ImageView ivBusPreview;
    private TextView tvBusImageLabel;

    @androidx.annotation.Nullable
    private Uri selectedImageUri;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    ivBusPreview.setImageURI(uri);
                    tvBusImageLabel.setText("Image selected: " + uri.getLastPathSegment());
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(com.example.tms.R.layout.activity_add_bus_details);

        spVehicleType = findViewById(com.example.tms.R.id.spBusVehicleType);
        etRegistrationNumber = findViewById(com.example.tms.R.id.etBusRegNumber);
        etMake = findViewById(com.example.tms.R.id.etBusMake);
        etModel = findViewById(com.example.tms.R.id.etBusModel);
        spFuelType = findViewById(com.example.tms.R.id.spBusFuelType);
        etSeatingCapacity = findViewById(com.example.tms.R.id.etBusSeatingCapacity);
        etChassisNumber = findViewById(com.example.tms.R.id.etBusChassisNumber);
        etEngineNumber = findViewById(com.example.tms.R.id.etBusEngineNumber);
        etPurchaseDate = findViewById(com.example.tms.R.id.etBusPurchaseDate);
        spStatus = findViewById(com.example.tms.R.id.spBusStatus);
        ivBusPreview = findViewById(com.example.tms.R.id.ivBusPreview);
        tvBusImageLabel = findViewById(com.example.tms.R.id.tvBusImageLabel);

        LinearLayout boxUploadImage = findViewById(com.example.tms.R.id.boxUploadBusImage);
        Button btnCancel = findViewById(com.example.tms.R.id.btnCancelBusDetails);
        Button btnAddVehicle = findViewById(com.example.tms.R.id.btnSaveAddVehicle);

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, VEHICLE_TYPES
        );
        spVehicleType.setAdapter(typeAdapter);

        String preselected = getIntent().getStringExtra(EXTRA_PRESELECTED_TYPE);
        String defaultType = !TextUtils.isEmpty(preselected) ? preselected : "Bus";
        int typeIndex = VEHICLE_TYPES.indexOf(defaultType);
        if (typeIndex >= 0) {
            spVehicleType.setSelection(typeIndex);
        }

        spFuelType.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, FUEL_TYPES
        ));
        spStatus.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, STATUS_OPTIONS
        ));

        etPurchaseDate.setOnClickListener(v -> openPurchaseDatePicker());
        boxUploadImage.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        btnCancel.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
        btnAddVehicle.setOnClickListener(v -> validateAndSubmitBus());
    }

    private void openPurchaseDatePicker() {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String formatted = String.format(
                            Locale.US, "%02d/%02d/%04d", month + 1, dayOfMonth, year
                    );
                    etPurchaseDate.setText(formatted);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void validateAndSubmitBus() {
        String vehicleType = (String) spVehicleType.getSelectedItem();
        String regNumber = etRegistrationNumber.getText().toString().trim();
        String make = etMake.getText().toString().trim();
        String model = etModel.getText().toString().trim();
        String fuelType = (String) spFuelType.getSelectedItem();
        String capacityRaw = etSeatingCapacity.getText().toString().trim();
        String chassisNumber = etChassisNumber.getText().toString().trim();
        String engineNumber = etEngineNumber.getText().toString().trim();
        String purchaseDate = etPurchaseDate.getText().toString().trim();
        String status = (String) spStatus.getSelectedItem();

        if (TextUtils.isEmpty(regNumber)) {
            etRegistrationNumber.setError("Enter registration / license plate number");
            etRegistrationNumber.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(make)) {
            etMake.setError("Enter vehicle make");
            etMake.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(model)) {
            etModel.setError("Enter vehicle model");
            etModel.requestFocus();
            return;
        }

        int seatingCapacity = 0;
        if (!TextUtils.isEmpty(capacityRaw)) {
            try {
                seatingCapacity = Integer.parseInt(capacityRaw);
            } catch (NumberFormatException e) {
                etSeatingCapacity.setError("Enter a valid seating capacity");
                etSeatingCapacity.requestFocus();
                return;
            }
        }

        if (TextUtils.isEmpty(chassisNumber)) {
            etChassisNumber.setError("Enter chassis number");
            etChassisNumber.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(engineNumber)) {
            etEngineNumber.setError("Enter engine number");
            etEngineNumber.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(purchaseDate)) {
            etPurchaseDate.setError("Select purchase date");
            etPurchaseDate.requestFocus();
            return;
        }

        BusDetailsRecord record = new BusDetailsRecord(
                vehicleType,
                regNumber,
                make,
                model,
                fuelType,
                seatingCapacity,
                chassisNumber,
                engineNumber,
                purchaseDate,
                status,
                selectedImageUri
        );

        Intent resultIntent = new Intent();
        resultIntent.putExtra(EXTRA_CREATED_BUS_RECORD, record);
        setResult(RESULT_OK, resultIntent);

        Toast.makeText(
                this,
                "Added " + vehicleType + " (" + regNumber + ") to Vehicle Management",
                Toast.LENGTH_SHORT
        ).show();
        finish();
    }
}
