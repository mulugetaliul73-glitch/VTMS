package com.example.tms;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tms.admin.TransportAdminDashboardActivity;
import android.content.Intent;

public class DashboardActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Direct forward to Transport Admin Dashboard
        startActivity(new Intent(this, TransportAdminDashboardActivity.class));
        finish();
    }
}
