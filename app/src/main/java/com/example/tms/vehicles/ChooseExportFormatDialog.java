package com.example.tms.vehicles;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import java.util.Collections;
import java.util.List;

public final class ChooseExportFormatDialog {

    private ChooseExportFormatDialog() {
    }

    public static void showForVehicle(@NonNull Activity activity, @NonNull VehicleDetailInfo vehicle) {
        showForVehicles(activity, Collections.singletonList(vehicle), "BZU_Vehicle_Pass_" + vehicle.getRegistrationNumber());
    }

    public static void showForVehicles(
            @NonNull Activity activity,
            @NonNull List<VehicleDetailInfo> vehicles,
            @NonNull String exportBaseName
    ) {
        View dialogView = LayoutInflater.from(activity).inflate(com.example.tms.R.layout.dialog_choose_export_format, null);

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(dialogView)
                .create();

        View cardExcel = dialogView.findViewById(com.example.tms.R.id.cardExcelFormat);
        View cardPdf = dialogView.findViewById(com.example.tms.R.id.cardPdfReport);
        Button btnCancel = dialogView.findViewById(com.example.tms.R.id.btnCancelExportFormat);

        cardExcel.setOnClickListener(v -> {
            dialog.dismiss();
            ExcelVehicleExportHelper.exportVehiclesToExcel(activity, vehicles, exportBaseName);
        });

        cardPdf.setOnClickListener(v -> {
            dialog.dismiss();
            if (!vehicles.isEmpty()) {
                VehiclePassExportManager.showExportFormatDialog(activity, vehicles.get(0));
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}
