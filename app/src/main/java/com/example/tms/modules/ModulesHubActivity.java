package com.example.tms.modules;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tms.R;
import com.example.tms.admin.TransportAdminDashboardActivity;

public class ModulesHubActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modules_hub);

        Button btnTransportManagement = findViewById(R.id.btnTransportManagementModule);
        btnTransportManagement.setOnClickListener(v -> {
            Intent intent = new Intent(ModulesHubActivity.this, TransportAdminDashboardActivity.class);
            startActivity(intent);
        });
    }
}
