package com.example.tms.drivers;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tms.R;

public class SelectStaffTypeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_staff_type);

        LinearLayout cardDriver = findViewById(R.id.cardStaffTypeDriver);
        LinearLayout cardOtherStaff = findViewById(R.id.cardStaffTypeOther);
        Button btnCancel = findViewById(R.id.btnCancelStaffType);

        cardDriver.setOnClickListener(v -> {
            Intent intent = new Intent(SelectStaffTypeActivity.this, AddDriverActivity.class);
            startActivity(intent);
        });

        cardOtherStaff.setOnClickListener(v ->
                Toast.makeText(this, "Other Staff form selected", Toast.LENGTH_SHORT).show()
        );

        btnCancel.setOnClickListener(v -> finish());
    }
}
