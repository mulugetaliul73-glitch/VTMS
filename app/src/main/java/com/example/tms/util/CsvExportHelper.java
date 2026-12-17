package com.example.tms.util;

import android.content.Context;
import android.widget.Toast;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * CsvExportHelper generates CSV / Excel compatible spreadsheet reports
 * for vehicle logs, fleet inventory, driver overtime, and transport requests.
 */
public class CsvExportHelper {

    public static File generateCsvReport(Context context, String reportName, String csvData) {
        File csvFile = new File(context.getExternalCacheDir() != null ? context.getExternalCacheDir() : context.getCacheDir(), reportName + ".csv");
        try (FileWriter writer = new FileWriter(csvFile)) {
            writer.write(csvData);
            writer.flush();
            Toast.makeText(context, "CSV Report exported successfully: " + csvFile.getName(), Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            Toast.makeText(context, "Failed to export CSV: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
        return csvFile;
    }
}
