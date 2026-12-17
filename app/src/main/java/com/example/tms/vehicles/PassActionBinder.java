package com.example.tms.vehicles;

import android.app.Activity;
import android.view.View;
import android.widget.Button;

import androidx.annotation.NonNull;

public final class PassActionBinder {

    private PassActionBinder() {
    }

    public static void bind(
            @NonNull Activity activity,
            @NonNull View actionsBarRoot,
            @NonNull View passCardView,
            @NonNull VehicleDetailInfo vehicle,
            @NonNull Runnable onPreviewClicked
    ) {
        Button btnCancel = actionsBarRoot.findViewById(com.example.tms.R.id.btnActionCancel);
        Button btnPreview = actionsBarRoot.findViewById(com.example.tms.R.id.btnActionPreview);
        Button btnExport = actionsBarRoot.findViewById(com.example.tms.R.id.btnActionExport);
        Button btnPrint = actionsBarRoot.findViewById(com.example.tms.R.id.btnActionPrintPass);

        btnCancel.setOnClickListener(v -> activity.finish());
        btnPreview.setOnClickListener(v -> onPreviewClicked.run());
        btnExport.setOnClickListener(v -> VehiclePassExportManager.showExportFormatDialog(activity, vehicle));
        btnPrint.setOnClickListener(v -> {
            passCardView.setVisibility(View.VISIBLE);
            passCardView.post(() -> VehiclePassExportManager.printPassView(activity, passCardView, vehicle));
        });
    }
}
