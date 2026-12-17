package com.example.tms.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tms.R;

public class ChangePasswordActivity extends AppCompatActivity {

    private EditText etCurrentPassword;
    private EditText etNewPassword;
    private EditText etConfirmNewPassword;
    private Button btnSubmitChangePassword;
    private TextView tvChangePasswordStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password_sec33);

        etCurrentPassword = findViewById(R.id.etCurrentPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmNewPassword = findViewById(R.id.etConfirmNewPassword);
        btnSubmitChangePassword = findViewById(R.id.btnSubmitChangePassword);
        tvChangePasswordStatus = findViewById(R.id.tvChangePasswordStatus);

        btnSubmitChangePassword.setOnClickListener(v -> submitPasswordChange());
    }

    private void submitPasswordChange() {
        String currentPass = etCurrentPassword.getText().toString();
        String newPass = etNewPassword.getText().toString();
        String confirmPass = etConfirmNewPassword.getText().toString();

        if (TextUtils.isEmpty(currentPass)) {
            etCurrentPassword.setError("Enter your current password");
            etCurrentPassword.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(newPass)) {
            etNewPassword.setError("Enter your new password");
            etNewPassword.requestFocus();
            return;
        }

        if (newPass.length() < 6) {
            etNewPassword.setError("New password must be at least 6 characters");
            etNewPassword.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(confirmPass)) {
            etConfirmNewPassword.setError("Confirm your new password");
            etConfirmNewPassword.requestFocus();
            return;
        }

        if (!newPass.equals(confirmPass)) {
            etConfirmNewPassword.setError("Passwords do not match");
            etConfirmNewPassword.requestFocus();
            return;
        }

        tvChangePasswordStatus.setText("Password changed successfully.");
        Toast.makeText(this, "Password updated successfully", Toast.LENGTH_SHORT).show();
        etCurrentPassword.setText("");
        etNewPassword.setText("");
        etConfirmNewPassword.setText("");
    }
}
