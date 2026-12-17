package com.example.tms.vehicles;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tms.R;
import com.example.tms.db.TmsDbHelper;
import com.example.tms.util.CsvExportHelper;
import com.example.tms.util.PdfReportHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EventHireActivity extends AppCompatActivity {

    private RecyclerView rvEventHire;
    private Button btnAddEventHire, btnExportEventHire;
    private final List<EventHireItem> hireList = new ArrayList<>();
    private EventHireAdapter adapter;
    private TmsDbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_hire);

        dbHelper = new TmsDbHelper(this);

        rvEventHire = findViewById(R.id.rvEventHire);
        btnAddEventHire = findViewById(R.id.btnAddEventHire);
        btnExportEventHire = findViewById(R.id.btnExportEventHire);

        if (rvEventHire != null) {
            rvEventHire.setLayoutManager(new LinearLayoutManager(this));
        }

        seedInitialEventHires();

        adapter = new EventHireAdapter(hireList, new EventHireAdapter.OnHireActionListener() {
            @Override
            public void onView(EventHireItem item) {
                showHireDetailsDialog(item);
            }

            @Override
            public void onDelete(EventHireItem item, int position) {
                hireList.remove(position);
                adapter.notifyItemRemoved(position);
                Toast.makeText(EventHireActivity.this, "Event hire record removed", Toast.LENGTH_SHORT).show();
            }
        });

        if (rvEventHire != null) {
            rvEventHire.setAdapter(adapter);
        }

        if (btnAddEventHire != null) {
            btnAddEventHire.setOnClickListener(v -> showAddHireDialog());
        }

        if (btnExportEventHire != null) {
            btnExportEventHire.setOnClickListener(v -> {
                CsvExportHelper.generateCsvReport(this, "Event_Hire_Report", "EventName,Organizer,BusCount,Status\nAnnual Sports,Sports Dept,3 Buses,Approved\nStudy Tour,CS Dept,2 Coasters,Pending");
            });
        }
    }

    private void seedInitialEventHires() {
        hireList.clear();
        hireList.add(new EventHireItem("1", "Annual Sports Gala Trip", "Prof. Ahmed (Sports Dept)", "3 Luxury Buses", "12/20/2026", "Approved"));
        hireList.add(new EventHireItem("2", "Industrial Tour to Lahore", "Dr. Bilal (CS Dept)", "2 Coasters", "12/28/2026", "Pending"));
        hireList.add(new EventHireItem("3", "Debating Society Event", "Student Council", "1 Hiace Van", "01/05/2027", "Approved"));
    }

    private void showAddHireDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_event_hire, null);
        EditText etEvent = view.findViewById(R.id.etHireEventName);
        EditText etOrganizer = view.findViewById(R.id.etHireOrganizer);
        EditText etVehicle = view.findViewById(R.id.etHireVehicleReq);

        new AlertDialog.Builder(this)
                .setTitle("New Event Hire Request")
                .setView(view)
                .setPositiveButton("Submit", (dialog, which) -> {
                    String event = etEvent != null && etEvent.getText() != null ? etEvent.getText().toString() : "University Event";
                    String org = etOrganizer != null && etOrganizer.getText() != null ? etOrganizer.getText().toString() : "Faculty Dept";
                    String veh = etVehicle != null && etVehicle.getText() != null ? etVehicle.getText().toString() : "2 Buses";

                    hireList.add(new EventHireItem(String.valueOf(hireList.size() + 1), event, org, veh, "12/30/2026", "Pending"));
                    if (adapter != null) adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Event Hire request submitted successfully", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showHireDetailsDialog(EventHireItem item) {
        new AlertDialog.Builder(this)
                .setTitle("Event Hire Details")
                .setMessage(String.format(Locale.US, "Event: %s\nOrganizer: %s\nVehicle Requirement: %s\nDate: %s\nStatus: %s",
                        item.getEventName(), item.getOrganizer(), item.getVehicleRequirement(), item.getEventDate(), item.getStatus()))
                .setPositiveButton("OK", null)
                .setNeutralButton("Export PDF", (d, w) -> {
                    String content = String.format(Locale.US, "Event Hire Permit\nEvent: %s\nOrganizer: %s\nRequirement: %s\nStatus: %s",
                            item.getEventName(), item.getOrganizer(), item.getVehicleRequirement(), item.getStatus());
                    PdfReportHelper.generatePdfReport(this, "Event_Hire_" + item.getId(), content);
                })
                .show();
    }

    public static class EventHireItem {
        private String id;
        private String eventName;
        private String organizer;
        private String vehicleRequirement;
        private String eventDate;
        private String status;

        public EventHireItem(String id, String eventName, String organizer, String vehicleRequirement, String eventDate, String status) {
            this.id = id;
            this.eventName = eventName;
            this.organizer = organizer;
            this.vehicleRequirement = vehicleRequirement;
            this.eventDate = eventDate;
            this.status = status;
        }

        public String getId() { return id; }
        public String getEventName() { return eventName; }
        public String getOrganizer() { return organizer; }
        public String getVehicleRequirement() { return vehicleRequirement; }
        public String getEventDate() { return eventDate; }
        public String getStatus() { return status; }
    }

    public static class EventHireAdapter extends RecyclerView.Adapter<EventHireAdapter.HireViewHolder> {
        public interface OnHireActionListener {
            void onView(EventHireItem item);
            void onDelete(EventHireItem item, int position);
        }

        private final List<EventHireItem> list;
        private final OnHireActionListener listener;

        public EventHireAdapter(List<EventHireItem> list, OnHireActionListener listener) {
            this.list = list;
            this.listener = listener;
        }

        @NonNull
        @Override
        public HireViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event_hire, parent, false);
            return new HireViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull HireViewHolder holder, int position) {
            EventHireItem item = list.get(position);
            holder.tvEvent.setText(item.getEventName());
            holder.tvOrganizer.setText(item.getOrganizer());
            holder.tvReq.setText(item.getVehicleRequirement());
            holder.tvStatus.setText(item.getStatus());
            holder.btnView.setOnClickListener(v -> listener.onView(item));
            holder.btnDelete.setOnClickListener(v -> listener.onDelete(item, position));
        }

        @Override
        public int getItemCount() { return list.size(); }

        static class HireViewHolder extends RecyclerView.ViewHolder {
            TextView tvEvent, tvOrganizer, tvReq, tvStatus;
            Button btnView, btnDelete;
            HireViewHolder(@NonNull View itemView) {
                super(itemView);
                tvEvent = itemView.findViewById(R.id.tvHireEvent);
                tvOrganizer = itemView.findViewById(R.id.tvHireOrganizer);
                tvReq = itemView.findViewById(R.id.tvHireRequirement);
                tvStatus = itemView.findViewById(R.id.tvHireStatus);
                btnView = itemView.findViewById(R.id.btnViewHire);
                btnDelete = itemView.findViewById(R.id.btnDeleteHire);
            }
        }
    }
}
