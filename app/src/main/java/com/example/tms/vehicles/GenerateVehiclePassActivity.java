package com.example.tms.vehicles;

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
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.io.FileOutputStream;
import java.io.IOException;

public class GenerateVehiclePassActivity extends AppCompatActivity {

    public static final String EXTRA_PASS_VEHICLE = "extra_pass_vehicle";

    private VehicleDetailInfo vehicle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(com.example.tms.R.layout.activity_generate_vehicle_pass);

        vehicle = (VehicleDetailInfo) getIntent().getSerializableExtra(EXTRA_PASS_VEHICLE);
        if (vehicle == null) {
            vehicle = new VehicleDetailInfo(
                    "MNU147", "2015", "2015", "Bus", "Diesel", "60", "Active",
                    null, android.R.drawable.ic_menu_directions,
                    "12345", "12345", "22 Feb 2015", "BZU", "-"
            );
        }

        TextView tvBanner = findViewById(com.example.tms.R.id.tvPassVehicleBanner);
        TextView tvReg = findViewById(com.example.tms.R.id.tvPassRegNumber);
        TextView tvMakeModel = findViewById(com.example.tms.R.id.tvPassMakeModel);
        TextView tvType = findViewById(com.example.tms.R.id.tvPassVehicleType);
        TextView tvFuel = findViewById(com.example.tms.R.id.tvPassFuelType);
        TextView tvCapacity = findViewById(com.example.tms.R.id.tvPassCapacity);
        TextView tvStatus = findViewById(com.example.tms.R.id.tvPassStatus);

        String makeAndModel = vehicle.getMake() + " " + vehicle.getModel();
        tvBanner.setText("Vehicle: " + vehicle.getRegistrationNumber() + " - " + makeAndModel + " (" + vehicle.getType() + ")");
        tvReg.setText("Registration Number: " + vehicle.getRegistrationNumber());
        tvMakeModel.setText("Make & Model: " + makeAndModel);
        tvType.setText("Vehicle Type: " + vehicle.getType());
        tvFuel.setText("Fuel Type: " + vehicle.getFuelType());
        tvCapacity.setText("Capacity: " + vehicle.getCapacity());
        tvStatus.setText("Status: " + vehicle.getStatus());

        Button btnCancel = findViewById(com.example.tms.R.id.btnCancelVehiclePass);
        Button btnPreview = findViewById(com.example.tms.R.id.btnPreviewVehiclePass);
        Button btnPrint = findViewById(com.example.tms.R.id.btnPrintVehiclePass);

        btnCancel.setOnClickListener(v -> finish());
        btnPreview.setOnClickListener(v -> showPassPreviewDialog());
        btnPrint.setOnClickListener(v -> printVehiclePassDocument());
    }

    private String buildPassSummaryText() {
        return "BZU TRANSPORT DEPARTMENT - VEHICLE PASS\n"
                + "--------------------------------------\n"
                + "Registration Number: " + vehicle.getRegistrationNumber() + "\n"
                + "Make & Model: " + vehicle.getMake() + " " + vehicle.getModel() + "\n"
                + "Vehicle Type: " + vehicle.getType() + "\n"
                + "Fuel Type: " + vehicle.getFuelType() + "\n"
                + "Capacity: " + vehicle.getCapacity() + "\n"
                + "Status: " + vehicle.getStatus();
    }

    private void showPassPreviewDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Vehicle Pass Preview")
                .setMessage(buildPassSummaryText())
                .setPositiveButton("Print Vehicle Pass", (d, w) -> printVehiclePassDocument())
                .setNegativeButton("Close", null)
                .show();
    }

    private void printVehiclePassDocument() {
        PrintManager printManager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
        if (printManager == null) {
            Toast.makeText(this, "Print service unavailable", Toast.LENGTH_SHORT).show();
            return;
        }

        String jobName = "BZU_Vehicle_Pass_" + vehicle.getRegistrationNumber();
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
                PdfDocument.Page page = pdfDocument.startPage(new PdfDocument.PageInfo.Builder(595, 842, 1).create());
                Canvas canvas = page.getCanvas();
                Paint paint = new Paint();
                paint.setColor(Color.BLACK);
                paint.setTextSize(16f);

                int y = 60;
                for (String line : buildPassSummaryText().split("\n")) {
                    canvas.drawText(line, 48, y, paint);
                    y += 28;
                }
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
}
