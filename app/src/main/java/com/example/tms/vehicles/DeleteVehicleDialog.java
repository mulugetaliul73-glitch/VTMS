package com.example.tms.vehicles;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

public final class DeleteVehicleDialog {

    public interface OnConfirmDeleteListener {
        void onDeleteConfirmed(@NonNull VehicleDetailInfo vehicle);
    }

    private DeleteVehicleDialog() {
    }

    public static void show(
            @NonNull Context context,
            @NonNull VehicleDetailInfo vehicle,
            @NonNull OnConfirmDeleteListener listener
    ) {
        new AlertDialog.Builder(context)
                .setTitle("Delete Vehicle")
                .setMessage("Are you sure you want to delete this Vehicle?\n(" + vehicle.getRegistrationNumber() + ")")
                .setPositiveButton("Delete", (dialog, which) -> listener.onDeleteConfirmed(vehicle))
                .setNegativeButton("Cancel", null)
                .show();
    }
}
