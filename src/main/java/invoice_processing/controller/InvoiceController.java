
package invoice_processing.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Map;

@RestController
public class InvoiceController {

    private final JdbcTemplate jdbcTemplate;

    public InvoiceController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    // GET API
    @GetMapping("/invoices")
    public List<Map<String, Object>> getInvoices() {
        String sql = "SELECT * FROM invoices";
        return jdbcTemplate.queryForList(sql);
    }

    // POST API
    @PostMapping("/invoices")
    @ResponseStatus(HttpStatus.CREATED)
    public String addInvoice(@RequestBody Map<String, Object> invoice) {
        String sql = "INSERT INTO invoices (invoice_number, vendor_name, invoice_date, amount) VALUES (?, ?, ?, ?)";

        jdbcTemplate.update(
            sql,
            invoice.get("invoice_number"),
            invoice.get("vendor_name"),
            invoice.get("invoice_date"),
            invoice.get("amount")
        );

        return "Invoice added successfully!";
    }

    // PUT API
    @PutMapping("/invoices/{id}")
    public String updateInvoice(
            @PathVariable int id,
            @RequestBody Map<String, Object> invoice) {

        String sql = "UPDATE invoices SET invoice_number = ?, vendor_name = ?, invoice_date = ?, amount = ? WHERE id = ?";

        int rows = jdbcTemplate.update(
            sql,
            invoice.get("invoice_number"),
            invoice.get("vendor_name"),
            invoice.get("invoice_date"),
            invoice.get("amount"),
            id
        );

        if (rows == 0) {
            return "Invoice not found!";
        }

        return "Invoice updated successfully!";
    }

    // DELETE API
    @DeleteMapping("/invoices/{id}")
    public String deleteInvoice(@PathVariable int id) {

        String sql = "DELETE FROM invoices WHERE id = ?";

        int rows = jdbcTemplate.update(sql, id);

        if (rows == 0) {
            return "Invoice not found!";
        }

        return "Invoice deleted successfully!";
    }
}
