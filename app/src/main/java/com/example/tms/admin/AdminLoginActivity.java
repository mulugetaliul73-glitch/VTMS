package com.example.tms.admin;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tms.R;
import com.example.tms.auth.ResetPasswordActivity;

public class AdminLoginActivity extends AppCompatActivity {

    private EditText etAdminUsername;
    private EditText etAdminPassword;
    private TextView tvAdminForgotPassword;
    private Button btnAdminSignIn;
    private Button btnAdminGoogleSignIn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        etAdminUsername = findViewById(R.id.etAdminUsername);
        etAdminPassword = findViewById(R.id.etAdminPassword);
        tvAdminForgotPassword = findViewById(R.id.tvAdminForgotPassword);
        btnAdminSignIn = findViewById(R.id.btnAdminSignIn);
        btnAdminGoogleSignIn = findViewById(R.id.btnAdminGoogleSignIn);

        btnAdminSignIn.setOnClickListener(v -> authenticateAdmin());

        btnAdminGoogleSignIn.setOnClickListener(v -> {
            Toast.makeText(this, "Signing in with Google...", Toast.LENGTH_SHORT).show();
            openAdminDashboard("admin.google@bzu.edu.pk");
        });

        tvAdminForgotPassword.setOnClickListener(v ->
                startActivity(new Intent(AdminLoginActivity.this, ResetPasswordActivity.class))
        );
    }

    private void authenticateAdmin() {
        String username = etAdminUsername.getText().toString().trim();
        String password = etAdminPassword.getText().toString();

        if (TextUtils.isEmpty(username)) {
            etAdminUsername.setError("Enter Transport Admin email or username");
            etAdminUsername.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etAdminPassword.setError("Enter password");
            etAdminPassword.requestFocus();
            return;
        }

        openAdminDashboard(username);
    }

    private void openAdminDashboard(String adminIdentity) {
        Intent intent = new Intent(AdminLoginActivity.this, TransportAdminDashboardActivity.class);
        intent.putExtra(TransportAdminDashboardActivity.EXTRA_ADMIN_USER, adminIdentity);
        startActivity(intent);
        finish();
    }
}
