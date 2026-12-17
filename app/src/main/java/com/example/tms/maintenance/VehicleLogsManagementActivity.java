package com.example.tms.maintenance;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tms.R;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VehicleLogsManagementActivity extends AppCompatActivity {

    private VehicleLogAdapter adapter;
    private final List<VehicleLogEntry> masterLogs = new ArrayList<>();
    private int nextId = 5;

    private EditText etSearch;
    private Spinner spFilterVehicle;
    private SwitchCompat switchGroupByVehicle;
    private String currentCategoryFilter = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehicle_logs_management);

        RecyclerView rvLogs = findViewById(R.id.rvVehicleLogs);
        etSearch = findViewById(R.id.etSearchVehicleLogs);
        spFilterVehicle = findViewById(R.id.spFilterVehicle);
        switchGroupByVehicle = findViewById(R.id.switchGroupByVehicle);
        Button btnAddLog = findViewById(R.id.btnAddVehicleLog);
        Button btnExport = findViewById(R.id.btnExportLogs);

        Button btnNavFuel = findViewById(R.id.btnNavFuel);
        Button btnNavRepair = findViewById(R.id.btnNavRepair);
        Button btnNavOil = findViewById(R.id.btnNavOil);
        Button btnNavTyres = findViewById(R.id.btnNavTyres);
        Button btnNavBattery = findViewById(R.id.btnNavBattery);

        if (btnNavFuel != null) btnNavFuel.setOnClickListener(v -> { currentCategoryFilter = "Fuel"; applyCurrentFilters(); });
        if (btnNavRepair != null) btnNavRepair.setOnClickListener(v -> { currentCategoryFilter = "Repair"; applyCurrentFilters(); });
        if (btnNavOil != null) btnNavOil.setOnClickListener(v -> { currentCategoryFilter = "Engine Oil"; applyCurrentFilters(); });
        if (btnNavTyres != null) btnNavTyres.setOnClickListener(v -> { currentCategoryFilter = "Tyres"; applyCurrentFilters(); });
        if (btnNavBattery != null) btnNavBattery.setOnClickListener(v -> { currentCategoryFilter = "Battery"; applyCurrentFilters(); });

        seedInitialLogs();

        if (spFilterVehicle != null) {
            String[] vehicleOptions = {"All Vehicles", "BZU-101", "BZU-102", "BZU-103", "BZU-104"};
            ArrayAdapter<String> vehicleAdapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_dropdown_item, vehicleOptions);
            spFilterVehicle.setAdapter(vehicleAdapter);
        }

        adapter = new VehicleLogAdapter(masterLogs, new VehicleLogAdapter.OnLogActionListener() {
            @Override
            public void onView(VehicleLogEntry log) {
                showLogDetailsModal(log);
            }

            @Override
            public void onEdit(VehicleLogEntry log, int position) {
                showAddEditLogModal(log, position, log.getLogType());
            }

            @Override
            public void onDelete(VehicleLogEntry log, int position) {
                showDeleteLogModal(log, position);
            }

            @Override
            public void onPrint(VehicleLogEntry log) {
                VehicleLogPrintManager.printLogReceipt(VehicleLogsManagementActivity.this, log);
            }
        });

        if (rvLogs != null) {
            rvLogs.setLayoutManager(new LinearLayoutManager(this));
            rvLogs.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
            rvLogs.setAdapter(adapter);
        }

        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    applyCurrentFilters();
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        if (spFilterVehicle != null) {
            spFilterVehicle.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                    applyCurrentFilters();
                }

                @Override
                public void onNothingSelected(android.widget.AdapterView<?> parent) {}
            });
        }

        if (switchGroupByVehicle != null) {
            switchGroupByVehicle.setOnCheckedChangeListener((buttonView, isChecked) -> applyCurrentFilters());
        }

        if (btnAddLog != null) {
            btnAddLog.setOnClickListener(v -> showSelectLogTypeDialog());
        }

        if (btnExport != null) {
            btnExport.setOnClickListener(v ->
                    VehicleLogsExportHelper.showChooseExportFormatDialog(this, masterLogs)
            );
        }
    }

    private void seedInitialLogs() {
        masterLogs.add(new VehicleLogEntry(1, "BZU-101", "12/10/2026", "PSO Station", "Fuel", "50 Ltrs Diesel", 14000, "Refueled for Route A"));
        masterLogs.add(new VehicleLogEntry(2, "BZU-102", "12/09/2026", "Multan Auto Workshop", "Repair", "Brake Pad Replacement", 8500, "Replaced front brake pads"));
        masterLogs.add(new VehicleLogEntry(3, "BZU-101", "12/08/2026", "Shell Lubricants", "Engine Oil", "4 Ltrs Shell Rimula", 6200, "Routine engine oil change"));
        masterLogs.add(new VehicleLogEntry(4, "BZU-103", "12/05/2026", "General Tyre Dealer", "Tyres", "2 Front Tyres", 48000, "New tyres installed"));
    }

    private void applyCurrentFilters() {
        String query = etSearch != null && etSearch.getText() != null ? etSearch.getText().toString() : "";
        String selectedVehicle = spFilterVehicle != null && spFilterVehicle.getSelectedItem() != null ? spFilterVehicle.getSelectedItem().toString() : "All Vehicles";
        boolean groupBy = switchGroupByVehicle != null && switchGroupByVehicle.isChecked();
        adapter.applyFilters(query, selectedVehicle, currentCategoryFilter, groupBy);
    }

    private void showSelectLogTypeDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_select_log_type, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();

        View cardFuel = view.findViewById(R.id.cardLogTypeFuel);
        View cardRepair = view.findViewById(R.id.cardLogTypeRepair);
        View cardOil = view.findViewById(R.id.cardLogTypeOil);
        View cardTyres = view.findViewById(R.id.cardLogTypeTyres);
        View cardBattery = view.findViewById(R.id.cardLogTypeBattery);

        if (cardFuel != null) {
            cardFuel.setOnClickListener(v -> {
                dialog.dismiss();
                showAddEditLogModal(null, -1, "Fuel");
            });
        }

        if (cardRepair != null) {
            cardRepair.setOnClickListener(v -> {
                dialog.dismiss();
                showAddEditLogModal(null, -1, "Repair");
            });
        }

        if (cardOil != null) {
            cardOil.setOnClickListener(v -> {
                dialog.dismiss();
                showAddEditLogModal(null, -1, "Engine Oil");
            });
        }

        if (cardTyres != null) {
            cardTyres.setOnClickListener(v -> {
                dialog.dismiss();
                showAddEditLogModal(null, -1, "Tyres");
            });
        }

        if (cardBattery != null) {
            cardBattery.setOnClickListener(v -> {
                dialog.dismiss();
                showAddEditLogModal(null, -1, "Battery");
            });
        }

        view.findViewById(R.id.btnCancelTypeSelect).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void showLogDetailsModal(VehicleLogEntry log) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_view_vehicle_log_details, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();

        ((TextView) view.findViewById(R.id.tvViewLogVehicle)).setText("Vehicle: " + log.getVehicleReg());
        ((TextView) view.findViewById(R.id.tvViewLogType)).setText("Log Category: " + log.getLogType());
        ((TextView) view.findViewById(R.id.tvViewLogDate)).setText("Date: " + log.getLogDate());
        ((TextView) view.findViewById(R.id.tvViewLogVendor)).setText("Vendor Name: " + log.getVendorName());
        ((TextView) view.findViewById(R.id.tvViewLogCost)).setText(String.format(Locale.US, "Total Cost: Rs. %.2f", log.getTotalCost()));
        ((TextView) view.findViewById(R.id.tvViewLogQty)).setText("Qty / Reading: " + log.getQuantityOrOdometer());
        ((TextView) view.findViewById(R.id.tvViewLogRemarks)).setText("Details: " + log.getDetails());

        view.findViewById(R.id.btnPrintLogSlipModal).setOnClickListener(v -> {
            dialog.dismiss();
            VehicleLogPrintManager.printLogReceipt(this, log);
        });

        view.findViewById(R.id.btnCloseLogDetailsModal).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void showDeleteLogModal(VehicleLogEntry log, int position) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_delete_vehicle_log, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();

        TextView tvPrompt = view.findViewById(R.id.tvDeleteLogPrompt);
        tvPrompt.setText("Are you sure you want to delete this vehicle log entry?\n("
                + log.getVehicleReg() + " - " + log.getLogType() + ")");

        view.findViewById(R.id.btnCancelDeleteLog).setOnClickListener(v -> dialog.dismiss());
        view.findViewById(R.id.btnConfirmDeleteLog).setOnClickListener(v -> {
            adapter.removeLog(position);
            dialog.dismiss();
            Toast.makeText(this, "Log entry deleted", Toast.LENGTH_SHORT).show();
        });

        dialog.show();
    }

    private void showAddEditLogModal(VehicleLogEntry existing, int position, String category) {
        int layoutId = R.layout.dialog_add_vehicle_log;

        if ("Fuel".equalsIgnoreCase(category)) {
            layoutId = R.layout.dialog_add_fuel_log;
        } else if ("Repair".equalsIgnoreCase(category)) {
            layoutId = R.layout.dialog_add_repair_log;
        } else if ("Engine Oil".equalsIgnoreCase(category)) {
            layoutId = R.layout.dialog_add_oil_log;
        } else if ("Tyres".equalsIgnoreCase(category)) {
            layoutId = R.layout.dialog_add_tyres_log;
        } else if ("Battery".equalsIgnoreCase(category)) {
            layoutId = R.layout.dialog_add_battery_log;
        }

        View view = LayoutInflater.from(this).inflate(layoutId, null);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(view).create();

        String[] vehicles = {"BZU-101", "BZU-102", "BZU-103", "BZU-104"};
        ArrayAdapter<String> vAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, vehicles);

        if ("Fuel".equalsIgnoreCase(category)) {
            setupFuelLogForm(view, dialog, existing, position, vAdapter);
        } else if ("Repair".equalsIgnoreCase(category)) {
            setupRepairLogForm(view, dialog, existing, position, vAdapter);
        } else if ("Battery".equalsIgnoreCase(category)) {
            setupBatteryLogForm(view, dialog, existing, position, vAdapter);
        } else {
            setupGeneralLogForm(view, dialog, existing, position, category, vAdapter);
        }

        dialog.show();
    }

    private void setupFuelLogForm(View view, AlertDialog dialog, VehicleLogEntry existing, int position, ArrayAdapter<String> vAdapter) {
        Spinner spVehicle = view.findViewById(R.id.spFuelVehicle);
        Spinner spType = view.findViewById(R.id.spFuelType);
        EditText etDate = view.findViewById(R.id.etFuelDate);
        EditText etQty = view.findViewById(R.id.etFuelQuantityLtrs);
        EditText etOdo = view.findViewById(R.id.etFuelOdometer);
        EditText etVendor = view.findViewById(R.id.etFuelVendorName);
        EditText etDesc = view.findViewById(R.id.etFuelDescription);
        EditText etRemarks = view.findViewById(R.id.etFuelRemarks);
        Button btnCancel = view.findViewById(R.id.btnCancelFuelLog);
        Button btnSave = view.findViewById(R.id.btnSaveFuelLog);

        String[] fuelTypes = {"Diesel", "Petrol", "CNG"};
        spType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, fuelTypes));
        spVehicle.setAdapter(vAdapter);

        etDate.setOnClickListener(v -> showDatePicker(etDate));

        if (existing != null) {
            etDate.setText(existing.getLogDate());
            etVendor.setText(existing.getVendorName());
            if (etDesc != null) etDesc.setText(existing.getDetails());
            etQty.setText(existing.getQuantityOrOdometer());
            etRemarks.setText(existing.getDetails());
        } else {
            etDate.setText("12/10/2026");
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnSave.setOnClickListener(v -> {
            String vehicle = spVehicle.getSelectedItem().toString();
            String date = etDate.getText().toString().trim();
            String vendor = etVendor.getText().toString().trim();
            String qty = etQty.getText().toString().trim();
            String desc = etDesc != null ? etDesc.getText().toString().trim() : "";
            String remarks = etRemarks.getText().toString().trim();

            if (date.isEmpty()) {
                etDate.setError("Date is required");
                return;
            }

            String combinedDetails = desc.isEmpty() ? remarks : (remarks.isEmpty() ? desc : desc + " - " + remarks);

            if (existing != null) {
                existing.setVehicleReg(vehicle);
                existing.setLogType("Fuel");
                existing.setLogDate(date);
                existing.setVendorName(vendor);
                existing.setQuantityOrOdometer(qty.contains("Ltrs") ? qty : qty + " Ltrs");
                existing.setDetails(combinedDetails);
                adapter.updateLog(position, existing);
                Toast.makeText(this, "Fuel log updated", Toast.LENGTH_SHORT).show();
            } else {
                masterLogs.add(0, new VehicleLogEntry(
                        nextId++, vehicle, date, vendor, "Fuel", qty + " Ltrs Diesel", 12000, combinedDetails
                ));
                Toast.makeText(this, "Fuel log added", Toast.LENGTH_SHORT).show();
            }
            applyCurrentFilters();
            dialog.dismiss();
        });
    }

    /**
     * Sets up the Battery Log form modal (9.1.5 Add Battery Log) for recording battery purchases,
     * installations, warranty details, and health maintenance for a specific vehicle.
     *
     * @param view     The inflated dialog view for battery log (`dialog_add_battery_log.xml`)
     * @param dialog   The active AlertDialog instance
     * @param existing Existing log entry if editing, or null if adding a new log
     * @param position Position of the item in the adapter if editing
     * @param vAdapter ArrayAdapter containing vehicle registration options
     */
    private void setupBatteryLogForm(View view, AlertDialog dialog, VehicleLogEntry existing, int position, ArrayAdapter<String> vAdapter) {
        Spinner spVehicle = view.findViewById(R.id.spBatteryVehicle);
        EditText etVendor = view.findViewById(R.id.etBatteryVendorName);
        EditText etDesc = view.findViewById(R.id.etBatteryDescription);
        EditText etBrand = view.findViewById(R.id.etBatteryBrand);
        EditText etModel = view.findViewById(R.id.etBatteryModel);
        Spinner spBatteryType = view.findViewById(R.id.spBatteryType);
        Spinner spBatteryStatus = view.findViewById(R.id.spBatteryStatus);
        EditText etPurchaseDate = view.findViewById(R.id.etBatteryPurchaseDate);
        EditText etInstallDate = view.findViewById(R.id.etBatteryInstallationDate);
        EditText etExpiryDate = view.findViewById(R.id.etBatteryExpiryDate);
        EditText etCost = view.findViewById(R.id.etBatteryTotalCost);
        Button btnCancel = view.findViewById(R.id.btnCancelBatteryLog);
        Button btnSave = view.findViewById(R.id.btnSaveBatteryLog);

        if (spVehicle != null) spVehicle.setAdapter(vAdapter);

        String[] batteryTypes = {"Lead-Acid", "Maintenance-Free", "Dry Cell"};
        String[] batteryStatuses = {"Installed", "In Storage", "Expired"};

        if (spBatteryType != null) {
            spBatteryType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, batteryTypes));
        }
        if (spBatteryStatus != null) {
            spBatteryStatus.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, batteryStatuses));
        }

        if (etPurchaseDate != null) etPurchaseDate.setOnClickListener(v -> showDatePicker(etPurchaseDate));
        if (etInstallDate != null) etInstallDate.setOnClickListener(v -> showDatePicker(etInstallDate));
        if (etExpiryDate != null) etExpiryDate.setOnClickListener(v -> showDatePicker(etExpiryDate));

        if (existing != null) {
            if (etPurchaseDate != null) etPurchaseDate.setText(existing.getLogDate());
            if (etInstallDate != null) etInstallDate.setText(existing.getLogDate());
            if (etVendor != null) etVendor.setText(existing.getVendorName());
            if (etCost != null) etCost.setText(String.valueOf(existing.getTotalCost()));
            if (etBrand != null) etBrand.setText(existing.getQuantityOrOdometer());
            if (etDesc != null) etDesc.setText(existing.getDetails());
        } else {
            if (etPurchaseDate != null) etPurchaseDate.setText("12/10/2026");
            if (etInstallDate != null) etInstallDate.setText("12/10/2026");
            if (etExpiryDate != null) etExpiryDate.setText("12/10/2027");
        }

        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> dialog.dismiss());
        }

        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                String vehicle = spVehicle != null && spVehicle.getSelectedItem() != null ? spVehicle.getSelectedItem().toString() : "BZU-101";
                String installDate = etInstallDate != null ? etInstallDate.getText().toString().trim() : "12/10/2026";
                String brand = etBrand != null ? etBrand.getText().toString().trim() : "Exide";
                String model = etModel != null ? etModel.getText().toString().trim() : "XCD-75";
                String vendor = etVendor != null ? etVendor.getText().toString().trim() : "Battery Dealer";
                String desc = etDesc != null ? etDesc.getText().toString().trim() : "";
                String costStr = etCost != null ? etCost.getText().toString().trim() : "0";
                String batteryType = spBatteryType != null && spBatteryType.getSelectedItem() != null ? spBatteryType.getSelectedItem().toString() : "Maintenance-Free";
                String status = spBatteryStatus != null && spBatteryStatus.getSelectedItem() != null ? spBatteryStatus.getSelectedItem().toString() : "Installed";

                if (installDate.isEmpty()) {
                    etInstallDate.setError("Installation date is required");
                    return;
                }

                double cost = costStr.isEmpty() ? 0.0 : Double.parseDouble(costStr);
                String brandModel = brand + " " + model + " (" + batteryType + ")";
                String combinedDetails = desc.isEmpty() ? ("Status: " + status) : (desc + " | Status: " + status);

                if (existing != null) {
                    existing.setVehicleReg(vehicle);
                    existing.setLogType("Battery");
                    existing.setLogDate(installDate);
                    existing.setVendorName(vendor);
                    existing.setQuantityOrOdometer(brandModel);
                    existing.setTotalCost(cost);
                    existing.setDetails(combinedDetails);
                    adapter.updateLog(position, existing);
                    Toast.makeText(this, "Battery log updated", Toast.LENGTH_SHORT).show();
                } else {
                    masterLogs.add(0, new VehicleLogEntry(
                            nextId++, vehicle, installDate, vendor, "Battery", brandModel, cost, combinedDetails
                    ));
                    Toast.makeText(this, "Battery log added", Toast.LENGTH_SHORT).show();
                }
                applyCurrentFilters();
                dialog.dismiss();
            });
        }
    }

    private void setupRepairLogForm(View view, AlertDialog dialog, VehicleLogEntry existing, int position, ArrayAdapter<String> vAdapter) {
        Spinner spVehicle = view.findViewById(R.id.spRepairVehicle);
        EditText etDate = view.findViewById(R.id.etRepairDate);
        EditText etReturnDate = view.findViewById(R.id.etRepairReturnDate);
        Spinner spRepairType = view.findViewById(R.id.spRepairType);
        Spinner spRepairStatus = view.findViewById(R.id.spRepairStatus);
        EditText etWorkshop = view.findViewById(R.id.etRepairWorkshopVendor);
        EditText etCost = view.findViewById(R.id.etRepairCost);
        EditText etDesc = view.findViewById(R.id.etRepairDescription);
        EditText etSpareParts = view.findViewById(R.id.etRepairSpareParts);
        Button btnAddPart = view.findViewById(R.id.btnAddRepairPart);
        android.widget.LinearLayout containerParts = view.findViewById(R.id.containerReplacedParts);
        android.widget.LinearLayout layoutEmptyParts = view.findViewById(R.id.layoutEmptyParts);
        Button btnCancel = view.findViewById(R.id.btnCancelRepairLog);
        Button btnSave = view.findViewById(R.id.btnSaveRepairLog);

        spVehicle.setAdapter(vAdapter);

        String[] repairTypes = {"Routine Maintenance", "Major Repair", "Minor Repair", "Emergency Repair"};
        String[] statuses = {"Completed", "Pending", "In Progress"};
        if (spRepairType != null) {
            spRepairType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, repairTypes));
        }
        if (spRepairStatus != null) {
            spRepairStatus.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statuses));
        }

        etDate.setOnClickListener(v -> showDatePicker(etDate));
        if (etReturnDate != null) {
            etReturnDate.setOnClickListener(v -> showDatePicker(etReturnDate));
        }

        final int[] partCount = {0};
        if (btnAddPart != null && containerParts != null && layoutEmptyParts != null) {
            btnAddPart.setOnClickListener(v -> {
                partCount[0]++;
                layoutEmptyParts.setVisibility(View.GONE);

                android.widget.LinearLayout partRow = new android.widget.LinearLayout(this);
                partRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                partRow.setPadding(0, 8, 0, 8);

                EditText etPartName = new EditText(this);
                etPartName.setHint("Part #" + partCount[0] + " Name");
                etPartName.setLayoutParams(new android.widget.LinearLayout.LayoutParams(0, android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, 2));

                EditText etPartQty = new EditText(this);
                etPartQty.setHint("Qty");
                etPartQty.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
                etPartQty.setLayoutParams(new android.widget.LinearLayout.LayoutParams(0, android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, 1));

                partRow.addView(etPartName);
                partRow.addView(etPartQty);
                containerParts.addView(partRow);
            });
        }

        if (existing != null) {
            etDate.setText(existing.getLogDate());
            if (etWorkshop != null) etWorkshop.setText(existing.getVendorName());
            if (etCost != null) etCost.setText(String.valueOf(existing.getTotalCost()));
            if (etDesc != null) etDesc.setText(existing.getDetails());
        } else {
            etDate.setText("12/10/2026");
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnSave.setOnClickListener(v -> {
            String vehicle = spVehicle.getSelectedItem().toString();
            String date = etDate.getText().toString().trim();
            String vendor = etWorkshop != null ? etWorkshop.getText().toString().trim() : "Workshop";
            String costStr = etCost != null ? etCost.getText().toString().trim() : "0";
            String spareParts = etSpareParts != null ? etSpareParts.getText().toString().trim() : "";
            String desc = etDesc != null ? etDesc.getText().toString().trim() : "";

            if (date.isEmpty()) {
                etDate.setError("Date is required");
                return;
            }
            double cost = costStr.isEmpty() ? 0.0 : Double.parseDouble(costStr);
            String combinedDetails = spareParts.isEmpty() ? desc : (desc.isEmpty() ? spareParts : desc + " - Parts: " + spareParts);

            if (existing != null) {
                existing.setVehicleReg(vehicle);
                existing.setLogType("Repair");
                existing.setLogDate(date);
                existing.setVendorName(vendor);
                existing.setTotalCost(cost);
                existing.setDetails(combinedDetails);
                adapter.updateLog(position, existing);
                Toast.makeText(this, "Repair log updated", Toast.LENGTH_SHORT).show();
            } else {
                masterLogs.add(0, new VehicleLogEntry(
                        nextId++, vehicle, date, vendor, "Repair", partCount[0] > 0 ? partCount[0] + " Parts" : "General Repair", cost, combinedDetails
                ));
                Toast.makeText(this, "Repair log added", Toast.LENGTH_SHORT).show();
            }
            applyCurrentFilters();
            dialog.dismiss();
        });
    }

    private void setupGeneralLogForm(View view, AlertDialog dialog, VehicleLogEntry existing, int position, String category, ArrayAdapter<String> vAdapter) {
        Spinner spVehicle = view.findViewById(R.id.spLogVehicle);
        if (spVehicle == null) spVehicle = view.findViewById(R.id.spOilVehicle);
        if (spVehicle == null) spVehicle = view.findViewById(R.id.spTyresVehicle);
        if (spVehicle == null) spVehicle = view.findViewById(R.id.spBatteryVehicle);

        Spinner spCategory = view.findViewById(R.id.spLogCategory);
        if (spCategory == null) spCategory = view.findViewById(R.id.spOilTypeCategory);

        EditText etDate = view.findViewById(R.id.etLogDate);
        if (etDate == null) etDate = view.findViewById(R.id.etOilDate);

        EditText etVendor = view.findViewById(R.id.etVendorName);
        if (etVendor == null) etVendor = view.findViewById(R.id.etOilVendorName);
        if (etVendor == null) etVendor = view.findViewById(R.id.etTyresVendorName);

        EditText etQty = view.findViewById(R.id.etQuantityOrOdometer);
        if (etQty == null) etQty = view.findViewById(R.id.etOilQuantity);

        EditText etCost = view.findViewById(R.id.etTotalCost);

        EditText etRemarks = view.findViewById(R.id.etLogRemarks);
        if (etRemarks == null) etRemarks = view.findViewById(R.id.etOilNotes);
        if (etRemarks == null) etRemarks = view.findViewById(R.id.etOilDescription);
        if (etRemarks == null) etRemarks = view.findViewById(R.id.etTyresDescription);

        Button btnCancel = view.findViewById(R.id.btnCancelLog);
        if (btnCancel == null) btnCancel = view.findViewById(R.id.btnCancelOilLog);
        if (btnCancel == null) btnCancel = view.findViewById(R.id.btnCancelTyresLog);

        Button btnSave = view.findViewById(R.id.btnSaveLog);
        if (btnSave == null) btnSave = view.findViewById(R.id.btnSaveOilLog);
        if (btnSave == null) btnSave = view.findViewById(R.id.btnSaveTyresLog);

        if (spVehicle != null) spVehicle.setAdapter(vAdapter);
        if (spCategory != null) {
            String[] categories = {"Synthetic", "Semi-Synthetic", "Mineral"};
            spCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories));
        }

        final EditText finalEtDate = etDate;
        if (finalEtDate != null) finalEtDate.setOnClickListener(v -> showDatePicker(finalEtDate));

        EditText etNextDueDate = view.findViewById(R.id.etOilNextDueDate);
        if (etNextDueDate != null) etNextDueDate.setOnClickListener(v -> showDatePicker(etNextDueDate));

        // Dynamic Tyre Adding in Tyre Form
        Button btnAddTyrePrimary = view.findViewById(R.id.btnAddTyreItem);
        Button btnAddTyreSecondary = view.findViewById(R.id.btnAddTyreItemSecondary);
        android.widget.LinearLayout containerTyres = view.findViewById(R.id.containerTyreItems);
        android.widget.LinearLayout layoutEmptyTyres = view.findViewById(R.id.layoutEmptyTyres);
        android.widget.LinearLayout summaryBanner = view.findViewById(R.id.layoutTyresSummaryBanner);
        TextView tvSummaryText = view.findViewById(R.id.tvTyresSummaryCount);

        final int[] tyreCount = {0};

        View.OnClickListener onAddTyreClick = v -> {
            tyreCount[0]++;
            if (layoutEmptyTyres != null) layoutEmptyTyres.setVisibility(View.GONE);
            if (btnAddTyreSecondary != null) btnAddTyreSecondary.setVisibility(View.VISIBLE);
            if (summaryBanner != null) summaryBanner.setVisibility(View.VISIBLE);

            if (tvSummaryText != null) {
                tvSummaryText.setText("Total Tyres: " + tyreCount[0] + "  |  Positions Used: " + tyreCount[0]);
            }

            if (containerTyres != null) {
                View tyreRowView = LayoutInflater.from(this).inflate(R.layout.item_add_tyre_row, containerTyres, false);
                TextView tvNum = tyreRowView.findViewById(R.id.tvTyreRowNumber);
                if (tvNum != null) tvNum.setText("✔ Tyre #" + tyreCount[0]);

                Spinner spCondition = tyreRowView.findViewById(R.id.spTyreRowCondition);
                if (spCondition != null) {
                    spCondition.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"New", "Used", "Good"}));
                }

                View btnDel = tyreRowView.findViewById(R.id.btnDeleteTyreRow);
                if (btnDel != null) {
                    btnDel.setOnClickListener(delV -> {
                        containerTyres.removeView(tyreRowView);
                        tyreCount[0] = Math.max(0, tyreCount[0] - 1);
                        if (tyreCount[0] == 0) {
                            if (layoutEmptyTyres != null) layoutEmptyTyres.setVisibility(View.VISIBLE);
                            if (btnAddTyreSecondary != null) btnAddTyreSecondary.setVisibility(View.GONE);
                            if (summaryBanner != null) summaryBanner.setVisibility(View.GONE);
                        } else if (tvSummaryText != null) {
                            tvSummaryText.setText("Total Tyres: " + tyreCount[0] + "  |  Positions Used: " + tyreCount[0]);
                        }
                    });
                }

                containerTyres.addView(tyreRowView);
            }
        };

        if (btnAddTyrePrimary != null) btnAddTyrePrimary.setOnClickListener(onAddTyreClick);
        if (btnAddTyreSecondary != null) btnAddTyreSecondary.setOnClickListener(onAddTyreClick);

        if (existing != null) {
            if (finalEtDate != null) finalEtDate.setText(existing.getLogDate());
            if (etVendor != null) etVendor.setText(existing.getVendorName());
            if (etQty != null) etQty.setText(existing.getQuantityOrOdometer());
            if (etCost != null) etCost.setText(String.valueOf(existing.getTotalCost()));
            if (etRemarks != null) etRemarks.setText(existing.getDetails());
        } else {
            if (finalEtDate != null) finalEtDate.setText("12/10/2026");
        }

        if (btnCancel != null) btnCancel.setOnClickListener(v -> dialog.dismiss());
        if (btnSave != null) {
            Spinner finalSpVehicle = spVehicle;
            EditText finalEtVendor = etVendor;
            EditText finalEtQty = etQty;
            EditText finalEtCost = etCost;
            EditText finalEtRemarks = etRemarks;

            btnSave.setOnClickListener(v -> {
                String vehicle = finalSpVehicle != null && finalSpVehicle.getSelectedItem() != null ? finalSpVehicle.getSelectedItem().toString() : "BZU-101";
                String date = finalEtDate != null ? finalEtDate.getText().toString().trim() : "12/10/2026";
                String vendor = finalEtVendor != null ? finalEtVendor.getText().toString().trim() : "Vendor";
                String qty = finalEtQty != null ? finalEtQty.getText().toString().trim() : (tyreCount[0] > 0 ? tyreCount[0] + " Tyres" : "-");
                String costStr = finalEtCost != null ? finalEtCost.getText().toString().trim() : "0";
                String remarks = finalEtRemarks != null ? finalEtRemarks.getText().toString().trim() : "";

                double cost = costStr.isEmpty() ? 0.0 : Double.parseDouble(costStr);

                if (existing != null) {
                    existing.setVehicleReg(vehicle);
                    existing.setLogType(category);
                    existing.setLogDate(date);
                    existing.setVendorName(vendor);
                    existing.setQuantityOrOdometer(qty);
                    existing.setTotalCost(cost);
                    existing.setDetails(remarks);
                    adapter.updateLog(position, existing);
                    Toast.makeText(this, category + " log updated", Toast.LENGTH_SHORT).show();
                } else {
                    masterLogs.add(0, new VehicleLogEntry(
                            nextId++, vehicle, date, vendor, category, qty, cost, remarks
                    ));
                    Toast.makeText(this, category + " log added", Toast.LENGTH_SHORT).show();
                }
                applyCurrentFilters();
                dialog.dismiss();
            });
        }
    }

    private void showDatePicker(EditText targetEditText) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        new android.app.DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String formatted = String.format(java.util.Locale.US, "%02d/%02d/%04d",
                            month + 1, dayOfMonth, year);
                    targetEditText.setText(formatted);
                },
                cal.get(java.util.Calendar.YEAR),
                cal.get(java.util.Calendar.MONTH),
                cal.get(java.util.Calendar.DAY_OF_MONTH)
        ).show();
    }
}
