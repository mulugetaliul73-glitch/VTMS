package com.example.tms;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tms.admin.TransportAdminDashboardActivity;
import com.google.firebase.auth.FirebaseAuth;

public class RegisterActivity extends AppCompatActivity {

    private EditText etFullName, etEmail, etPassword;
    private Spinner spRole;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etFullName = findViewById(R.id.etRegFullName);
        etEmail = findViewById(R.id.etRegEmail);
        etPassword = findViewById(R.id.etRegPassword);
        spRole = findViewById(R.id.spRegRole);
        Button btnRegister = findViewById(R.id.btnSubmitRegister);
        Button btnBack = findViewById(R.id.btnBackToLogin);

        try {
            mAuth = FirebaseAuth.getInstance();
        } catch (Exception e) {
            mAuth = null;
        }

        String[] roles = {"Transport Officer (TO)", "Chairman Transport Comm. (CTC)", "Vice Chancellor (VC)", "Driver / Staff", "Requester"};
        if (spRole != null) {
            spRole.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, roles));
        }

        if (btnRegister != null) {
            btnRegister.setOnClickListener(v -> performRegistration());
        }

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                finish();
            });
        }
    }

    private void performRegistration() {
        String name = etFullName != null ? etFullName.getText().toString().trim() : "";
        String email = etEmail != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword != null ? etPassword.getText().toString().trim() : "";

        if (TextUtils.isEmpty(name)) {
            if (etFullName != null) etFullName.setError("Full name is required");
            return;
        }

        if (TextUtils.isEmpty(email)) {
            if (etEmail != null) etEmail.setError("Email is required");
            return;
        }

        if (TextUtils.isEmpty(password) || password.length() < 6) {
            if (etPassword != null) etPassword.setError("Password must be at least 6 characters");
            return;
        }

        SharedPreferences prefs = getSharedPreferences("tms_prefs", MODE_PRIVATE);
        prefs.edit().putString("logged_in_user_name", name).apply();

        if (mAuth != null) {
            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(RegisterActivity.this, "Welcome, " + name + "!", Toast.LENGTH_LONG).show();
                            Intent intent = new Intent(RegisterActivity.this, TransportAdminDashboardActivity.class);
                            intent.putExtra(TransportAdminDashboardActivity.EXTRA_ADMIN_USER, name);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(RegisterActivity.this, "Registration failed: " + (task.getException() != null ? task.getException().getMessage() : "Unknown error"), Toast.LENGTH_LONG).show();
                        }
                    });
        } else {
            Toast.makeText(this, "Welcome, " + name + "!", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(RegisterActivity.this, TransportAdminDashboardActivity.class);
            intent.putExtra(TransportAdminDashboardActivity.EXTRA_ADMIN_USER, name);
            startActivity(intent);
            finish();
        }
    }
}
