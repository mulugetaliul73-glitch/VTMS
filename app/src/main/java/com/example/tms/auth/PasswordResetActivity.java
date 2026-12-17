package com.example.tms.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tms.R;

public class PasswordResetActivity extends AppCompatActivity {

    public static final String EXTRA_PREFILL_EMAIL = "extra_prefill_email";
    private static final String ALLOWED_DOMAIN = "@bzu.edu.pk";

    private EditText etResetEmail;
    private Button btnResetPassword;
    private Button btnBackToLogin;
    private TextView tvResetStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_password_reset);

        etResetEmail = findViewById(R.id.etResetEmail);
        btnResetPassword = findViewById(R.id.btnResetPassword);
        btnBackToLogin = findViewById(R.id.btnBackToLogin);
        tvResetStatus = findViewById(R.id.tvResetStatus);

        String prefill = getIntent().getStringExtra(EXTRA_PREFILL_EMAIL);
        if (!TextUtils.isEmpty(prefill)) {
            etResetEmail.setText(prefill);
        }

        btnResetPassword.setOnClickListener(v -> validateAndShowConfirmation());
        btnBackToLogin.setOnClickListener(v -> finish());
    }

    private void validateAndShowConfirmation() {
        String email = etResetEmail.getText().toString().trim();

        if (TextUtils.isEmpty(email) || !email.toLowerCase().endsWith(ALLOWED_DOMAIN)) {
            etResetEmail.setError("Enter a valid BZU email address (" + ALLOWED_DOMAIN + ")");
            etResetEmail.requestFocus();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Confirm Password Reset")
                .setMessage("Send a temporary password to " + email + "?")
                .setPositiveButton("Confirm", (dialog, which) -> sendTemporaryPassword(email))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void sendTemporaryPassword(String email) {
        tvResetStatus.setText("Temporary password sent to " + email + ". Log in with it and update it in your profile.");
        Toast.makeText(this, "Temporary password sent to " + email, Toast.LENGTH_LONG).show();
    }
}
