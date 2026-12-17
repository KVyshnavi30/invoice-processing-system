
package invoice_processing.controller;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/invoices")
public class InvoiceUploadController {

    private final JdbcTemplate jdbcTemplate;

    public InvoiceUploadController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadInvoice(
            @RequestParam("file") MultipartFile file) {

        Map<String, Object> response = new HashMap<>();

        try {
            if (file.isEmpty()) {
                response.put("error", "Please select a PDF file.");
                return ResponseEntity.badRequest().body(response);
            }

            if (file.getOriginalFilename() == null ||
                !file.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
                response.put("error", "Only PDF files are allowed.");
                return ResponseEntity.badRequest().body(response);
            }

            if (file.getSize() > 10 * 1024 * 1024) {
                response.put("error", "PDF size must be less than 10 MB.");
                return ResponseEntity.badRequest().body(response);
            }

            try (PDDocument document = Loader.loadPDF(file.getBytes())) {

                PDFTextStripper stripper = new PDFTextStripper();
                String extractedText = stripper.getText(document);

                if (extractedText.isBlank()) {
                    response.put("error",
                            "No readable text found. This may be a scanned PDF.");
                    return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                            .body(response);
                }

                String vendor = extractValue(
                        extractedText, "Vendor Name:\\s*(.+)");

                String invoiceNumber = extractValue(
                        extractedText, "Invoice Number:\\s*(.+)");

                String invoiceDate = extractValue(
                        extractedText, "Invoice Date:\\s*(.+)");

                String totalAmount = extractValue(
                        extractedText,
                        "Total Amount:\\s*(?:Rs\\.?\\s*)?([0-9,.]+)");

                response.put("fileName", file.getOriginalFilename());
                response.put("vendorName", vendor);
                response.put("invoiceNumber", invoiceNumber);
                response.put("invoiceDate", invoiceDate);
                response.put("totalAmount", totalAmount);
                response.put("extractedText", extractedText);

                // Basic validation
                boolean isValid = true;
                double amount = 0;

                if (vendor.equals("Not Found") ||
                    invoiceNumber.equals("Not Found") ||
                    invoiceDate.equals("Not Found") ||
                    totalAmount.equals("Not Found")) {
                    isValid = false;
                }

                if (isValid) {
                    try {
                        amount = Double.parseDouble(
                                totalAmount.replace(",", ""));

                        if (amount <= 0) {
                            isValid = false;
                        }
                    } catch (NumberFormatException e) {
                        isValid = false;
                    }
                }

                // Duplicate detection
                int duplicateCount = 0;

                if (!invoiceNumber.equals("Not Found") &&
                    !vendor.equals("Not Found")) {

                    duplicateCount = jdbcTemplate.queryForObject(
                            "SELECT COUNT(*) FROM invoices " +
                            "WHERE invoice_number = ? AND vendor_name = ?",
                            Integer.class,
                            invoiceNumber,
                            vendor);
                }

                boolean isDuplicate = duplicateCount > 0;

                // Save valid, non-duplicate invoice
                boolean savedToDatabase = false;

                if (isValid && !isDuplicate) {

                    jdbcTemplate.update(
                            "INSERT INTO invoices " +
                            "(invoice_number, vendor_name, invoice_date, amount) " +
                            "VALUES (?, ?, STR_TO_DATE(?, '%d-%m-%Y'), ?)",
                            invoiceNumber,
                            vendor,
                            invoiceDate,
                            amount);

                    savedToDatabase = true;
                }

                response.put("message",
                        "Invoice processing completed successfully!");

                response.put("validationStatus",
                        isValid ? "VALID" : "INVALID");

                response.put("duplicate", isDuplicate);

                response.put("savedToDatabase", savedToDatabase);

                response.put("decision",
                        isValid && !isDuplicate
                                ? "Safe to Approve"
                                : "Human Review");

                return ResponseEntity.ok(response);
            }

        } catch (IOException e) {
            response.put("error", "Unable to read PDF file.");
            return ResponseEntity.badRequest().body(response);
        }
    }

    private String extractValue(String text, String regex) {

        Pattern pattern = Pattern.compile(
                regex,
                Pattern.CASE_INSENSITIVE | Pattern.MULTILINE);

        Matcher matcher = pattern.matcher(text);

        if (matcher.find()) {
            return matcher.group(1).trim();
        }

        return "Not Found";
    }
}
