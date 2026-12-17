package com.example.tms.maintenance;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.example.tms.R;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class VehicleLogsExportHelper {

    private VehicleLogsExportHelper() {
    }

    public static void showChooseExportFormatDialog(@NonNull Activity activity, @NonNull List<VehicleLogEntry> logs) {
        View view = LayoutInflater.from(activity).inflate(R.layout.dialog_export_format, null);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(view)
                .create();

        View cardExcel = view.findViewById(R.id.cardExportExcel);
        View cardPdf = view.findViewById(R.id.cardExportPdf);
        Button btnCancel = view.findViewById(R.id.btnCancelExport);

        cardExcel.setOnClickListener(v -> {
            dialog.dismiss();
            exportLogsToExcel(activity, logs);
        });

        cardPdf.setOnClickListener(v -> {
            dialog.dismiss();
            exportLogsToPdf(activity, logs);
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    public static void exportLogsToExcel(@NonNull Activity activity, @NonNull List<VehicleLogEntry> logs) {
        String exportedAt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF');
        sb.append("Sr No,Vehicle,Date,Vendor Name,Log Type,Quantity/Odometer,Total Cost (Rs),Details,Exported At\n");

        for (int i = 0; i < logs.size(); i++) {
            VehicleLogEntry l = logs.get(i);
            sb.append(i + 1).append(",")
                    .append(csv(l.getVehicleReg())).append(",")
                    .append(csv(l.getLogDate())).append(",")
                    .append(csv(l.getVendorName())).append(",")
                    .append(csv(l.getLogType())).append(",")
                    .append(csv(l.getQuantityOrOdometer())).append(",")
                    .append(l.getTotalCost()).append(",")
                    .append(csv(l.getDetails())).append(",")
                    .append(csv(exportedAt)).append("\n");
        }

        String fileName = "BZU_Vehicle_Logs_Export.csv";
        Uri uri = saveToDownloads(activity, fileName, "text/csv", sb.toString().getBytes(StandardCharsets.UTF_8));
        if (uri != null) {
            Toast.makeText(activity, "Vehicle logs Excel exported: " + fileName, Toast.LENGTH_LONG).show();
            shareUri(activity, uri, "text/csv");
        } else {
            Toast.makeText(activity, "Failed to export vehicle logs Excel file", Toast.LENGTH_SHORT).show();
        }
    }

    public static void exportLogsToPdf(@NonNull Activity activity, @NonNull List<VehicleLogEntry> logs) {
        PdfDocument doc = new PdfDocument();
        PdfDocument.Page page = doc.startPage(new PdfDocument.PageInfo.Builder(595, 842, 1).create());
        Canvas canvas = page.getCanvas();

        Paint headerBg = new Paint();
        headerBg.setColor(Color.parseColor("#1E40AF"));
        canvas.drawRect(0, 0, 595, 105, headerBg);

        Paint titlePaint = new Paint();
        titlePaint.setColor(Color.WHITE);
        titlePaint.setTextSize(18f);
        titlePaint.setFakeBoldText(true);
        canvas.drawText("BZU Transport Department - Vehicle Logs Report", 30, 48, titlePaint);

        Paint subPaint = new Paint();
        subPaint.setColor(Color.parseColor("#E0E7FF"));
        subPaint.setTextSize(12f);
        canvas.drawText("Bahauddin Zakariya University, Multan", 30, 74, subPaint);

        Paint bodyPaint = new Paint();
        bodyPaint.setColor(Color.DKGRAY);
        bodyPaint.setTextSize(11f);

        int y = 145;
        double totalExpense = 0.0;
        for (int i = 0; i < logs.size(); i++) {
            VehicleLogEntry l = logs.get(i);
            totalExpense += l.getTotalCost();
            String line = String.format(
                    Locale.US,
                    "%d. %s | %s | %s | %s | Rs.%.0f | %s",
                    i + 1, l.getVehicleReg(), l.getLogDate(), l.getLogType(), l.getVendorName(), l.getTotalCost(), l.getDetails()
            );
            canvas.drawText(line, 30, y, bodyPaint);
            y += 24;
            if (y > 760) break;
        }

        bodyPaint.setFakeBoldText(true);
        canvas.drawText(String.format(Locale.US, "Total Log Expenses: Rs. %.2f", totalExpense), 30, y + 20, bodyPaint);

        doc.finishPage(page);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            doc.writeTo(baos);
        } catch (IOException e) {
            doc.close();
            Toast.makeText(activity, "Error generating PDF report", Toast.LENGTH_SHORT).show();
            return;
        }
        doc.close();

        String fileName = "BZU_Vehicle_Logs_Report.pdf";
        Uri uri = saveToDownloads(activity, fileName, "application/pdf", baos.toByteArray());
        if (uri != null) {
            Toast.makeText(activity, "Vehicle logs PDF exported: " + fileName, Toast.LENGTH_LONG).show();
            shareUri(activity, uri, "application/pdf");
        } else {
            Toast.makeText(activity, "Failed to save vehicle logs PDF report", Toast.LENGTH_SHORT).show();
        }
    }

    private static Uri saveToDownloads(
            @NonNull Context context,
            @NonNull String fileName,
            @NonNull String mimeType,
            @NonNull byte[] bytes
    ) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                values.put(MediaStore.Downloads.MIME_TYPE, mimeType);
                values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

                Uri uri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) return null;
                try (OutputStream out = context.getContentResolver().openOutputStream(uri)) {
                    if (out == null) return null;
                    out.write(bytes);
                    out.flush();
                }
                return uri;
            } else {
                File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (!dir.exists() && !dir.mkdirs()) return null;
                File outFile = new File(dir, fileName);
                try (FileOutputStream out = new FileOutputStream(outFile)) {
                    out.write(bytes);
                    out.flush();
                }
                return Uri.fromFile(outFile);
            }
        } catch (IOException e) {
            return null;
        }
    }

    private static void shareUri(@NonNull Activity activity, @NonNull Uri uri, @NonNull String mimeType) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType(mimeType);
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            activity.startActivity(Intent.createChooser(intent, "Store or Share Vehicle Logs"));
        } catch (Exception ignored) {
        }
    }

    private static String csv(String s) {
        String safe = s == null ? "" : s.replace("\"", "\"\"");
        return "\"" + safe + "\"";
    }
}
