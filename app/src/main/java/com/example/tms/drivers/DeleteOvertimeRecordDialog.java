package com.example.tms.drivers;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

public final class DeleteOvertimeRecordDialog {

    public interface OnOvertimeRecordDeletedListener {
        void onOvertimeRecordDeleted(@NonNull DriverOvertimeRecord record);
    }

    private DeleteOvertimeRecordDialog() {
    }

    public static void show(
            @NonNull Context context,
            @NonNull DriverOvertimeRecord record,
            @NonNull OnOvertimeRecordDeletedListener listener
    ) {
        new AlertDialog.Builder(context)
                .setTitle("Delete Overtime Record")
                .setMessage("Are you sure you want to delete this overtime record? This action cannot be undone.\n\nDriver: "
                        + record.getDriverName() + " (" + record.getDate() + ")")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> listener.onOvertimeRecordDeleted(record))
                .show();
    }
}
