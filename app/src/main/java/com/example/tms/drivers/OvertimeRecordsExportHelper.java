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
import android.os.Environment;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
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

public final class OvertimeRecordsExportHelper {

    private OvertimeRecordsExportHelper() {
    }

    public static void showChooseExportFormatDialog(
            @NonNull Activity activity,
            @NonNull List<DriverOvertimeRecord> records,
            @NonNull String baseFileName
    ) {
        View view = LayoutInflater.from(activity).inflate(R.layout.dialog_choose_export_format, null);
        TextView tvPrompt = view.findViewById(android.R.id.text1);
        if (tvPrompt != null) {
            tvPrompt.setText("Select the format you want to export the overtime records:");
        }

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(view)
                .create();

        View cardExcel = view.findViewById(R.id.cardExcelFormat);
        View cardPdf = view.findViewById(R.id.cardPdfReport);
        Button btnCancel = view.findViewById(R.id.btnCancelExportFormat);

        cardExcel.setOnClickListener(v -> {
            dialog.dismiss();
            exportOvertimeToExcel(activity, records, baseFileName);
        });

        cardPdf.setOnClickListener(v -> {
            dialog.dismiss();
            exportOvertimeToPdf(activity, records, baseFileName);
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    public static void exportOvertimeToExcel(
            @NonNull Activity activity,
            @NonNull List<DriverOvertimeRecord> records,
            @NonNull String baseFileName
    ) {
        String exportedAt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF');
        sb.append("Sr No,Driver Name,Date,Scheduled Hours,Actual Hours,Overtime Hours,Status,Exported At\n");

        for (int i = 0; i < records.size(); i++) {
            DriverOvertimeRecord r = records.get(i);
            sb.append(i + 1).append(",")
                    .append(csv(r.getDriverName())).append(",")
                    .append(csv(r.getDate())).append(",")
                    .append(r.getScheduledHours()).append(",")
                    .append(r.getActualHours()).append(",")
                    .append(r.getOvertimeHours()).append(",")
                    .append(csv(r.getStatus())).append(",")
                    .append(csv(exportedAt)).append("\n");
        }

        String fileName = sanitize(baseFileName) + ".csv";
        Uri uri = saveBytes(activity, fileName, "text/csv", sb.toString().getBytes(StandardCharsets.UTF_8));
        if (uri != null) {
            Toast.makeText(activity, "Overtime Excel exported: " + fileName, Toast.LENGTH_LONG).show();
            shareFile(activity, uri, "text/csv");
        } else {
            Toast.makeText(activity, "Failed to export overtime Excel file", Toast.LENGTH_SHORT).show();
        }
    }

    public static void exportOvertimeToPdf(
            @NonNull Activity activity,
            @NonNull List<DriverOvertimeRecord> records,
            @NonNull String baseFileName
    ) {
        PdfDocument doc = new PdfDocument();
        PdfDocument.Page page = doc.startPage(new PdfDocument.PageInfo.Builder(595, 842, 1).create());
        Canvas canvas = page.getCanvas();

        Paint headerBg = new Paint();
        headerBg.setColor(Color.parseColor("#1E40AF"));
        canvas.drawRect(0, 0, 595, 105, headerBg);

        Paint titlePaint = new Paint();
        titlePaint.setColor(Color.WHITE);
        titlePaint.setTextSize(19f);
        titlePaint.setFakeBoldText(true);
        canvas.drawText("BZU Transport Department - Driver Overtime Report", 32, 48, titlePaint);

        Paint subPaint = new Paint();
        subPaint.setColor(Color.parseColor("#E0E7FF"));
        subPaint.setTextSize(13f);
        canvas.drawText("Bahauddin Zakariya University, Multan", 32, 76, subPaint);

        Paint bodyPaint = new Paint();
        bodyPaint.setColor(Color.DKGRAY);
        bodyPaint.setTextSize(12f);

        int y = 145;
        double totalOt = 0.0;
        for (int i = 0; i < records.size(); i++) {
            DriverOvertimeRecord r = records.get(i);
            totalOt += r.getOvertimeHours();
            String line = String.format(
                    Locale.US,
                    "%d. %s | %s | Sched: %.1fh | Actual: %.1fh | OT: %.1fh | %s",
                    i + 1, r.getDriverName(), r.getDate(),
                    r.getScheduledHours(), r.getActualHours(), r.getOvertimeHours(), r.getStatus()
            );
            canvas.drawText(line, 32, y, bodyPaint);
            y += 24;
            if (y > 760) break;
        }

        bodyPaint.setFakeBoldText(true);
        canvas.drawText(String.format(Locale.US, "Total Overtime Hours: %.1fh", totalOt), 32, y + 18, bodyPaint);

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
        Uri uri = saveBytes(activity, fileName, "application/pdf", baos.toByteArray());
        if (uri != null) {
            Toast.makeText(activity, "Overtime PDF exported: " + fileName, Toast.LENGTH_LONG).show();
            shareFile(activity, uri, "application/pdf");
        } else {
            Toast.makeText(activity, "Failed to save overtime PDF report", Toast.LENGTH_SHORT).show();
        }
    }

    private static Uri saveBytes(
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

    private static void shareFile(@NonNull Activity activity, @NonNull Uri uri, @NonNull String mimeType) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType(mimeType);
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            activity.startActivity(Intent.createChooser(intent, "Store, Share, or Archive Overtime Report"));
        } catch (Exception ignored) {
        }
    }

    private static String csv(String s) {
        String safe = s == null ? "" : s.replace("\"", "\"\"");
        return "\"" + safe + "\"";
    }

    private static String sanitize(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "driver_overtime_records";
        return raw.trim().replaceAll("[^A-Za-z0-9_-]", "_");
    }
}
