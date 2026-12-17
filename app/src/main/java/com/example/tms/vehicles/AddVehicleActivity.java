package com.example.tms.vehicles;

import android.app.DatePickerDialog;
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
import java.util.Locale;

public class AddVehicleActivity extends AppCompatActivity {

    public static final String EXTRA_VEHICLE_TYPE = "extra_vehicle_type";
    private static final long MAX_IMAGE_BYTES = 5L * 1024L * 1024L;

    private EditText etRegNumber;
    private EditText etVehicleMake;
    private EditText etVehicleModel;
    private EditText etLockedVehicleType;
    private Spinner spFuelType;
    private EditText etCapacity;
    private EditText etEngineNumber;
    private EditText etChassisNumber;
    private Spinner spVehicleStatus;
    private EditText etPurchaseDate;
    private EditText etOwnerName;
    private EditText etRemarks;
    private ImageView ivSelectedVehiclePhoto;
    private TextView tvUploadHint;

    private Uri selectedImageUri;

    private final ActivityResultLauncher<String[]> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    long sizeBytes = getFileSizeBytes(uri);
                    if (sizeBytes > MAX_IMAGE_BYTES) {
                        Toast.makeText(this, "Image exceeds Max 5MB limit", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    selectedImageUri = uri;
                    ivSelectedVehiclePhoto.setImageURI(uri);
                    tvUploadHint.setText("Selected image: " + uri.getLastPathSegment());
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(com.example.tms.R.layout.activity_add_vehicle);

        etRegNumber = findViewById(com.example.tms.R.id.etRegNumber);
        etVehicleMake = findViewById(com.example.tms.R.id.etVehicleMake);
        etVehicleModel = findViewById(com.example.tms.R.id.etVehicleModel);
        etLockedVehicleType = findViewById(com.example.tms.R.id.etLockedVehicleType);
        spFuelType = findViewById(com.example.tms.R.id.spFuelType);
        etCapacity = findViewById(com.example.tms.R.id.etCapacity);
        etEngineNumber = findViewById(com.example.tms.R.id.etEngineNumber);
        etChassisNumber = findViewById(com.example.tms.R.id.etChassisNumber);
        spVehicleStatus = findViewById(com.example.tms.R.id.spVehicleStatus);
        etPurchaseDate = findViewById(com.example.tms.R.id.etPurchaseDate);
        etOwnerName = findViewById(com.example.tms.R.id.etOwnerName);
        etRemarks = findViewById(com.example.tms.R.id.etRemarks);
        ivSelectedVehiclePhoto = findViewById(com.example.tms.R.id.ivSelectedVehiclePhoto);
        tvUploadHint = findViewById(com.example.tms.R.id.tvUploadHint);
        LinearLayout layoutUpload = findViewById(com.example.tms.R.id.layoutUploadVehicleImage);
        Button btnCancel = findViewById(com.example.tms.R.id.btnCancelAddVehicle);
        Button btnAdd = findViewById(com.example.tms.R.id.btnSubmitAddVehicle);

        String lockedType = getIntent().getStringExtra(EXTRA_VEHICLE_TYPE);
        if (TextUtils.isEmpty(lockedType)) {
            lockedType = "Bus";
        }
        etLockedVehicleType.setText(lockedType);
        etLockedVehicleType.setEnabled(false);

        ArrayAdapter<String> fuelAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                Arrays.asList("Diesel", "Petrol", "Hybrid", "Electric")
        );
        spFuelType.setAdapter(fuelAdapter);

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                Arrays.asList("Active", "Inactive")
        );
        spVehicleStatus.setAdapter(statusAdapter);

        etPurchaseDate.setOnClickListener(v -> showDatePicker());

        layoutUpload.setOnClickListener(v -> imagePickerLauncher.launch(new String[]{
                "image/jpeg", "image/png", "image/gif", "image/webp"
        }));

        btnCancel.setOnClickListener(v -> finish());
        btnAdd.setOnClickListener(v -> submitVehicle());
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String formatted = String.format(
                            Locale.US,
                            "%02d/%02d/%04d",
                            month + 1,
                            dayOfMonth,
                            year
                    );
                    etPurchaseDate.setText(formatted);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private long getFileSizeBytes(Uri uri) {
        try (android.database.Cursor cursor = getContentResolver().query(
                uri, new String[]{android.provider.OpenableColumns.SIZE}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(android.provider.OpenableColumns.SIZE);
                if (idx >= 0 && !cursor.isNull(idx)) {
                    return cursor.getLong(idx);
                }
            }
        } catch (Exception ignored) {
        }
        return 0L;
    }

    private void submitVehicle() {
        String reg = etRegNumber.getText().toString().trim();
        String make = etVehicleMake.getText().toString().trim();
        String model = etVehicleModel.getText().toString().trim();
        String type = etLockedVehicleType.getText().toString().trim();
        String fuel = (String) spFuelType.getSelectedItem();
        String status = (String) spVehicleStatus.getSelectedItem();

        if (TextUtils.isEmpty(reg)) {
            etRegNumber.setError("Enter registration number");
            etRegNumber.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(make)) {
            etVehicleMake.setError("Enter vehicle make");
            etVehicleMake.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(model)) {
            etVehicleModel.setError("Enter vehicle model");
            etVehicleModel.requestFocus();
            return;
        }

        Toast.makeText(
                this,
                "Added " + type + " (" + reg + " - " + make + " " + model + ", " + fuel + ", " + status + ")",
                Toast.LENGTH_LONG
        ).show();
        finish();
    }
}
