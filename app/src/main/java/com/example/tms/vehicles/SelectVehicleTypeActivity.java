package com.example.tms.vehicles;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class SelectVehicleTypeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(com.example.tms.R.layout.activity_select_vehicle_type);

        bindTypeButton(com.example.tms.R.id.btnTypeBus, "Bus");
        bindTypeButton(com.example.tms.R.id.btnTypeCoaster, "Coaster");
        bindTypeButton(com.example.tms.R.id.btnTypeHiaceVan, "Hiace Van");
        bindTypeButton(com.example.tms.R.id.btnTypeCar, "Car");
        bindTypeButton(com.example.tms.R.id.btnTypeMotorcycle, "Motorcycle");
        bindTypeButton(com.example.tms.R.id.btnTypeGenerator, "Generator");
        bindTypeButton(com.example.tms.R.id.btnTypeTractor, "Tractor");
        bindTypeButton(com.example.tms.R.id.btnTypeAmbulance, "Ambulance");

        Button btnCancel = findViewById(com.example.tms.R.id.btnCancelTypeSelection);
        btnCancel.setOnClickListener(v -> finish());
    }

    private void bindTypeButton(int buttonId, String vehicleType) {
        Button button = findViewById(buttonId);
        button.setOnClickListener(v -> {
            Intent intent = new Intent(SelectVehicleTypeActivity.this, AddVehicleActivity.class);
            intent.putExtra(AddVehicleActivity.EXTRA_VEHICLE_TYPE, vehicleType);
            startActivity(intent);
        });
    }
}
