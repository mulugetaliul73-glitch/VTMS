package com.example.tms.routes;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tms.R;

public class UpdateRouteActivity extends AppCompatActivity {

    public static final String EXTRA_ROUTE_INPUT = "extra_route_input";
    public static final String EXTRA_ROUTE_RESULT = "extra_route_result";

    private EditText etRouteName;
    private EditText etStartLocation;
    private EditText etEndLocation;
    private TransportRoute originalRoute;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_route);

        etRouteName = findViewById(R.id.etUpdateRouteName);
        etStartLocation = findViewById(R.id.etUpdateStartLocation);
        etEndLocation = findViewById(R.id.etUpdateEndLocation);
        Button btnCancel = findViewById(R.id.btnCancelUpdateRoute);
        Button btnUpdate = findViewById(R.id.btnConfirmUpdateRoute);

        originalRoute = (TransportRoute) getIntent().getSerializableExtra(EXTRA_ROUTE_INPUT);
        if (originalRoute != null) {
            etRouteName.setText(originalRoute.getRouteName());
            etStartLocation.setText(originalRoute.getStartLocation());
            etEndLocation.setText(originalRoute.getEndLocation());
        }

        btnCancel.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });

        btnUpdate.setOnClickListener(v -> saveUpdatedRoute());
    }

    private void saveUpdatedRoute() {
        String name = etRouteName.getText().toString().trim();
        String start = etStartLocation.getText().toString().trim();
        String end = etEndLocation.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etRouteName.setError("Please enter route name");
            etRouteName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(start)) {
            etStartLocation.setError("Please enter start location");
            etStartLocation.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(end)) {
            etEndLocation.setError("Please enter end location");
            etEndLocation.requestFocus();
            return;
        }

        TransportRoute updated = new TransportRoute(
                originalRoute != null ? originalRoute.getId() : "",
                name,
                start,
                end
        );

        Intent resultIntent = new Intent();
        resultIntent.putExtra(EXTRA_ROUTE_RESULT, updated);
        setResult(RESULT_OK, resultIntent);

        Toast.makeText(this, "Route updated: " + name, Toast.LENGTH_SHORT).show();
        finish();
    }
}
