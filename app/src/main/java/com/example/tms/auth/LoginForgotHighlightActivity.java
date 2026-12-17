package com.example.tms.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tms.R;

public class LoginForgotHighlightActivity extends AppCompatActivity {

    public static final String EXTRA_USING_TEMP_PASSWORD = "extra_using_temp_password";

    private EditText etUsername;
    private EditText etPassword;
    private TextView tvForgotYourPassword;
    private Button btnSignIn;
    private Button btnSignInWithGoogle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_forgot_highlight);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        tvForgotYourPassword = findViewById(R.id.tvForgotYourPassword);
        btnSignIn = findViewById(R.id.btnSignIn);
        btnSignInWithGoogle = findViewById(R.id.btnSignInWithGoogle);

        tvForgotYourPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginForgotHighlightActivity.this, PasswordResetActivity.class);
            String currentUser = etUsername.getText().toString().trim();
            if (currentUser.contains("@")) {
                intent.putExtra(PasswordResetActivity.EXTRA_PREFILL_EMAIL, currentUser);
            }
            startActivity(intent);
        });

        btnSignIn.setOnClickListener(v -> handleSignIn());

        btnSignInWithGoogle.setOnClickListener(v ->
                Toast.makeText(this, "Sign in with Google selected", Toast.LENGTH_SHORT).show()
        );
    }

    private void handleSignIn() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (TextUtils.isEmpty(username)) {
            etUsername.setError("Please enter your username");
            etUsername.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Please enter your password");
            etPassword.requestFocus();
            return;
        }

        boolean isTemporaryPassword = password.startsWith("TEMP-");
        if (isTemporaryPassword) {
            new AlertDialog.Builder(this)
                    .setTitle("Temporary Password Detected")
                    .setMessage("You logged in with a temporary password. Change your password immediately in profile settings for security.")
                    .setPositiveButton("Update Now", (dialog, which) -> openProfileChangePassword(true))
                    .setNegativeButton("Continue", (dialog, which) -> proceedToApp(true))
                    .show();
        } else {
            proceedToApp(false);
        }
    }

    private void openProfileChangePassword(boolean usingTempPassword) {
        Toast.makeText(
                this,
                "Opening Profile Settings -> Change Password (temp=" + usingTempPassword + ")",
                Toast.LENGTH_SHORT
        ).show();
    }

    private void proceedToApp(boolean usingTempPassword) {
        Toast.makeText(
                this,
                "Signed in as " + etUsername.getText().toString().trim()
                        + (usingTempPassword ? " (update password in profile settings)" : ""),
                Toast.LENGTH_LONG
        ).show();
    }
}
