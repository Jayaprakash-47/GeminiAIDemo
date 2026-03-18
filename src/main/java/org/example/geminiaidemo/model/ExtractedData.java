package org.example.geminiaidemo.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExtractedData {

    // Core fields (base prompt)
    private String name;
    private String policyNumber;
    private String date;

    // Extended fields — multi-document support (Phase 6)
    private String documentType;   // INSURANCE | INVOICE | MEDICAL | IDENTITY | UNKNOWN
    private String issuerName;
    private String address;
    private String totalAmount;
    private String expiryDate;
    private List<String> lineItems;

    // Metadata
    private Double confidenceScore;    // 0.0 – 1.0 (Phase 4 bonus)
    private String rawGeminiResponse;  // for debugging

    public ExtractedData() {}

    public String getName()                      { return name; }
    public void   setName(String v)              { this.name = v; }
    public String getPolicyNumber()              { return policyNumber; }
    public void   setPolicyNumber(String v)      { this.policyNumber = v; }
    public String getDate()                      { return date; }
    public void   setDate(String v)              { this.date = v; }
    public String getDocumentType()              { return documentType; }
    public void   setDocumentType(String v)      { this.documentType = v; }
    public String getIssuerName()                { return issuerName; }
    public void   setIssuerName(String v)        { this.issuerName = v; }
    public String getAddress()                   { return address; }
    public void   setAddress(String v)           { this.address = v; }
    public String getTotalAmount()               { return totalAmount; }
    public void   setTotalAmount(String v)       { this.totalAmount = v; }
    public String getExpiryDate()                { return expiryDate; }
    public void   setExpiryDate(String v)        { this.expiryDate = v; }
    public List<String> getLineItems()           { return lineItems; }
    public void         setLineItems(List<String> v) { this.lineItems = v; }
    public Double getConfidenceScore()           { return confidenceScore; }
    public void   setConfidenceScore(Double v)   { this.confidenceScore = v; }
    public String getRawGeminiResponse()         { return rawGeminiResponse; }
    public void   setRawGeminiResponse(String v) { this.rawGeminiResponse = v; }
}