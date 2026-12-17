package com.example.tms.routes;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.example.tms.R;

public final class DeleteRouteDialog {

    public interface OnRouteDeletedListener {
        void onRouteDeleted(@NonNull TransportRoute route);
    }

    private DeleteRouteDialog() {
    }

    public static void show(
            @NonNull Context context,
            @NonNull TransportRoute route,
            @NonNull OnRouteDeletedListener listener
    ) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_delete_route, null);
        TextView tvPrompt = view.findViewById(R.id.tvDeleteRoutePrompt);
        Button btnCancel = view.findViewById(R.id.btnCancelDeleteRoute);
        Button btnDelete = view.findViewById(R.id.btnConfirmDeleteRoute);

        tvPrompt.setText("Are you sure you want to delete this Route?\n(" + route.getRouteName() + ")");

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(view)
                .create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnDelete.setOnClickListener(v -> {
            dialog.dismiss();
            listener.onRouteDeleted(route);
        });

        dialog.show();
    }
}
