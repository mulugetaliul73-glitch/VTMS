package com.example.tms.drivers;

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
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.print.PrintManager;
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

public final class DriverScheduleExportHelper {

    private DriverScheduleExportHelper() {
    }

    public static void showChooseFormatDialog(
            @NonNull Activity activity,
            @NonNull List<DriverShiftSchedule> schedules,
            @NonNull String baseFileName
    ) {
        View view = LayoutInflater.from(activity).inflate(R.layout.dialog_choose_export_format, null);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(view)
                .create();

        View cardExcel = view.findViewById(R.id.cardExcelFormat);
        View cardPdf = view.findViewById(R.id.cardPdfReport);
        Button btnCancel = view.findViewById(R.id.btnCancelExportFormat);

        cardExcel.setOnClickListener(v -> {
            dialog.dismiss();
            exportSchedulesToExcel(activity, schedules, baseFileName);
        });

        cardPdf.setOnClickListener(v -> {
            dialog.dismiss();
            exportSchedulesToPdf(activity, schedules, baseFileName);
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    public static void exportSchedulesToExcel(
            @NonNull Activity activity,
            @NonNull List<DriverShiftSchedule> schedules,
            @NonNull String baseFileName
    ) {
        String exportedAt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
        StringBuilder csv = new StringBuilder();
        csv.append('\uFEFF');
        csv.append("Sr No,Driver Name,License Number,Date,Shift Start,Shift End,Route,Exported At\n");

        for (int i = 0; i < schedules.size(); i++) {
            DriverShiftSchedule s = schedules.get(i);
            csv.append(i + 1).append(",")
                    .append(escapeCsv(s.getDriverName())).append(",")
                    .append(escapeCsv(s.getLicenseNumber())).append(",")
                    .append(escapeCsv(s.getDate())).append(",")
                    .append(escapeCsv(s.getShiftStart())).append(",")
                    .append(escapeCsv(s.getShiftEnd())).append(",")
                    .append(escapeCsv(s.getRoute())).append(",")
                    .append(escapeCsv(exportedAt)).append("\n");
        }

        String fileName = sanitize(baseFileName) + ".csv";
        Uri uri = writeToDownloads(activity, fileName, "text/csv", csv.toString().getBytes(StandardCharsets.UTF_8));
        if (uri != null) {
            Toast.makeText(activity, "Exported Excel schedule: " + fileName, Toast.LENGTH_LONG).show();
            shareUri(activity, uri, "text/csv");
        } else {
            Toast.makeText(activity, "Failed to export Excel schedule", Toast.LENGTH_SHORT).show();
        }
    }

    public static void exportSchedulesToPdf(
            @NonNull Activity activity,
            @NonNull List<DriverShiftSchedule> schedules,
            @NonNull String baseFileName
    ) {
        PdfDocument doc = new PdfDocument();
        PdfDocument.Page page = doc.startPage(new PdfDocument.PageInfo.Builder(595, 842, 1).create());
        Canvas canvas = page.getCanvas();

        Paint headerPaint = new Paint();
        headerPaint.setColor(Color.parseColor("#1E40AF"));
        canvas.drawRect(0, 0, 595, 105, headerPaint);

        Paint titlePaint = new Paint();
        titlePaint.setColor(Color.WHITE);
        titlePaint.setTextSize(19f);
        titlePaint.setFakeBoldText(true);
        canvas.drawText("BZU Transport Department - Driver Schedule Report", 32, 48, titlePaint);

        Paint subPaint = new Paint();
        subPaint.setColor(Color.parseColor("#E0E7FF"));
        subPaint.setTextSize(13f);
        canvas.drawText("Bahauddin Zakariya University, Multan", 32, 76, subPaint);

        Paint rowPaint = new Paint();
        rowPaint.setColor(Color.DKGRAY);
        rowPaint.setTextSize(12f);

        int y = 145;
        for (int i = 0; i < schedules.size(); i++) {
            DriverShiftSchedule s = schedules.get(i);
            String line = (i + 1) + ". " + s.getDriverName()
                    + " (" + s.getLicenseNumber() + ") | "
                    + s.getDate() + " | "
                    + s.getShiftStart() + " - " + s.getShiftEnd()
                    + " | " + s.getRoute();
            canvas.drawText(line, 32, y, rowPaint);
            y += 24;
            if (y > 790) break;
        }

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

        String fileName = sanitize(baseFileName) + ".pdf";
        Uri uri = writeToDownloads(activity, fileName, "application/pdf", baos.toByteArray());
        if (uri != null) {
            Toast.makeText(activity, "Exported PDF schedule: " + fileName, Toast.LENGTH_LONG).show();
            shareUri(activity, uri, "application/pdf");
        } else {
            Toast.makeText(activity, "Failed to save PDF schedule", Toast.LENGTH_SHORT).show();
        }
    }

    private static Uri writeToDownloads(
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
            activity.startActivity(Intent.createChooser(intent, "Download / Share Schedule"));
        } catch (Exception ignored) {
        }
    }

    private static String escapeCsv(String val) {
        String safe = val == null ? "" : val.replace("\"", "\"\"");
        return "\"" + safe + "\"";
    }

    private static String sanitize(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "driver_schedule";
        return raw.trim().replaceAll("[^A-Za-z0-9_-]", "_");
    }
}
