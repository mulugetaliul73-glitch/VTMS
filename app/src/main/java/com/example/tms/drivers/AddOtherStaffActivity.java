package com.example.tms.drivers;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tms.R;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Locale;

public class AddOtherStaffActivity extends AppCompatActivity {

    private EditText etStaffName;
    private EditText etEmployeeId;
    private EditText etPhoneNumber;
    private EditText etJoiningDate;
    private EditText etDesignation;
    private Spinner spStaffType;
    private Spinner spStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_staff_member);

        etStaffName = findViewById(R.id.etStaffName);
        etEmployeeId = findViewById(R.id.etEmployeeId);
        etPhoneNumber = findViewById(R.id.etStaffPhone);
        etJoiningDate = findViewById(R.id.etStaffJoiningDate);
        etDesignation = findViewById(R.id.etStaffDesignation);
        spStaffType = findViewById(R.id.spStaffType);
        spStatus = findViewById(R.id.spStaffStatus);

        Button btnCancel = findViewById(R.id.btnCancelStaffMember);
        Button btnAdd = findViewById(R.id.btnAddStaffMember);

        spStaffType.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                Arrays.asList("Administrative Staff", "Conductor / Helper", "Workshop / Maintenance", "Other Staff")
        ));

        spStatus.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                Arrays.asList("Active", "Inactive")
        ));

        etJoiningDate.setOnClickListener(v -> showDatePicker());
        btnCancel.setOnClickListener(v -> finish());
        btnAdd.setOnClickListener(v -> validateAndSaveStaff());
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String formatted = String.format(
                            Locale.US, "%02d/%02d/%04d", month + 1, dayOfMonth, year
                    );
                    etJoiningDate.setText(formatted);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void validateAndSaveStaff() {
        String name = etStaffName.getText().toString().trim();
        String empId = etEmployeeId.getText().toString().trim();
        String phone = etPhoneNumber.getText().toString().trim();
        String joiningDate = etJoiningDate.getText().toString().trim();
        String designation = etDesignation.getText().toString().trim();
        String staffType = (String) spStaffType.getSelectedItem();
        String status = (String) spStatus.getSelectedItem();

        if (TextUtils.isEmpty(name)) {
            etStaffName.setError("Enter staff name");
            etStaffName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(empId)) {
            etEmployeeId.setError("Enter employee ID");
            etEmployeeId.requestFocus();
            return;
        }
        String digits = phone.replaceAll("[^0-9]", "");
        if (digits.length() < 7 || digits.length() > 15) {
            etPhoneNumber.setError("Enter phone number (7-15 digits)");
            etPhoneNumber.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(joiningDate)) {
            etJoiningDate.setError("Select joining date");
            etJoiningDate.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(designation)) {
            etDesignation.setError("Enter designation");
            etDesignation.requestFocus();
            return;
        }

        Toast.makeText(
                this,
                "Added " + staffType + ": " + name + " (" + empId + ", " + status + ")",
                Toast.LENGTH_SHORT
        ).show();
        finish();
    }
}
