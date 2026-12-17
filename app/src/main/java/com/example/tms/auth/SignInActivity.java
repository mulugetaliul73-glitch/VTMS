package com.example.tms.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tms.R;

public class SignInActivity extends AppCompatActivity {

    private EditText etEmailOrUsername;
    private EditText etPassword;
    private TextView tvForgotPassword;
    private Button btnSignIn;
    private Button btnSignInWithGoogle;
    private TextView tvStatus;

    private static final String ALLOWED_DOMAIN = "@bzu.edu.pk";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_in);

        etEmailOrUsername = findViewById(R.id.etEmailOrUsername);
        etPassword = findViewById(R.id.etPassword);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        btnSignIn = findViewById(R.id.btnSignIn);
        btnSignInWithGoogle = findViewById(R.id.btnSignInWithGoogle);
        tvStatus = findViewById(R.id.tvStatus);

        btnSignIn.setOnClickListener(v -> attemptCredentialSignIn());
        btnSignInWithGoogle.setOnClickListener(v -> attemptGoogleSignIn());
        tvForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(SignInActivity.this, PasswordResetActivity.class);
            String currentInput = etEmailOrUsername.getText().toString().trim();
            if (currentInput.contains("@")) {
                intent.putExtra(PasswordResetActivity.EXTRA_PREFILL_EMAIL, currentInput);
            }
            startActivity(intent);
        });
    }

    private void attemptCredentialSignIn() {
        String userInput = etEmailOrUsername.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (TextUtils.isEmpty(userInput)) {
            etEmailOrUsername.setError("Enter user email with BZU domain");
            etEmailOrUsername.requestFocus();
            return;
        }

        if (userInput.contains("@") && !userInput.toLowerCase().endsWith(ALLOWED_DOMAIN)) {
            etEmailOrUsername.setError("Email must use the BZU domain (" + ALLOWED_DOMAIN + ")");
            etEmailOrUsername.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Enter password");
            etPassword.requestFocus();
            return;
        }

        tvStatus.setText("Signed in as: " + userInput);
        Toast.makeText(this, "Sign in successful", Toast.LENGTH_SHORT).show();
    }

    private void attemptGoogleSignIn() {
        tvStatus.setText("Sign in with Google selected (use your BZU account).");
        Toast.makeText(this, "Launching Google Sign-In...", Toast.LENGTH_SHORT).show();
    }
}
