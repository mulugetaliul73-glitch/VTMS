package com.example.tms.maintenance;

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

import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class VehicleLogPrintManager {

    private VehicleLogPrintManager() {
    }

    public static void printLogReceipt(@NonNull Activity activity, @NonNull VehicleLogEntry log) {
        PrintManager printManager = (PrintManager) activity.getSystemService(Context.PRINT_SERVICE);
        if (printManager == null) {
            Toast.makeText(activity, "Printing service unavailable", Toast.LENGTH_SHORT).show();
            return;
        }

        String jobName = "Vehicle_Log_Slip_" + log.getVehicleReg() + "_" + log.getId();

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
                        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 420, 1).create(); // Receipt format (Half A4)
                        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
                        Canvas canvas = page.getCanvas();

                        drawLogReceiptCanvas(canvas, log);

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

    private static void drawLogReceiptCanvas(Canvas canvas, VehicleLogEntry log) {
        Paint bgPaint = new Paint();
        bgPaint.setColor(Color.WHITE);
        canvas.drawRect(0, 0, 595, 420, bgPaint);

        Paint headerPaint = new Paint();
        headerPaint.setColor(Color.parseColor("#241663"));
        canvas.drawRect(0, 0, 595, 80, headerPaint);

        Paint titlePaint = new Paint();
        titlePaint.setColor(Color.WHITE);
        titlePaint.setTextSize(16f);
        titlePaint.setFakeBoldText(true);
        canvas.drawText("BAHAUDDIN ZAKARIYA UNIVERSITY, MULTAN", 24, 38, titlePaint);

        Paint subTitlePaint = new Paint();
        subTitlePaint.setColor(Color.parseColor("#E0E7FF"));
        subTitlePaint.setTextSize(12f);
        canvas.drawText("TRANSPORT DEPARTMENT - VEHICLE LOG RECEIPT / SLIP", 24, 60, subTitlePaint);

        Paint labelPaint = new Paint();
        labelPaint.setColor(Color.parseColor("#64748B"));
        labelPaint.setTextSize(11f);

        Paint valPaint = new Paint();
        valPaint.setColor(Color.parseColor("#0F172A"));
        valPaint.setTextSize(13f);
        valPaint.setFakeBoldText(true);

        int y = 115;

        canvas.drawText("Log Entry ID:", 30, y, labelPaint);
        canvas.drawText("#LOG-" + log.getId(), 140, y, valPaint);

        canvas.drawText("Vehicle Reg:", 300, y, labelPaint);
        canvas.drawText(log.getVehicleReg(), 400, y, valPaint);

        y += 35;
        canvas.drawText("Date:", 30, y, labelPaint);
        canvas.drawText(log.getLogDate(), 140, y, valPaint);

        canvas.drawText("Log Category:", 300, y, labelPaint);
        canvas.drawText(log.getLogType(), 400, y, valPaint);

        y += 35;
        canvas.drawText("Vendor Name:", 30, y, labelPaint);
        canvas.drawText(log.getVendorName(), 140, y, valPaint);

        canvas.drawText("Total Cost:", 300, y, labelPaint);
        canvas.drawText(String.format(Locale.US, "Rs. %.2f", log.getTotalCost()), 400, y, valPaint);

        y += 35;
        canvas.drawText("Qty / Reading:", 30, y, labelPaint);
        canvas.drawText(log.getQuantityOrOdometer(), 140, y, valPaint);

        y += 35;
        canvas.drawText("Details / Notes:", 30, y, labelPaint);
        canvas.drawText(log.getDetails(), 140, y, valPaint);

        // Signatures
        Paint footerPaint = new Paint();
        footerPaint.setColor(Color.GRAY);
        footerPaint.setTextSize(10f);
        canvas.drawText("Driver / Authorized Signature: ______________", 30, 380, footerPaint);
        canvas.drawText("Incharge Transport Signature: ______________", 320, 380, footerPaint);
    }
}
