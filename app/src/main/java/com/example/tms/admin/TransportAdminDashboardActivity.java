package com.example.tms.admin;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class TransportAdminDashboardActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    public static final String EXTRA_ADMIN_USER = "extra_admin_user";

    private DrawerLayout drawerLayout;
    private NavigationView navView;

    private TextView tvWelcomeAdmin;
    private TextView tvTotalVehicles;
    private TextView tvActiveDrivers;
    private TextView tvTotalRevenue;
    private TextView tvPendingRequests;
    private TextView tvRequestStatusSummary;
    private ProgressBar pbActiveVehicles;
    private ProgressBar pbActiveDrivers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(com.example.tms.R.layout.activity_transport_admin_dashboard);

        drawerLayout = findViewById(com.example.tms.R.id.drawerLayout);
        navView = findViewById(com.example.tms.R.id.navView);
        if (navView != null) {
            navView.setNavigationItemSelectedListener(this);
            navView.setBackgroundColor(android.graphics.Color.parseColor("#FFFFFF"));

            int[][] states = new int[][] {
                new int[] { android.R.attr.state_checked },
                new int[] { -android.R.attr.state_checked }
            };
            int[] colors = new int[] {
                android.graphics.Color.parseColor("#1565C0"), // blue for active selection
                android.graphics.Color.parseColor("#0B1333")  // dark text for normal items
            };
            android.content.res.ColorStateList colorStateList = new android.content.res.ColorStateList(states, colors);
            navView.setItemTextColor(colorStateList);
            navView.setItemIconTintList(colorStateList);
            navView.setItemBackgroundResource(com.example.tms.R.drawable.bg_nav_item_selected);
        }

        tvWelcomeAdmin = findViewById(com.example.tms.R.id.tvWelcomeAdmin);
        tvTotalVehicles = findViewById(com.example.tms.R.id.tvTotalVehicles);
        tvActiveDrivers = findViewById(com.example.tms.R.id.tvActiveDrivers);
        tvTotalRevenue = findViewById(com.example.tms.R.id.tvTotalRevenue);
        tvPendingRequests = findViewById(com.example.tms.R.id.tvPendingRequests);
        tvRequestStatusSummary = findViewById(com.example.tms.R.id.tvRequestStatusSummary);
        pbActiveVehicles = findViewById(com.example.tms.R.id.pbActiveVehicles);
        pbActiveDrivers = findViewById(com.example.tms.R.id.pbActiveDrivers);

        String adminUser = getIntent().getStringExtra(EXTRA_ADMIN_USER);
        if (adminUser == null || adminUser.isEmpty()) {
            android.content.SharedPreferences prefs = getSharedPreferences("tms_prefs", MODE_PRIVATE);
            adminUser = prefs.getString("logged_in_user_name", "Transport Admin");
        } else {
            android.content.SharedPreferences prefs = getSharedPreferences("tms_prefs", MODE_PRIVATE);
            prefs.edit().putString("logged_in_user_name", adminUser).apply();
        }

        if (tvWelcomeAdmin != null) {
            tvWelcomeAdmin.setText("Welcome, " + adminUser + "!");
        }

        bindDashboardMetrics(74, 5, 3360953L, 1, 0, 1, 0);
        setupActions();
    }

    private void bindDashboardMetrics(
            int totalVehicles,
            int activeDrivers,
            long totalRevenue,
            int pendingRequests,
            int approvedCount,
            int pendingCount,
            int rejectedCount
    ) {
        tvTotalVehicles.setText(String.valueOf(totalVehicles));
        tvActiveDrivers.setText(String.valueOf(activeDrivers));
        tvTotalRevenue.setText(String.valueOf(totalRevenue));
        tvPendingRequests.setText(String.valueOf(pendingRequests));

        pbActiveVehicles.setProgress(Math.min(totalVehicles, pbActiveVehicles.getMax()));
        pbActiveDrivers.setProgress(Math.min(activeDrivers, pbActiveDrivers.getMax()));

        tvRequestStatusSummary.setText(
                "Approved: " + approvedCount
                        + "  |  Pending: " + pendingCount
                        + "  |  Rejected: " + rejectedCount
        );
    }

    private void setupActions() {
        Button btnOpenMenu = findViewById(com.example.tms.R.id.btnOpenMenu);
        Button btnBackToDashboard = findViewById(com.example.tms.R.id.btnBackToDashboard);
        Button btnLogout = findViewById(com.example.tms.R.id.btnLogout);
        View btnOpenMenuHeader = findViewById(com.example.tms.R.id.btnOpenMenuHeader);

        if (btnOpenMenu != null) btnOpenMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
        if (btnOpenMenuHeader != null) btnOpenMenuHeader.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
        if (btnBackToDashboard != null) btnBackToDashboard.setOnClickListener(v ->
                Toast.makeText(this, "Transport Admin Dashboard", Toast.LENGTH_SHORT).show()
        );
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                startActivity(new android.content.Intent(this, com.example.tms.LoginActivity.class));
                finish();
            });
        }

        findViewById(com.example.tms.R.id.btnManageVehicles).setOnClickListener(v ->
                startActivity(new android.content.Intent(this, com.example.tms.vehicles.FleetManagementActivity.class))
        );
        findViewById(com.example.tms.R.id.btnReviewRequests).setOnClickListener(v ->
                startActivity(new android.content.Intent(this, com.example.tms.requests.VehicleRequestsActivity.class))
        );
        findViewById(com.example.tms.R.id.btnDriverManagement).setOnClickListener(v ->
                startActivity(new android.content.Intent(this, com.example.tms.drivers.DriverManagementActivity.class))
        );
        findViewById(com.example.tms.R.id.btnRouteManagement).setOnClickListener(v ->
                startActivity(new android.content.Intent(this, com.example.tms.routes.RouteManagementActivity.class))
        );
        findViewById(com.example.tms.R.id.btnBudgetManagement).setOnClickListener(v ->
                startActivity(new android.content.Intent(this, com.example.tms.maintenance.VehicleLogsManagementActivity.class))
        );
        findViewById(com.example.tms.R.id.btnPrintRouteSheet).setOnClickListener(v ->
                startActivity(new android.content.Intent(this, com.example.tms.maintenance.VehicleLogsManagementActivity.class))
        );

        View btnNavVehicles = findViewById(com.example.tms.R.id.btnNavVehicles);
        View btnNavDrivers = findViewById(com.example.tms.R.id.btnNavDrivers);
        View btnNavRequests = findViewById(com.example.tms.R.id.btnNavRequests);
        View btnNavMore = findViewById(com.example.tms.R.id.btnNavMore);

        if (btnNavVehicles != null) btnNavVehicles.setOnClickListener(v -> startActivity(new android.content.Intent(this, com.example.tms.vehicles.FleetManagementActivity.class)));
        if (btnNavDrivers != null) btnNavDrivers.setOnClickListener(v -> startActivity(new android.content.Intent(this, com.example.tms.drivers.DriverManagementActivity.class)));
        if (btnNavRequests != null) btnNavRequests.setOnClickListener(v -> startActivity(new android.content.Intent(this, com.example.tms.requests.VehicleRequestsActivity.class)));
        if (btnNavMore != null) btnNavMore.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        String title = item.getTitle() != null ? item.getTitle().toString() : "";
        android.content.Intent intent = null;

        if (title.contains("Dashboard")) {
            Toast.makeText(this, "Already on Admin Dashboard", Toast.LENGTH_SHORT).show();
        } else if (title.contains("Vehicle Management")) {
            intent = new android.content.Intent(this, com.example.tms.vehicles.FleetManagementActivity.class);
        } else if (title.contains("Driver Management")) {
            intent = new android.content.Intent(this, com.example.tms.drivers.DriverManagementActivity.class);
        } else if (title.contains("Route Management")) {
            intent = new android.content.Intent(this, com.example.tms.routes.RouteManagementActivity.class);
        } else if (title.contains("Area Management")) {
            intent = new android.content.Intent(this, com.example.tms.routes.AreaManagementActivity.class);
        } else if (title.contains("Transport Stop")) {
            intent = new android.content.Intent(this, com.example.tms.routes.TransportStopsActivity.class);
        } else if (title.contains("Route Assignment")) {
            intent = new android.content.Intent(this, com.example.tms.routes.RouteAssignmentActivity.class);
        } else if (title.contains("Vehicle Logs")) {
            intent = new android.content.Intent(this, com.example.tms.maintenance.VehicleLogsManagementActivity.class);
        } else if (title.contains("Vehicle Rates")) {
            intent = new android.content.Intent(this, com.example.tms.vehicles.VehicleRatesActivity.class);
        } else if (title.contains("Event Hire")) {
            intent = new android.content.Intent(this, com.example.tms.vehicles.EventHireActivity.class);
        } else if (title.contains("Inventory")) {
            intent = new android.content.Intent(this, com.example.tms.maintenance.VehicleLogsManagementActivity.class);
        } else if (title.contains("Budget") || title.contains("Expenditure")) {
            intent = new android.content.Intent(this, com.example.tms.maintenance.VehicleLogsManagementActivity.class);
        } else if (title.contains("Report")) {
            intent = new android.content.Intent(this, com.example.tms.vehicles.VehicleSalesActivity.class);
        } else if (title.contains("Settings") || item.getItemId() == com.example.tms.R.id.nav_settings) {
            intent = new android.content.Intent(this, com.example.tms.SettingsActivity.class);
        } else {
            showModuleMessage(title);
        }

        if (intent != null) {
            startActivity(intent);
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void showModuleMessage(String moduleName) {
        Toast.makeText(this, "Selected: " + moduleName, Toast.LENGTH_SHORT).show();
    }
}
