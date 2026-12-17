package com.example.tms;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.tms.maintenance.VehicleLogsManagementActivity;
import android.content.Intent;

public class VehicleLogsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        startActivity(new Intent(this, VehicleLogsManagementActivity.class));
        finish();
    }
}
