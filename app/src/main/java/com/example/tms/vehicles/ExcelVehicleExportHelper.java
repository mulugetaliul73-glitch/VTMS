package com.example.tms.vehicles;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Toast;

import androidx.annotation.NonNull;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class ExcelVehicleExportHelper {

    private ExcelVehicleExportHelper() {
    }

    public static void exportSingleVehicleToExcel(@NonNull Activity activity, @NonNull VehicleDetailInfo vehicle) {
        exportVehiclesToExcel(activity, Collections.singletonList(vehicle), "BZU_Vehicle_Pass_" + sanitize(vehicle.getRegistrationNumber()));
    }

    public static void exportVehiclesToExcel(
            @NonNull Activity activity,
            @NonNull List<VehicleDetailInfo> vehicles,
            @NonNull String baseFileName
    ) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
        StringBuilder sb = new StringBuilder();

        sb.append('\uFEFF');
        sb.append("Sr No,Registration Number,Make,Model,Vehicle Type,Fuel Type,Capacity,Status,Engine Number,Chassis Number,Purchase Date,Owner Name,Remarks,Exported At\n");

        for (int i = 0; i < vehicles.size(); i++) {
            VehicleDetailInfo v = vehicles.get(i);
            sb.append(i + 1).append(",")
                    .append(csvCell(v.getRegistrationNumber())).append(",")
                    .append(csvCell(v.getMake())).append(",")
                    .append(csvCell(v.getModel())).append(",")
                    .append(csvCell(v.getType())).append(",")
                    .append(csvCell(v.getFuelType())).append(",")
                    .append(csvCell(v.getCapacity())).append(",")
                    .append(csvCell(v.getStatus())).append(",")
                    .append(csvCell(v.getEngineNumber())).append(",")
                    .append(csvCell(v.getChassisNumber())).append(",")
                    .append(csvCell(v.getPurchaseDate())).append(",")
                    .append(csvCell(v.getOwnerName())).append(",")
                    .append(csvCell(v.getRemarksOrDash())).append(",")
                    .append(csvCell(timestamp)).append("\n");
        }

        String fileName = sanitize(baseFileName) + ".csv";
        Uri exportedUri = saveToDownloads(
                activity,
                fileName,
                "text/csv",
                sb.toString().getBytes(StandardCharsets.UTF_8)
        );

        if (exportedUri != null) {
            Toast.makeText(activity, "Exported Excel file: " + fileName, Toast.LENGTH_LONG).show();
            shareExportedFile(activity, exportedUri, "text/csv");
        } else {
            Toast.makeText(activity, "Could not export Excel file", Toast.LENGTH_SHORT).show();
        }
    }

    private static Uri saveToDownloads(
            @NonNull Context context,
            @NonNull String fileName,
            @NonNull String mimeType,
            @NonNull byte[] content
    ) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                values.put(MediaStore.Downloads.MIME_TYPE, mimeType);
                values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

                Uri uri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) return null;

                try (OutputStream os = context.getContentResolver().openOutputStream(uri)) {
                    if (os == null) return null;
                    os.write(content);
                    os.flush();
                }
                return uri;
            } else {
                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (!downloadsDir.exists() && !downloadsDir.mkdirs()) return null;

                File file = new File(downloadsDir, fileName);
                try (FileOutputStream fos = new FileOutputStream(file)) {
                    fos.write(content);
                    fos.flush();
                }
                return Uri.fromFile(file);
            }
        } catch (IOException e) {
            return null;
        }
    }

    private static void shareExportedFile(@NonNull Activity activity, @NonNull Uri uri, @NonNull String mimeType) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType(mimeType);
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            activity.startActivity(Intent.createChooser(intent, "Share or Archive Exported File"));
        } catch (Exception ignored) {
        }
    }

    private static String csvCell(String raw) {
        String safe = raw == null ? "" : raw.replace("\"", "\"\"");
        return "\"" + safe + "\"";
    }

    private static String sanitize(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "vehicle_data";
        return raw.trim().replaceAll("[^A-Za-z0-9_-]", "_");
    }
}
