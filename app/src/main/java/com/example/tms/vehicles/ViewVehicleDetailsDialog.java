package com.example.tms.vehicles;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

public final class ViewVehicleDetailsDialog {

    private ViewVehicleDetailsDialog() {
    }

    public static void show(@NonNull Context context, @NonNull VehicleDetailInfo vehicle) {
        View view = LayoutInflater.from(context).inflate(com.example.tms.R.layout.dialog_view_vehicle_details, null);

        TextView tvRegNumber = view.findViewById(com.example.tms.R.id.tvDetailRegNumber);
        TextView tvMake = view.findViewById(com.example.tms.R.id.tvDetailMake);
        TextView tvModel = view.findViewById(com.example.tms.R.id.tvDetailModel);
        TextView tvType = view.findViewById(com.example.tms.R.id.tvDetailType);
        TextView tvFuelType = view.findViewById(com.example.tms.R.id.tvDetailFuelType);
        TextView tvCapacity = view.findViewById(com.example.tms.R.id.tvDetailCapacity);
        TextView tvStatus = view.findViewById(com.example.tms.R.id.tvDetailStatus);

        ImageView ivImage = view.findViewById(com.example.tms.R.id.ivDetailVehicleImage);

        TextView tvEngineNumber = view.findViewById(com.example.tms.R.id.tvDetailEngineNumber);
        TextView tvChassisNumber = view.findViewById(com.example.tms.R.id.tvDetailChassisNumber);
        TextView tvPurchaseDate = view.findViewById(com.example.tms.R.id.tvDetailPurchaseDate);
        TextView tvOwnerName = view.findViewById(com.example.tms.R.id.tvDetailOwnerName);

        TextView tvRemarks = view.findViewById(com.example.tms.R.id.tvDetailRemarks);

        tvRegNumber.setText("Registration Number: " + vehicle.getRegistrationNumber());
        tvMake.setText("Make: " + vehicle.getMake());
        tvModel.setText("Model: " + vehicle.getModel());
        tvType.setText("Type: " + vehicle.getType());
        tvFuelType.setText("Fuel Type: " + vehicle.getFuelType());
        tvCapacity.setText("Capacity: " + vehicle.getCapacity());
        tvStatus.setText("Status: " + vehicle.getStatus());

        if (vehicle.getImageUri() != null && !vehicle.getImageUri().trim().isEmpty()) {
            try {
                ivImage.setImageURI(Uri.parse(vehicle.getImageUri()));
            } catch (Exception e) {
                ivImage.setImageResource(vehicle.getFallbackImageRes());
            }
        } else {
            ivImage.setImageResource(vehicle.getFallbackImageRes());
        }

        tvEngineNumber.setText("Engine Number: " + vehicle.getEngineNumber());
        tvChassisNumber.setText("Chassis Number: " + vehicle.getChassisNumber());
        tvPurchaseDate.setText("Purchase Date: " + vehicle.getPurchaseDate());
        tvOwnerName.setText("Owner Name: " + vehicle.getOwnerName());
        tvRemarks.setText(vehicle.getRemarksOrDash());

        new AlertDialog.Builder(context)
                .setTitle("Vehicle Details")
                .setView(view)
                .setPositiveButton("Close", null)
                .show();
    }
}
