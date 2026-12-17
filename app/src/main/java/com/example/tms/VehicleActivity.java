package com.example.tms;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.tms.vehicles.FleetManagementActivity;
import android.content.Intent;

public class VehicleActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        startActivity(new Intent(this, FleetManagementActivity.class));
        finish();
    }
}
