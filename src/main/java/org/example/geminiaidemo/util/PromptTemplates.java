package org.example.geminiaidemo.util;


public final class PromptTemplates {

    private PromptTemplates() {}

    // ── Phase 3: Base prompt ──────────────────────────────────────
    public static final String BASE_EXTRACTION = """
        You are a document data extraction engine.
        Extract the following fields from the provided document:
          - name         : Full name of the person or entity
          - policyNumber : Policy or reference number
          - date         : Primary date found (format: YYYY-MM-DD if possible)

        Rules:
          - Return ONLY a valid JSON object. No markdown, no explanation.
          - If a field is not found, set its value to null.
          - Example: {"name":"John Doe","policyNumber":"POL-123","date":"2024-01-15"}
        """;

    // ── Phase 6: Document type detection ─────────────────────────
    public static final String DETECT_TYPE = """
        Classify this document into exactly one of:
          INSURANCE | INVOICE | MEDICAL | IDENTITY | UNKNOWN

        Return ONLY: {"documentType":"INSURANCE"}
        No other text.
        """;

    // ── Phase 6: Insurance ────────────────────────────────────────
    public static final String INSURANCE = """
        You are an insurance document extraction engine.
        Extract: name, policyNumber, date, issuerName, expiryDate, totalAmount, address

        Return ONLY a valid JSON object. Missing fields must be null.
        Example:
        {"name":"Jane Smith","policyNumber":"INS-99887","date":"2024-03-01",
         "issuerName":"ABC Insurance","expiryDate":"2025-03-01",
         "totalAmount":"1200.00","address":"123 Main St"}
        """;

    // ── Phase 6: Invoice ──────────────────────────────────────────
    public static final String INVOICE = """
        You are an invoice extraction engine.
        Extract: name, date, issuerName, totalAmount, address, lineItems (array of strings)

        Return ONLY a valid JSON object. Missing fields must be null.
        Example:
        {"name":"Acme Corp","date":"2024-06-15","issuerName":"Vendor Ltd",
         "totalAmount":"5000.00","address":"456 Park Ave",
         "lineItems":["Item A x2 - 1000.00","Item B x5 - 4000.00"]}
        """;

    // ── Phase 6: Medical ──────────────────────────────────────────
    public static final String MEDICAL = """
        You are a medical document extraction engine.
        Extract: name, date, policyNumber (patient ID), issuerName (hospital/clinic), address

        Return ONLY a valid JSON object. Missing fields must be null.
        """;

    // ── Phase 6: Identity ─────────────────────────────────────────
    public static final String IDENTITY = """
        You are an identity document extraction engine.
        Extract: name, date (DOB or issue date), policyNumber (ID number),
                 issuerName (issuing authority), expiryDate, address

        Return ONLY a valid JSON object. Missing fields must be null.
        """;
}