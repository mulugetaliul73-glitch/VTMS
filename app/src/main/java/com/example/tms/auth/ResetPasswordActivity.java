package com.example.tms.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tms.R;

public class ResetPasswordActivity extends AppCompatActivity {

    private EditText etResetEmail;
    private Button btnResetPassword;
    private TextView tvResetResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password_fig2);

        etResetEmail = findViewById(R.id.etResetEmail);
        btnResetPassword = findViewById(R.id.btnResetPassword);
        tvResetResult = findViewById(R.id.tvResetResult);

        btnResetPassword.setOnClickListener(v -> validateAndConfirmReset());
    }

    private void validateAndConfirmReset() {
        String email = etResetEmail.getText().toString().trim();

        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etResetEmail.setError("Please enter a valid email address");
            etResetEmail.requestFocus();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Reset Password")
                .setMessage("Send password reset / temporary password to " + email + "?")
                .setPositiveButton("Confirm", (dialog, which) -> performReset(email))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void performReset(String email) {
        tvResetResult.setText("Password reset request submitted for " + email + ".");
        Toast.makeText(this, "Reset instructions sent to " + email, Toast.LENGTH_LONG).show();
    }
}
