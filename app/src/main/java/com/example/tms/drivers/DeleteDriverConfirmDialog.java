package com.example.tms.drivers;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.example.tms.R;

public final class DeleteDriverConfirmDialog {

    public interface OnDriverDeletedListener {
        void onDriverDeleted(@NonNull DriverProfileInfo driver);
    }

    private DeleteDriverConfirmDialog() {
    }

    public static void show(
            @NonNull Context context,
            @NonNull DriverProfileInfo driver,
            @NonNull OnDriverDeletedListener listener
    ) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_delete_driver_confirm, null);
        TextView tvPrompt = view.findViewById(R.id.tvDeleteDriverPrompt);
        Button btnCancel = view.findViewById(R.id.btnCancelDeleteDriver);
        Button btnDelete = view.findViewById(R.id.btnConfirmDeleteDriver);

        tvPrompt.setText("Are you sure you want to delete this Driver?\n(" + driver.getDriverName() + ")");

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(view)
                .create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnDelete.setOnClickListener(v -> {
            dialog.dismiss();
            listener.onDriverDeleted(driver);
        });

        dialog.show();
    }
}
