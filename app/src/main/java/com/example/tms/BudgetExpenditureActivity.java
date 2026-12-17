package com.example.tms;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.tms.admin.TransportAdminDashboardActivity;

public class BudgetExpenditureActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        startActivity(new Intent(this, TransportAdminDashboardActivity.class));
        finish();
    }
}
