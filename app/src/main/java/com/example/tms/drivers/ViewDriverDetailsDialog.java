package com.example.tms.drivers;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.example.tms.R;

public final class ViewDriverDetailsDialog {

    private ViewDriverDetailsDialog() {
    }

    public static void show(@NonNull Context context, @NonNull DriverProfileInfo driver) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_view_driver_details, null);

        ((TextView) view.findViewById(R.id.tvViewDriverName))
                .setText("Driver Name: " + driver.getDriverName());
        ((TextView) view.findViewById(R.id.tvViewLicenseNumber))
                .setText("License Number: " + driver.getLicenseNumber());
        ((TextView) view.findViewById(R.id.tvViewDesignation))
                .setText("Designation: " + driver.getDesignationOrDash());
        ((TextView) view.findViewById(R.id.tvViewPhoneNumber))
                .setText("Phone Number: " + driver.getPhoneNumber());
        ((TextView) view.findViewById(R.id.tvViewJoiningDate))
                .setText("Joining Date: " + driver.getJoiningDate());
        ((TextView) view.findViewById(R.id.tvViewStatusBadge))
                .setText("Status: " + driver.getStatus().toUpperCase());

        new AlertDialog.Builder(context)
                .setView(view)
                .setPositiveButton("Close", null)
                .show();
    }
}
