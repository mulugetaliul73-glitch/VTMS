package com.example.tms;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

/**
 * VehicleSalesActivity wrapper linking to com.example.tms.vehicles.VehicleSalesActivity.
 */
public class VehicleSalesActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        startActivity(new Intent(this, com.example.tms.vehicles.VehicleSalesActivity.class));
        finish();
    }
}
