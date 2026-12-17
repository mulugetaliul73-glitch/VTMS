package com.example.tms.routes;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.example.tms.R;

public final class ViewRouteDetailsDialog {

    private ViewRouteDetailsDialog() {
    }

    public static void show(@NonNull Context context, @NonNull TransportRoute route) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_view_route_details, null);

        ((TextView) view.findViewById(R.id.tvDetailRouteName))
                .setText("Route Name: " + route.getRouteName());
        ((TextView) view.findViewById(R.id.tvDetailStartLocation))
                .setText("Start Location: " + route.getStartLocation());
        ((TextView) view.findViewById(R.id.tvDetailEndLocation))
                .setText("End Location: " + route.getEndLocation());

        new AlertDialog.Builder(context)
                .setView(view)
                .setPositiveButton("Close", null)
                .show();
    }
}
