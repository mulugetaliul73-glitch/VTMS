package com.example.tms.vehicles;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.print.PrintManager;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class PreviewPrintVehiclePassActivity extends AppCompatActivity {

    public static final String EXTRA_PASS_VEHICLE_DATA = "extra_pass_vehicle_data";

    private VehicleDetailInfo vehicle;
    private LinearLayout previewContainer;
    private View passCardView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(com.example.tms.R.layout.activity_preview_print_vehicle_pass);

        vehicle = (VehicleDetailInfo) getIntent().getSerializableExtra(EXTRA_PASS_VEHICLE_DATA);
        if (vehicle == null) {
            vehicle = new VehicleDetailInfo(
                    "MNU147", "2015", "2015", "Bus", "Diesel", "60", "Active",
                    null, android.R.drawable.ic_menu_directions,
                    "12345", "12345", "22 Feb 2015", "BZU", "-"
            );
        }

        previewContainer = findViewById(com.example.tms.R.id.previewContainer);
        passCardView = findViewById(com.example.tms.R.id.includedPassCard);

        bindVehicleInformation();
        bindOfficialPassCard();

        Button btnCancel = findViewById(com.example.tms.R.id.btnPassCancel);
        Button btnPreview = findViewById(com.example.tms.R.id.btnPassPreview);
        Button btnPrint = findViewById(com.example.tms.R.id.btnPassPrint);

        btnCancel.setOnClickListener(v -> finish());

        btnPreview.setOnClickListener(v -> {
            bindOfficialPassCard();
            previewContainer.setVisibility(View.VISIBLE);
            previewContainer.post(() -> previewContainer.requestFocus());
            Toast.makeText(this, "Preview updated for " + vehicle.getRegistrationNumber(), Toast.LENGTH_SHORT).show();
        });

        btnPrint.setOnClickListener(v -> {
            bindOfficialPassCard();
            previewContainer.setVisibility(View.VISIBLE);
            previewContainer.post(this::printOfficialPassCard);
        });
    }

    private void bindVehicleInformation() {
        String makeModel = vehicle.getMake() + " " + vehicle.getModel();
        ((TextView) findViewById(com.example.tms.R.id.tvSelectedVehicleStrip))
                .setText("Vehicle: " + vehicle.getRegistrationNumber() + " - " + makeModel + " (" + vehicle.getType() + ")");
        ((TextView) findViewById(com.example.tms.R.id.tvInfoReg))
                .setText("Registration Number: " + vehicle.getRegistrationNumber());
        ((TextView) findViewById(com.example.tms.R.id.tvInfoMakeModel))
                .setText("Make & Model: " + makeModel);
        ((TextView) findViewById(com.example.tms.R.id.tvInfoType))
                .setText("Vehicle Type: " + vehicle.getType());
        ((TextView) findViewById(com.example.tms.R.id.tvInfoFuel))
                .setText("Fuel Type: " + vehicle.getFuelType());
        ((TextView) findViewById(com.example.tms.R.id.tvInfoCapacity))
                .setText("Capacity: " + vehicle.getCapacity());
        ((TextView) findViewById(com.example.tms.R.id.tvInfoStatus))
                .setText("Status: " + vehicle.getStatus());
    }

    private void bindOfficialPassCard() {
        String makeModel = vehicle.getMake() + " " + vehicle.getModel();
        String generatedDate = new SimpleDateFormat("MM/dd/yyyy", Locale.US).format(new Date());

        Calendar validCal = Calendar.getInstance();
        validCal.add(Calendar.YEAR, 1);
        String validTill = new SimpleDateFormat("MM/dd/yyyy", Locale.US).format(validCal.getTime());

        ((TextView) passCardView.findViewById(com.example.tms.R.id.tvPassTitle))
                .setText(vehicle.getType() + " Pass");
        ((TextView) passCardView.findViewById(com.example.tms.R.id.tvCardRegistration))
                .setText("Vehicle Registration: " + vehicle.getRegistrationNumber());
        ((TextView) passCardView.findViewById(com.example.tms.R.id.tvCardMakeModel))
                .setText("Make & Model: " + makeModel);
        ((TextView) passCardView.findViewById(com.example.tms.R.id.tvCardVehicleType))
                .setText("Vehicle Type: " + vehicle.getType());
        ((TextView) passCardView.findViewById(com.example.tms.R.id.tvCardFuelType))
                .setText("Fuel Type: " + vehicle.getFuelType());
        ((TextView) passCardView.findViewById(com.example.tms.R.id.tvCardCapacity))
                .setText("Capacity: " + vehicle.getCapacity());
        ((TextView) passCardView.findViewById(com.example.tms.R.id.tvCardStatus))
                .setText("Status: " + vehicle.getStatus());
        ((TextView) passCardView.findViewById(com.example.tms.R.id.tvCardValidTill))
                .setText("Valid Till: " + validTill);
        ((TextView) passCardView.findViewById(com.example.tms.R.id.tvCardTypeStamp))
                .setText(vehicle.getType());
        ((TextView) passCardView.findViewById(com.example.tms.R.id.tvCardMeta))
                .setText("Vehicle: " + vehicle.getRegistrationNumber()
                        + "\nType: " + vehicle.getType()
                        + "\nGenerated: " + generatedDate);
    }

    private void printOfficialPassCard() {
        PrintManager printManager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
        if (printManager == null) {
            Toast.makeText(this, "Print manager is not available on this device", Toast.LENGTH_SHORT).show();
            return;
        }

        String jobName = "BZU_Official_Pass_" + vehicle.getRegistrationNumber();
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

                int width = passCardView.getWidth() > 0 ? passCardView.getWidth() : 540;
                int height = passCardView.getHeight() > 0 ? passCardView.getHeight() : 720;

                PdfDocument.Page page = pdfDocument.startPage(
                        new PdfDocument.PageInfo.Builder(width, height, 1).create()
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
}
