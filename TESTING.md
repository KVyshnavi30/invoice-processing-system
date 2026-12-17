# Invoice Processing - Testing Log

## Test Results

| Test Case | Input | Expected Result | Actual Result |
|---|---|---|---|
| 1. Valid Invoice | INV1001 PDF | Valid, saved to database | Passed |
| 2. Duplicate Invoice | Upload INV1001 again | Human Review, not saved | Passed |
| 3. Invalid Amount | INV1003 PDF | Invalid, not saved | Passed |
| 4. Missing Total Amount | INV1004 PDF | Invalid, not saved | Passed |
| 5. Scanned PDF | Scanned invoice | OCR extraction required | Not implemented |

## Observations
- Valid invoices are saved to MySQL.
- Duplicate invoices are identified using invoice number and vendor name.
- Invalid invoices are not saved.
- Missing required total amount results in Human Review.
- Scanned PDF OCR is not currently supported.

## Conclusion
The basic invoice upload, extraction, validation, duplicate detection and database integration workflows were tested successfully. Further improvements are required for OCR and line-item extraction.
