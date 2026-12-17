package com.example.tms.vehicles;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tms.R;
import com.example.tms.model.VehicleSale;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VehicleSalesActivity extends AppCompatActivity {

    private final List<VehicleSale> salesList = new ArrayList<>();
    private VehicleSalesAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehicle_sales);

        RecyclerView rvSales = findViewById(R.id.rvVehicleSales);
        Button btnAddSale = findViewById(R.id.btnAddVehicleSale);

        seedInitialSales();

        rvSales.setLayoutManager(new LinearLayoutManager(this));
        adapter = new VehicleSalesAdapter(salesList, new VehicleSalesAdapter.OnSaleActionListener() {
            @Override
            public void onView(VehicleSale sale) {
                showViewSaleDetailsModal(sale);
            }

            @Override
            public void onEdit(VehicleSale sale, int position) {
                showAddEditVehicleSaleDialog(sale, position);
            }

            @Override
            public void onDelete(VehicleSale sale, int position) {
                showDeleteSaleModal(sale, position);
            }
        });
        rvSales.setAdapter(adapter);

        if (btnAddSale != null) {
            btnAddSale.setOnClickListener(v -> showAddEditVehicleSaleDialog(null, -1));
        }
    }

    private void seedInitialSales() {
        salesList.add(new VehicleSale("1", "BZU-101", 1250000.0, "Ali Traders", "12/10/2026", "Vehicle sold as surplus"));
        salesList.add(new VehicleSale("2", "BZU-102", 950000.0, "Multan Motors", "12/09/2026", "Auction sale completed"));
    }

    private void showViewSaleDetailsModal(VehicleSale sale) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_view_vehicle_log_details, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();

        ((TextView) view.findViewById(R.id.tvViewLogVehicle)).setText(String.format(Locale.US, "Vehicle: %s", sale.getVehicleId()));
        ((TextView) view.findViewById(R.id.tvViewLogType)).setText("Record Type: Vehicle Sale");
        ((TextView) view.findViewById(R.id.tvViewLogDate)).setText(String.format(Locale.US, "Sale Date: %s", sale.getSaleDate() != null ? sale.getSaleDate() : "12/10/2026"));
        ((TextView) view.findViewById(R.id.tvViewLogVendor)).setText(String.format(Locale.US, "Buyer Name: %s", sale.getBuyerName()));
        ((TextView) view.findViewById(R.id.tvViewLogCost)).setText(String.format(Locale.US, "Sale Price: Rs. %.2f", sale.getSalePrice()));
        ((TextView) view.findViewById(R.id.tvViewLogQty)).setText(String.format(Locale.US, "Sale ID: #%s", sale.getSaleId()));
        ((TextView) view.findViewById(R.id.tvViewLogRemarks)).setText(String.format(Locale.US, "Notes: %s", sale.getNotes() != null ? sale.getNotes() : "-"));

        view.findViewById(R.id.btnPrintLogSlipModal).setVisibility(View.GONE);
        view.findViewById(R.id.btnCloseLogDetailsModal).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void showDeleteSaleModal(VehicleSale sale, int position) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_delete_vehicle_log, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();

        TextView tvPrompt = view.findViewById(R.id.tvDeleteLogPrompt);
        tvPrompt.setText(String.format(Locale.US, "Are you sure you want to delete this vehicle sale record?\n(%s - %s)",
                sale.getVehicleId(), sale.getBuyerName()));

        view.findViewById(R.id.btnCancelDeleteLog).setOnClickListener(v -> dialog.dismiss());
        view.findViewById(R.id.btnConfirmDeleteLog).setOnClickListener(v -> {
            salesList.remove(position);
            adapter.notifyItemRemoved(position);
            adapter.notifyItemRangeChanged(position, salesList.size());
            dialog.dismiss();
            Toast.makeText(this, "Vehicle sale record deleted", Toast.LENGTH_SHORT).show();
        });

        dialog.show();
    }

    private void showAddEditVehicleSaleDialog(VehicleSale existing, int position) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_vehicle_sale, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();

        Spinner spVehicle = view.findViewById(R.id.spSaleVehicle);
        EditText etDate = view.findViewById(R.id.etSaleDate);
        EditText etPrice = view.findViewById(R.id.etSalePrice);
        EditText etBuyer = view.findViewById(R.id.etBuyerName);
        EditText etNotes = view.findViewById(R.id.etSaleNotes);
        Button btnCancel = view.findViewById(R.id.btnCancelVehicleSale);
        Button btnSave = view.findViewById(R.id.btnSaveVehicleSale);

        String[] vehicles = {"BZU-101", "BZU-102", "BZU-103", "BZU-104"};
        spVehicle.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, vehicles));

        etDate.setOnClickListener(v -> {
            java.util.Calendar cal = java.util.Calendar.getInstance();
            new android.app.DatePickerDialog(this, (dView, year, month, day) ->
                etDate.setText(String.format(Locale.US, "%02d/%02d/%04d", month + 1, day, year)),
                    cal.get(java.util.Calendar.YEAR), cal.get(java.util.Calendar.MONTH), cal.get(java.util.Calendar.DAY_OF_MONTH)).show();
        });

        if (existing != null) {
            etDate.setText(existing.getSaleDate() != null ? existing.getSaleDate() : "12/10/2026");
            etPrice.setText(String.valueOf(existing.getSalePrice()));
            if (etBuyer != null) etBuyer.setText(existing.getBuyerName());
            if (etNotes != null) etNotes.setText(existing.getNotes());
        } else {
            etDate.setText("12/10/2026");
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnSave.setOnClickListener(v -> {
            String vehicle = spVehicle.getSelectedItem() != null ? spVehicle.getSelectedItem().toString() : "BZU-101";
            String date = etDate.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();
            String buyer = etBuyer != null ? etBuyer.getText().toString().trim() : "Buyer";
            String notes = etNotes != null ? etNotes.getText().toString().trim() : "";

            if (priceStr.isEmpty()) {
                etPrice.setError("Sale price is required");
                return;
            }

            double price = Double.parseDouble(priceStr);

            if (existing != null) {
                existing.setVehicleId(vehicle);
                existing.setSalePrice(price);
                existing.setBuyerName(buyer);
                existing.setSaleDate(date);
                existing.setNotes(notes);
                salesList.set(position, existing);
                adapter.notifyItemChanged(position);
                Toast.makeText(this, "Vehicle sale updated", Toast.LENGTH_SHORT).show();
            } else {
                salesList.add(0, new VehicleSale(String.valueOf(salesList.size() + 1), vehicle, price, buyer, date, notes));
                adapter.notifyDataSetChanged();
                Toast.makeText(this, "Vehicle sale recorded successfully", Toast.LENGTH_SHORT).show();
            }
            dialog.dismiss();
        });

        dialog.show();
    }
}
