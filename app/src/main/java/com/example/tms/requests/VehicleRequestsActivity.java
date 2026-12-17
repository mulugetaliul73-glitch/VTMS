package com.example.tms.requests;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tms.R;
import com.example.tms.model.VehicleRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VehicleRequestsActivity extends AppCompatActivity {

    private final List<VehicleRequest> requestList = new ArrayList<>();
    private VehicleRequestsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehicle_requests);

        RecyclerView rvRequests = findViewById(R.id.rvRequests);

        seedSampleRequests();

        rvRequests.setLayoutManager(new LinearLayoutManager(this));
        adapter = new VehicleRequestsAdapter(requestList, new VehicleRequestsAdapter.OnRequestActionListener() {
            @Override
            public void onApprove(VehicleRequest request, int position) {
                request.setStatus("APPROVED");
                adapter.notifyItemChanged(position);
                Toast.makeText(VehicleRequestsActivity.this, "Request Approved Successfully", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onReject(VehicleRequest request, int position) {
                request.setStatus("REJECTED");
                adapter.notifyItemChanged(position);
                Toast.makeText(VehicleRequestsActivity.this, "Request Rejected", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onViewRemarks(VehicleRequest request) {
                showViewRequestModal(request);
            }
        });
        rvRequests.setAdapter(adapter);
    }

    private void seedSampleRequests() {
        requestList.add(new VehicleRequest("1049", "Instructor Staff", "Trip to Multan Airport", "Multan Airport", true, "PENDING"));
        requestList.add(new VehicleRequest("1050", "Student Body", "Lahore Campus Tour", "Lahore", true, "PENDING_TO"));
    }

    private void showViewRequestModal(VehicleRequest req) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_view_vehicle_log_details, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();

        ((TextView) view.findViewById(R.id.tvViewLogVehicle)).setText(String.format(Locale.US, "Passenger: %s", req.getRequesterId()));
        ((TextView) view.findViewById(R.id.tvViewLogType)).setText(String.format(Locale.US, "Travel Scope: %s", req.isOutsideMultan() ? "Outside Multan" : "Inside Multan"));
        ((TextView) view.findViewById(R.id.tvViewLogDate)).setText("Request Date: 12/10/2026");
        ((TextView) view.findViewById(R.id.tvViewLogVendor)).setText(String.format(Locale.US, "Destination: %s", req.getDestination()));
        ((TextView) view.findViewById(R.id.tvViewLogCost)).setText(String.format(Locale.US, "Status: %s", req.getStatus()));
        ((TextView) view.findViewById(R.id.tvViewLogQty)).setText(String.format(Locale.US, "Request ID: #%s", req.getRequestId()));
        ((TextView) view.findViewById(R.id.tvViewLogRemarks)).setText("Remarks: Multi-level approval pipeline in progress (TO: Approved, CTC: Approved, VC: Pending)");

        view.findViewById(R.id.btnPrintLogSlipModal).setVisibility(View.GONE);
        view.findViewById(R.id.btnCloseLogDetailsModal).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}
