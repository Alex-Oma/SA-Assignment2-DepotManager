/*
 * complete every method and constructor marked TODO.
 * Do NOT change the package, the class name, or any method or constructor
 * name, parameter list or return type. You may add private fields and
 * private helper methods.
 */
package util;

import model.Parcel;
import model.ParcelMap;
import model.Worker;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Writes the end-of-day report: collected parcels (and their fees, if
 * known), uncollected parcels, and summary counts/totals.
 *
 * Since the ParcelMap only tracks whether a parcel is collected (not the
 * fee it was collected for), the report recomputes each collected
 * parcel's fee afresh using {@link Worker#calculateFee}, via a
 * short-lived Worker instance, so the report and the live processing use
 * exactly the same, single formula.
 */
public final class ReportWriter {

    private ReportWriter() {
        // utility class: no instances
    }

    /**
     * Writes the end-of-day report to the given file, using UTF-8 encoding.
     * The report contains, in this order:
     *   - a heading line "=== END OF DAY REPORT ===";
     *   - a "COLLECTED PARCELS:" section listing each collected parcel's ID and
     *     fee (recalculated with Worker.calculateFee), or "(none)";
     *   - an "UNCOLLECTED PARCELS:" section listing each uncollected parcel's
     *     ID, weight, dimensions and days in depot, or "(none)";
     *   - a "SUMMARY:" section with the lines "Total parcels: [n]",
     *     "Collected: [n]", "Uncollected: [n]" and
     *     "Total fees collected: £[total]" (total rounded to 2 decimal places).
     *
     * @param filePath  path of the report file to write
     * @param parcelMap the parcels to report on
     * @throws IOException if the file cannot be written
     */
    public static void writeReport(String filePath, ParcelMap parcelMap) throws IOException {
        if (parcelMap == null) {
            throw new IllegalArgumentException("Parcel map must not be null");
        }

        List<Parcel> collectedParcels = new ArrayList<>();
        List<Parcel> uncollectedParcels = new ArrayList<>();
        for (Parcel parcel : parcelMap.getAllParcels()) {
            if (parcel.isCollected()) {
                collectedParcels.add(parcel);
            } else {
                uncollectedParcels.add(parcel);
            }
        }

        Worker worker = new Worker("ReportWriter");
        StringBuilder report = new StringBuilder();
        report.append("=== END OF DAY REPORT ===").append(System.lineSeparator());
        report.append("COLLECTED PARCELS:").append(System.lineSeparator());

        double totalFees = 0.0;
        if (collectedParcels.isEmpty()) {
            report.append("(none)").append(System.lineSeparator());
        } else {
            for (Parcel parcel : collectedParcels) {
                double fee = worker.calculateFee(parcel);
                totalFees += fee;
                report.append(parcel.getId())
                        .append(" - £")
                        .append(fee)
                        .append(System.lineSeparator());
            }
        }

        report.append("UNCOLLECTED PARCELS:").append(System.lineSeparator());
        if (uncollectedParcels.isEmpty()) {
            report.append("(none)").append(System.lineSeparator());
        } else {
            for (Parcel parcel : uncollectedParcels) {
                report.append(parcel.getId())
                        .append(", weight: ").append(parcel.getWeight())
                        .append(", dimensions: ")
                        .append(parcel.getLength()).append(" x ")
                        .append(parcel.getWidth()).append(" x ")
                        .append(parcel.getHeight())
                        .append(", days in depot: ").append(parcel.getDaysInDepot())
                        .append(System.lineSeparator());
            }
        }

        totalFees = Math.round(totalFees * 100.0) / 100.0;
        report.append("SUMMARY:").append(System.lineSeparator())
                .append("Total parcels: ").append(parcelMap.size()).append(System.lineSeparator())
                .append("Collected: ").append(collectedParcels.size()).append(System.lineSeparator())
                .append("Uncollected: ").append(uncollectedParcels.size()).append(System.lineSeparator())
                .append("Total fees collected: £").append(totalFees).append(System.lineSeparator());

        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {
            writer.print(report);
            if (writer.checkError()) {
                throw new IOException("Unable to write report to " + filePath);
            }
        }
    }
}
