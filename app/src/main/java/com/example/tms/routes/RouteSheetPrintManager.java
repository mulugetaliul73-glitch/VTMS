package com.example.tms.routes;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.print.PrintManager;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.tms.model.RouteAssignment;

import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class RouteSheetPrintManager {

    private RouteSheetPrintManager() {
    }

    public static void printRouteSheet(
            @NonNull Activity activity,
            @NonNull List<RouteAssignment> allAssignments,
            @NonNull String selectedDate
    ) {
        List<RouteAssignment> matching = new ArrayList<>();
        for (RouteAssignment a : allAssignments) {
            if (selectedDate.equalsIgnoreCase(a.getDate()) || selectedDate.isEmpty()) {
                matching.add(a);
            }
        }

        if (matching.isEmpty()) {
            Toast.makeText(activity, "No route assignments found for " + selectedDate, Toast.LENGTH_SHORT).show();
            return;
        }

        PrintManager printManager = (PrintManager) activity.getSystemService(Context.PRINT_SERVICE);
        if (printManager == null) {
            Toast.makeText(activity, "Printing service not available on this device", Toast.LENGTH_SHORT).show();
            return;
        }

        String jobName = "BZU_Route_Assignment_Sheet_" + selectedDate.replace("/", "-");

        printManager.print(
                jobName,
                new PrintDocumentAdapter() {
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
                        PdfDocument pdfDocument = new PdfDocument();
                        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
                        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
                        Canvas canvas = page.getCanvas();

                        drawRouteSheetCanvas(canvas, matching, selectedDate);

                        pdfDocument.finishPage(page);

                        try (FileOutputStream out = new FileOutputStream(destination.getFileDescriptor())) {
                            pdfDocument.writeTo(out);
                        } catch (IOException e) {
                            callback.onWriteFailed(e.getMessage());
                            pdfDocument.close();
                            return;
                        } finally {
                            pdfDocument.close();
                        }

                        callback.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});
                    }
                },
                null
        );
    }

    private static void drawRouteSheetCanvas(Canvas canvas, List<RouteAssignment> assignments, String selectedDate) {
        Paint bgPaint = new Paint();
        bgPaint.setColor(Color.WHITE);
        canvas.drawRect(0, 0, 595, 842, bgPaint);

        // Header Banner
        Paint headerPaint = new Paint();
        headerPaint.setColor(Color.parseColor("#241663"));
        canvas.drawRect(0, 0, 595, 110, headerPaint);

        Paint titlePaint = new Paint();
        titlePaint.setColor(Color.WHITE);
        titlePaint.setTextSize(18f);
        titlePaint.setFakeBoldText(true);
        canvas.drawText("BAHAUDDIN ZAKARIYA UNIVERSITY, MULTAN", 30, 45, titlePaint);

        Paint subTitlePaint = new Paint();
        subTitlePaint.setColor(Color.parseColor("#E0E7FF"));
        subTitlePaint.setTextSize(13f);
        canvas.drawText("TRANSPORT DEPARTMENT - DAILY ROUTE ASSIGNMENT SHEET", 30, 72, subTitlePaint);

        String generatedAt = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
        subTitlePaint.setTextSize(10f);
        canvas.drawText("Scheduled Date: " + selectedDate + " | Generated: " + generatedAt, 30, 95, subTitlePaint);

        // Table Column Headers
        Paint tableHeaderBg = new Paint();
        tableHeaderBg.setColor(Color.parseColor("#E8EAF6"));
        canvas.drawRect(24, 130, 571, 160, tableHeaderBg);

        Paint headerTextPaint = new Paint();
        headerTextPaint.setColor(Color.parseColor("#1A1C2E"));
        headerTextPaint.setTextSize(11f);
        headerTextPaint.setFakeBoldText(true);

        canvas.drawText("#", 30, 150, headerTextPaint);
        canvas.drawText("Vehicle", 65, 150, headerTextPaint);
        canvas.drawText("Driver", 150, 150, headerTextPaint);
        canvas.drawText("Staff", 260, 150, headerTextPaint);
        canvas.drawText("Assigned Route", 370, 150, headerTextPaint);

        // Table Rows
        Paint rowTextPaint = new Paint();
        rowTextPaint.setColor(Color.DKGRAY);
        rowTextPaint.setTextSize(10.5f);

        Paint linePaint = new Paint();
        linePaint.setColor(Color.parseColor("#E5E7EB"));
        linePaint.setStrokeWidth(1f);

        int y = 185;
        for (int i = 0; i < assignments.size(); i++) {
            RouteAssignment a = assignments.get(i);
            canvas.drawText(String.valueOf(i + 1), 30, y, rowTextPaint);
            canvas.drawText(truncate(a.getVehicle(), 12), 65, y, rowTextPaint);
            canvas.drawText(truncate(a.getDriver(), 14), 150, y, rowTextPaint);
            canvas.drawText(truncate(a.getStaff(), 14), 260, y, rowTextPaint);
            canvas.drawText(truncate(a.getRoute(), 24), 370, y, rowTextPaint);

            canvas.drawLine(24, y + 10, 571, y + 10, linePaint);
            y += 28;
            if (y > 780) break;
        }

        // Footer Signatures Row
        Paint footerPaint = new Paint();
        footerPaint.setColor(Color.GRAY);
        footerPaint.setTextSize(10f);
        canvas.drawText("Prepared By: Transport Officer", 30, 810, footerPaint);
        canvas.drawText("Approved By: Incharge Transport", 360, 810, footerPaint);
    }

    private static String truncate(String val, int maxLen) {
        if (val == null) return "-";
        String str = val.trim();
        return str.length() > maxLen ? str.substring(0, maxLen - 1) + "…" : str;
    }
}
