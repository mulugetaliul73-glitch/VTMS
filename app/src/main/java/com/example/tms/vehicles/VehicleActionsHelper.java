package com.example.tms.vehicles;

import android.content.Context;
import android.view.View;
import android.widget.ImageButton;

import androidx.annotation.NonNull;

public final class VehicleActionsHelper {

    private VehicleActionsHelper() {
    }

    public static void bindEyeIcon(
            @NonNull Context context,
            @NonNull ImageButton btnEyeIcon,
            @NonNull VehicleDetailInfo vehicle
    ) {
        btnEyeIcon.setOnClickListener((View v) -> ViewVehicleDetailsDialog.show(context, vehicle));
    }
}
