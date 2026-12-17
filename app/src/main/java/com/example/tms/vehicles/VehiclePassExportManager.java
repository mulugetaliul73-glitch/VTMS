package com.example.tms.vehicles;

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
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class VehiclePassExportManager {

    private VehiclePassExportManager() {
    }

    public static void printPassView(@NonNull Activity activity, @NonNull View passCardView, @NonNull VehicleDetailInfo vehicle) {
        PrintManager printManager = (PrintManager) activity.getSystemService(Context.PRINT_SERVICE);
        if (printManager == null) {
            Toast.makeText(activity, "Print service is unavailable", Toast.LENGTH_SHORT).show();
            return;
        }

        String safeReg = vehicle.getRegistrationNumber().replaceAll("[^A-Za-z0-9_-]", "_");
        String jobName = "BZU_Vehicle_Pass_" + safeReg;

        printManager.print(jobName, new PrintDocumentAdapter() {
            private PdfDocument pdfDocument;

            @Override
            public void onLayout(
                    PrintAttributes oldAttributes,
                    PrintAttributes newAttributes,
                    CancellationSignal cancellationSignal,
                    LayoutResultCallback callback,
                    Bundle extras
            ) {
                if (cancellationSignal.isCanceled()) {
                    callback.onLayoutCancelled();
                    return;
                }
                pdfDocument = new PdfDocument();
                PrintDocumentInfo info = new PrintDocumentInfo.Builder(jobName + ".pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(1)
                        .build();
                callback.onLayoutFinished(info, true);
            }

            @Override
            public void onWrite(
                    PageRange[] pages,
                    ParcelFileDescriptor destination,
                    CancellationSignal cancellationSignal,
                    WriteResultCallback callback
            ) {
                if (cancellationSignal.isCanceled()) {
                    callback.onWriteCancelled();
                    return;
                }

                int viewWidth = passCardView.getWidth() > 0 ? passCardView.getWidth() : 595;
                int viewHeight = passCardView.getHeight() > 0 ? passCardView.getHeight() : 842;

                PdfDocument.Page page = pdfDocument.startPage(
                        new PdfDocument.PageInfo.Builder(viewWidth, viewHeight, 1).create()
                );
                Canvas canvas = page.getCanvas();
                passCardView.draw(canvas);
                pdfDocument.finishPage(page);

                try (FileOutputStream out = new FileOutputStream(destination.getFileDescriptor())) {
                    pdfDocument.writeTo(out);
                    callback.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});
                } catch (IOException e) {
                    callback.onWriteFailed(e.getMessage());
                } finally {
                    pdfDocument.close();
                    pdfDocument = null;
                }
            }
        }, null);
    }

    public static void showExportFormatDialog(@NonNull Activity activity, @NonNull VehicleDetailInfo vehicle) {
        String[] formats = {"Excel Format", "PDF Report"};
        new AlertDialog.Builder(activity)
                .setTitle("Export Vehicle Pass")
                .setItems(formats, (dialog, which) -> {
                    if (which == 0) {
                        exportAsExcelCsv(activity, vehicle);
                    } else {
                        exportAsPdfReport(activity, vehicle);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private static void exportAsExcelCsv(@NonNull Activity activity, @NonNull VehicleDetailInfo vehicle) {
        String generated = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
        String csvContent = "Registration Number,Make,Model,Vehicle Type,Fuel Type,Capacity,Status,Engine Number,Chassis Number,Owner Name,Generated At\n"
                + escapeCsv(vehicle.getRegistrationNumber()) + ","
                + escapeCsv(vehicle.getMake()) + ","
                + escapeCsv(vehicle.getModel()) + ","
                + escapeCsv(vehicle.getType()) + ","
                + escapeCsv(vehicle.getFuelType()) + ","
                + escapeCsv(vehicle.getCapacity()) + ","
                + escapeCsv(vehicle.getStatus()) + ","
                + escapeCsv(vehicle.getEngineNumber()) + ","
                + escapeCsv(vehicle.getChassisNumber()) + ","
                + escapeCsv(vehicle.getOwnerName()) + ","
                + escapeCsv(generated) + "\n";

        String fileName = "BZU_Vehicle_Pass_" + sanitize(vehicle.getRegistrationNumber()) + ".csv";
        Uri savedUri = writeBytesToDownloads(
                activity,
                fileName,
                "text/csv",
                csvContent.getBytes(StandardCharsets.UTF_8)
        );

        if (savedUri != null) {
            Toast.makeText(activity, "Excel Format exported: " + fileName, Toast.LENGTH_LONG).show();
            offerShareFile(activity, savedUri, "text/csv");
        } else {
            Toast.makeText(activity, "Failed to export Excel Format file", Toast.LENGTH_SHORT).show();
        }
    }

    private static void exportAsPdfReport(@NonNull Activity activity, @NonNull VehicleDetailInfo vehicle) {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);

        Canvas canvas = page.getCanvas();
        Paint headerBg = new Paint();
        headerBg.setColor(Color.parseColor("#1E40AF"));
        canvas.drawRect(0, 0, 595, 110, headerBg);

        Paint titlePaint = new Paint();
        titlePaint.setColor(Color.WHITE);
        titlePaint.setTextSize(20f);
        titlePaint.setFakeBoldText(true);
        canvas.drawText("BZU Transport Department - Vehicle Pass Report", 36, 52, titlePaint);

        Paint subTitlePaint = new Paint();
        subTitlePaint.setColor(Color.parseColor("#E0E7FF"));
        subTitlePaint.setTextSize(14f);
        canvas.drawText("Bahauddin Zakariya University, Multan", 36, 82, subTitlePaint);

        Paint bodyPaint = new Paint();
        bodyPaint.setColor(Color.DKGRAY);
        bodyPaint.setTextSize(15f);

        String[] lines = {
                "Registration Number: " + vehicle.getRegistrationNumber(),
                "Make & Model: " + vehicle.getMake() + " " + vehicle.getModel(),
                "Vehicle Type: " + vehicle.getType(),
                "Fuel Type: " + vehicle.getFuelType(),
                "Capacity: " + vehicle.getCapacity(),
                "Status: " + vehicle.getStatus(),
                "Engine Number: " + vehicle.getEngineNumber(),
                "Chassis Number: " + vehicle.getChassisNumber(),
                "Owner Name: " + vehicle.getOwnerName(),
                "Remarks: " + vehicle.getRemarksOrDash(),
                "Generated On: " + new SimpleDateFormat("MM/dd/yyyy", Locale.US).format(new Date())
        };

        int y = 160;
        for (String line : lines) {
            canvas.drawText(line, 44, y, bodyPaint);
            y += 32;
        }

        document.finishPage(page);

        String fileName = "BZU_Vehicle_Pass_Report_" + sanitize(vehicle.getRegistrationNumber()) + ".pdf";
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        try {
            document.writeTo(baos);
        } catch (IOException e) {
            document.close();
            Toast.makeText(activity, "Error generating PDF report", Toast.LENGTH_SHORT).show();
            return;
        }
        document.close();

        Uri savedUri = writeBytesToDownloads(activity, fileName, "application/pdf", baos.toByteArray());
        if (savedUri != null) {
            Toast.makeText(activity, "PDF Report exported: " + fileName, Toast.LENGTH_LONG).show();
            offerShareFile(activity, savedUri, "application/pdf");
        } else {
            Toast.makeText(activity, "Failed to save PDF Report", Toast.LENGTH_SHORT).show();
        }
    }

    private static Uri writeBytesToDownloads(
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

    private static void offerShareFile(@NonNull Activity activity, @NonNull Uri fileUri, @NonNull String mimeType) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType(mimeType);
        shareIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            activity.startActivity(Intent.createChooser(shareIntent, "Share / Archive Vehicle Pass"));
        } catch (Exception ignored) {
        }
    }

    private static String escapeCsv(String value) {
        String safe = value == null ? "" : value.replace("\"", "\"\"");
        return "\"" + safe + "\"";
    }

    private static String sanitize(String input) {
        return input == null ? "vehicle" : input.replaceAll("[^A-Za-z0-9_-]", "_");
    }
}
