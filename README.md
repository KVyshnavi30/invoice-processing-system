# Invoice Processing System

A web-based invoice management and PDF processing application built using Java and Spring Boot.

## Features
- Upload invoice PDF files.
- Extract invoice number, vendor name, invoice date and total amount.
- Validate invoice details.
- Detect duplicate invoices.
- Save valid invoices to MySQL.
- Display Safe to Approve or Human Review decisions.
- Add, view, edit and delete invoices.
- Dashboard with total invoice count and amount.

## Technologies
- Java
- Spring Boot
- MySQL
- Spring JDBC
- Apache PDFBox
- HTML, CSS, JavaScript
- Maven

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | /invoices | Get invoices |
| POST | /invoices | Add invoice |
| PUT | /invoices/{id} | Update invoice |
| DELETE | /invoices/{id} | Delete invoice |
| POST | /invoices/upload | Upload PDF |

## Run Locally
1. Install Java, Maven and MySQL.
2. Create database `invoice_db`.
3. Configure database credentials in `application.properties`.
4. Run:

```bash
mvn clean install
mvn spring-boot:run
```

5. Open http://localhost:8080

## Current Limitations
- Supports text-based PDFs with expected field labels.
- Scanned PDF OCR is not implemented.
- Line-item extraction is not implemented.
- Date parsing expects dd-MM-yyyy.

## Testing
- Valid invoice upload.
- Duplicate invoice detection.
- Invalid amount validation.
- Missing total amount validation.
- Dashboard and invoice CRUD operations.

## Future Improvements
- OCR for scanned invoices.
- Line-item extraction.
- Support for multiple invoice formats.
- Cloud deployment.
