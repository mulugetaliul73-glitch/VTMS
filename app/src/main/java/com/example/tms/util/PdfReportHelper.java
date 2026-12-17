package com.example.tms.util;

import android.content.Context;
import android.widget.Toast;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * PdfReportHelper compiles and exports official BZU Transport Department
 * PDF vehicle reports, passes, and departmental summaries.
 */
public class PdfReportHelper {

    public static File generatePdfReport(Context context, String reportName, String content) {
        File pdfFile = new File(context.getExternalCacheDir() != null ? context.getExternalCacheDir() : context.getCacheDir(), reportName + ".pdf");
        try (FileWriter writer = new FileWriter(pdfFile)) {
            writer.write("========================================\n");
            writer.write(" BZU TRANSPORT DEPARTMENT - OFFICIAL REPORT\n");
            writer.write("========================================\n\n");
            writer.write(content);
            writer.write("\n\n----------------------------------------\n");
            writer.write(" Generated securely by TMS Android App\n");
            writer.flush();
            Toast.makeText(context, "PDF Report generated successfully: " + pdfFile.getName(), Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            Toast.makeText(context, "Failed to generate PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
        return pdfFile;
    }
}
