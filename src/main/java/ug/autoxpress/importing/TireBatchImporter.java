package ug.autoxpress.importing;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ug.autoxpress.model.Condition;
import ug.autoxpress.model.Tire;

import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Standalone CSV learning example for imported tire rows. It is not wired into the
 * console app or a database, and its CSV has no unit-cost or batch-resale-price fields;
 * therefore it does not yet satisfy persistent import-batch tracking in the brief.
 *
 * Each batch arrives as a CSV file:
 *   sku,brand,size,condition,unit_price,quantity
 *   TYR-0101,Bridgestone,195/65R15,NEW,350000,40
 *
 * Shows: java.nio.file (Path, Files), try-with-resources, checked vs unchecked
 * exceptions, exception chaining, and logging with SLF4J.
 */
public class TireBatchImporter {

    // One logger per class. The name is the class name, so we can tune it in logback.xml.
    private static final Logger log = LoggerFactory.getLogger(TireBatchImporter.class);

    static final String EXPECTED_HEADER = "sku,brand,size,condition,unit_price,quantity";

    public ImportResult importFile(Path csvFile) throws InvalidBatchFileException {
        log.info("Importing tire batch from {}", csvFile);          // {} = placeholder, no string +

        List<String> lines;
        try {
            lines = Files.readAllLines(csvFile, StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {                          // more specific catch first
            throw new InvalidBatchFileException("Batch file not found: " + csvFile, e);
        } catch (IOException e) {
            throw new InvalidBatchFileException("Could not read batch file: " + csvFile, e);
        }

        if (lines.isEmpty() || !lines.get(0).trim().equalsIgnoreCase(EXPECTED_HEADER)) {
            throw new InvalidBatchFileException(
                    "Wrong header in " + csvFile + ". Expected: " + EXPECTED_HEADER);
        }

        List<Tire> imported = new ArrayList<>();
        List<String> rejected = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {       // start at 1: skip the header
            int lineNumber = i + 1;                    // humans count lines from 1
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            try {
                imported.add(parse(line));
            } catch (IllegalArgumentException e) {     // UNCHECKED: bad data in one row
                log.warn("Line {} rejected: {}", lineNumber, e.getMessage());
                rejected.add("line " + lineNumber + ": " + e.getMessage() + " -> " + line);
            }
        }

        log.info("Batch {}: {} imported, {} rejected", csvFile.getFileName(), imported.size(), rejected.size());
        return new ImportResult(imported, rejected);
    }

    /** Turns one CSV row into a Tire, or throws IllegalArgumentException with a clear reason. */
    Tire parse(String line) {
        String[] f = line.split(",", -1);              // -1 keeps empty trailing fields
        if (f.length != 6) {
            throw new IllegalArgumentException("expected 6 fields but found " + f.length);
        }
        Condition condition;
        try {
            condition = Condition.valueOf(f[3].trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("condition must be NEW or USED but was '" + f[3].trim() + "'");
        }
        BigDecimal price;
        int quantity;
        try {
            price = new BigDecimal(f[4].trim());
            quantity = Integer.parseInt(f[5].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("unit_price and quantity must be numbers");
        }
        return new Tire(f[0].trim(), f[1].trim(), f[2].trim(), condition, price, quantity);
    }

    /** Writes rejected rows to a report file so the store keeper can correct them. */
    public void writeRejectReport(ImportResult result, Path reportFile) throws IOException {
        if (reportFile.getParent() != null) {
            Files.createDirectories(reportFile.getParent());   // make the folder if it is missing
        }
        // try-with-resources: the writer is closed automatically, even if an exception is thrown
        try (BufferedWriter out = Files.newBufferedWriter(reportFile, StandardCharsets.UTF_8)) {
            out.write("Rejected rows: " + result.rejected().size());
            out.newLine();
            for (String r : result.rejected()) {
                out.write(r);
                out.newLine();
            }
        }
        log.info("Reject report written to {}", reportFile);
    }

    public static void main(String[] args) {
        TireBatchImporter importer = new TireBatchImporter();
        Path file = Path.of(args.length > 0 ? args[0] : "data/batch-2026-11-japan.csv");
        try {
            ImportResult result = importer.importFile(file);
            result.imported().forEach(t -> System.out.println("OK  " + t));
            result.rejected().forEach(r -> System.out.println("BAD " + r));
            importer.writeRejectReport(result, Path.of("target", "rejects.txt"));
        } catch (InvalidBatchFileException e) {
            log.error("Import failed: {}", e.getMessage());        // the user-facing problem
        } catch (IOException e) {
            log.error("Could not write the reject report", e);    // pass e LAST to log the stack trace
        }
    }
}
