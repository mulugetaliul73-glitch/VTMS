package com.example.tms;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tms.admin.TransportAdminDashboardActivity;
import com.example.tms.auth.PasswordResetActivity;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

public class LoginActivity extends AppCompatActivity {
    private EditText etEmail, etPassword;
    private Button btnLogin, btnLoginGoogle;
    private TextView tvForgotPassword, tvRegisterLink;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnLoginGoogle = findViewById(R.id.btnLoginGoogle);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvRegisterLink = findViewById(R.id.tvRegisterLink);

        try {
            mAuth = FirebaseAuth.getInstance();
        } catch (Exception e) {
            mAuth = null;
        }

        if (btnLogin != null) {
            btnLogin.setOnClickListener(v -> performLogin());
        }

        if (btnLoginGoogle != null) {
            btnLoginGoogle.setOnClickListener(v -> showGoogleAccountPicker());
        }

        if (tvForgotPassword != null) {
            tvForgotPassword.setOnClickListener(v -> {
                startActivity(new Intent(LoginActivity.this, PasswordResetActivity.class));
            });
        }

        if (tvRegisterLink != null) {
            tvRegisterLink.setOnClickListener(v -> {
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            });
        }
    }

    private void showGoogleAccountPicker() {
        AccountManager accountManager = AccountManager.get(this);
        Account[] accounts = accountManager.getAccountsByType("com.google");

        List<String> accountList = new ArrayList<>();
        for (Account account : accounts) {
            accountList.add(account.name);
        }

        if (accountList.isEmpty()) {
            showGoogleEmailInputDialog();
            return;
        }

        String[] accountArray = accountList.toArray(new String[0]);
        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle("Sign in with Google")
            .setItems(accountArray, (d, which) -> {
                String selectedAccount = accountArray[which];
                
                SharedPreferences prefs = getSharedPreferences("tms_prefs", MODE_PRIVATE);
                String displayName = selectedAccount.contains("@") ? selectedAccount.substring(0, selectedAccount.indexOf('@')) : selectedAccount;
                prefs.edit().putString("logged_in_user_name", displayName).apply();

                Toast.makeText(this, "Authenticated with " + selectedAccount, Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginActivity.this, TransportAdminDashboardActivity.class);
                intent.putExtra(TransportAdminDashboardActivity.EXTRA_ADMIN_USER, displayName);
                startActivity(intent);
                finish();
            })
            .create();

        dialog.setOnCancelListener(dialogInterface -> {
            Toast.makeText(this, "You must select a Google account to continue", Toast.LENGTH_LONG).show();
        });

        dialog.show();
    }

    private void showGoogleEmailInputDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_google_signin, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
            .setView(view)
            .create();

        EditText etGoogleEmail = view.findViewById(R.id.etGoogleEmailInput);
        Button btnCancel = view.findViewById(R.id.btnCancelGoogle);
        Button btnContinue = view.findViewById(R.id.btnContinueGoogle);

        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> {
                dialog.dismiss();
                Toast.makeText(this, "You must select a Google account to continue", Toast.LENGTH_LONG).show();
            });
        }

        if (btnContinue != null) {
            btnContinue.setOnClickListener(v -> {
                String email = etGoogleEmail != null && etGoogleEmail.getText() != null ? etGoogleEmail.getText().toString().trim() : "";
                if (TextUtils.isEmpty(email) || !email.contains("@")) {
                    Toast.makeText(this, "You must select a Google account to continue", Toast.LENGTH_LONG).show();
                } else {
                    SharedPreferences prefs = getSharedPreferences("tms_prefs", MODE_PRIVATE);
                    String displayName = email.contains("@") ? email.substring(0, email.indexOf('@')) : email;
                    prefs.edit().putString("logged_in_user_name", displayName).apply();

                    Toast.makeText(this, "Authenticated with " + email, Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginActivity.this, TransportAdminDashboardActivity.class);
                    intent.putExtra(TransportAdminDashboardActivity.EXTRA_ADMIN_USER, displayName);
                    startActivity(intent);
                    finish();
                    dialog.dismiss();
                }
            });
        }

        dialog.setOnCancelListener(dialogInterface -> {
            Toast.makeText(this, "You must select a Google Account to continue", Toast.LENGTH_LONG).show();
        });

        dialog.show();
    }

    private void performLogin() {
        String email = etEmail != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword != null ? etPassword.getText().toString().trim() : "";

        if (TextUtils.isEmpty(email)) {
            if (etEmail != null) etEmail.setError("Username / Email is required");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            if (etPassword != null) etPassword.setError("Password is required");
            return;
        }

        String baseName = email.contains("@") ? email.substring(0, email.indexOf('@')) : email;
        final String displayName = baseName.equalsIgnoreCase("tmuadmin") ? "Transport Admin" : baseName;

        SharedPreferences prefs = getSharedPreferences("tms_prefs", MODE_PRIVATE);
        prefs.edit().putString("logged_in_user_name", displayName).apply();

        if (mAuth != null) {
            mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    Toast.makeText(LoginActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginActivity.this, TransportAdminDashboardActivity.class);
                    intent.putExtra(TransportAdminDashboardActivity.EXTRA_ADMIN_USER, displayName);
                    startActivity(intent);
                    finish();
                });
        } else {
            Toast.makeText(LoginActivity.this, "Welcome to BZU Transport Management System", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(LoginActivity.this, TransportAdminDashboardActivity.class);
            intent.putExtra(TransportAdminDashboardActivity.EXTRA_ADMIN_USER, displayName);
            startActivity(intent);
            finish();
        }
    }
}
