package com.example.tms.vehicles;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class UpdateVehicleActivity extends AppCompatActivity {

    public static final String EXTRA_VEHICLE_TO_EDIT = "extra_vehicle_to_edit";
    public static final String EXTRA_UPDATED_VEHICLE = "extra_updated_vehicle";

    private static final List<String> VEHICLE_TYPES = Arrays.asList(
            "Bus", "Coaster", "Hiace Van", "Car", "Motorcycle", "Generator", "Tractor", "Ambulance"
    );
    private static final List<String> FUEL_TYPES = Arrays.asList(
            "Diesel", "Petrol", "Electric", "Hybrid"
    );
    private static final List<String> STATUS_OPTIONS = Arrays.asList(
            "Active", "Inactive"
    );

    private EditText etRegNumber;
    private EditText etVehicleMake;
    private EditText etVehicleModel;
    private Spinner spVehicleType;
    private Spinner spFuelType;
    private EditText etCapacity;
    private EditText etEngineNumber;
    private EditText etChassisNumber;
    private Spinner spStatus;
    private EditText etPurchaseDate;
    private EditText etOwnerName;
    private EditText etRemarks;
    private ImageView ivCurrentImage;
    private TextView tvImageStatus;

    private VehicleDetailInfo originalVehicle;
    @Nullable
    private String currentImageUri;
    private int fallbackResId = android.R.drawable.ic_menu_myplaces;

    private final ActivityResultLauncher<String> pickReplacementImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    currentImageUri = uri.toString();
                    ivCurrentImage.setImageURI(uri);
                    tvImageStatus.setText("New image selected");
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(com.example.tms.R.layout.activity_update_vehicle);

        etRegNumber = findViewById(com.example.tms.R.id.etEditRegNumber);
        etVehicleMake = findViewById(com.example.tms.R.id.etEditVehicleMake);
        etVehicleModel = findViewById(com.example.tms.R.id.etEditVehicleModel);
        spVehicleType = findViewById(com.example.tms.R.id.spEditVehicleType);
        spFuelType = findViewById(com.example.tms.R.id.spEditFuelType);
        etCapacity = findViewById(com.example.tms.R.id.etEditCapacity);
        etEngineNumber = findViewById(com.example.tms.R.id.etEditEngineNumber);
        etChassisNumber = findViewById(com.example.tms.R.id.etEditChassisNumber);
        spStatus = findViewById(com.example.tms.R.id.spEditStatus);
        etPurchaseDate = findViewById(com.example.tms.R.id.etEditPurchaseDate);
        etOwnerName = findViewById(com.example.tms.R.id.etEditOwnerName);
        etRemarks = findViewById(com.example.tms.R.id.etEditRemarks);
        ivCurrentImage = findViewById(com.example.tms.R.id.ivEditCurrentImage);
        tvImageStatus = findViewById(com.example.tms.R.id.tvEditImageStatus);

        Button btnReplaceImage = findViewById(com.example.tms.R.id.btnReplaceVehicleImage);
        ImageButton btnRemoveImage = findViewById(com.example.tms.R.id.btnRemoveVehicleImage);
        Button btnCancel = findViewById(com.example.tms.R.id.btnCancelUpdateVehicle);
        Button btnUpdate = findViewById(com.example.tms.R.id.btnSubmitUpdateVehicle);

        spVehicleType.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, VEHICLE_TYPES
        ));
        spFuelType.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, FUEL_TYPES
        ));
        spStatus.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, STATUS_OPTIONS
        ));

        originalVehicle = (VehicleDetailInfo) getIntent().getSerializableExtra(EXTRA_VEHICLE_TO_EDIT);
        if (originalVehicle != null) {
            prefillExistingData(originalVehicle);
        }

        etPurchaseDate.setOnClickListener(v -> showDatePicker());
        btnReplaceImage.setOnClickListener(v -> pickReplacementImageLauncher.launch("image/*"));
        btnRemoveImage.setOnClickListener(v -> {
            currentImageUri = null;
            ivCurrentImage.setImageResource(fallbackResId);
            tvImageStatus.setText("Image removed");
        });
        btnCancel.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
        btnUpdate.setOnClickListener(v -> saveUpdatedVehicle());
    }

    private void prefillExistingData(VehicleDetailInfo item) {
        etRegNumber.setText(dashToEmpty(item.getRegistrationNumber()));
        etVehicleMake.setText(dashToEmpty(item.getMake()));
        etVehicleModel.setText(dashToEmpty(item.getModel()));
        etCapacity.setText(dashToEmpty(item.getCapacity()));
        etEngineNumber.setText(dashToEmpty(item.getEngineNumber()));
        etChassisNumber.setText(dashToEmpty(item.getChassisNumber()));
        etPurchaseDate.setText(dashToEmpty(item.getPurchaseDate()));
        etOwnerName.setText(dashToEmpty(item.getOwnerName()));
        etRemarks.setText(dashToEmpty(item.getRemarksOrDash()));

        selectSpinnerValue(spVehicleType, VEHICLE_TYPES, item.getType());
        selectSpinnerValue(spFuelType, FUEL_TYPES, item.getFuelType());
        selectSpinnerValue(spStatus, STATUS_OPTIONS, item.getStatus());

        currentImageUri = item.getImageUri();
        fallbackResId = item.getFallbackImageRes() != 0 ? item.getFallbackImageRes() : fallbackResId;
        if (currentImageUri != null && !currentImageUri.trim().isEmpty()) {
            try {
                ivCurrentImage.setImageURI(Uri.parse(currentImageUri));
                tvImageStatus.setText("Current Image");
            } catch (Exception e) {
                ivCurrentImage.setImageResource(fallbackResId);
            }
        } else {
            ivCurrentImage.setImageResource(fallbackResId);
        }
    }

    private void selectSpinnerValue(Spinner spinner, List<String> options, String value) {
        for (int i = 0; i < options.size(); i++) {
            if (options.get(i).equalsIgnoreCase(value)) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private String dashToEmpty(String text) {
        return "-".equals(text) ? "" : text;
    }

    private void showDatePicker() {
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

    private void saveUpdatedVehicle() {
        String regNumber = etRegNumber.getText().toString().trim();
        String make = etVehicleMake.getText().toString().trim();
        String model = etVehicleModel.getText().toString().trim();
        String type = (String) spVehicleType.getSelectedItem();
        String fuelType = (String) spFuelType.getSelectedItem();
        String capacity = etCapacity.getText().toString().trim();
        String engineNumber = etEngineNumber.getText().toString().trim();
        String chassisNumber = etChassisNumber.getText().toString().trim();
        String status = (String) spStatus.getSelectedItem();
        String purchaseDate = etPurchaseDate.getText().toString().trim();
        String ownerName = etOwnerName.getText().toString().trim();
        String remarks = etRemarks.getText().toString().trim();

        if (TextUtils.isEmpty(regNumber)) {
            etRegNumber.setError("Registration number is required");
            etRegNumber.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(make)) {
            etVehicleMake.setError("Vehicle make is required");
            etVehicleMake.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(model)) {
            etVehicleModel.setError("Vehicle model is required");
            etVehicleModel.requestFocus();
            return;
        }

        VehicleDetailInfo updated = new VehicleDetailInfo(
                regNumber,
                make,
                model,
                type,
                fuelType,
                capacity,
                status,
                currentImageUri,
                fallbackResId,
                engineNumber,
                chassisNumber,
                purchaseDate,
                ownerName,
                remarks
        );

        Intent result = new Intent();
        result.putExtra(EXTRA_UPDATED_VEHICLE, updated);
        setResult(RESULT_OK, result);

        Toast.makeText(this, "Updated vehicle " + regNumber, Toast.LENGTH_SHORT).show();
        finish();
    }
}
