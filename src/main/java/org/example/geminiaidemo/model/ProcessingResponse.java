package org.example.geminiaidemo.model;
import java.util.List;

public class ProcessingResponse {
    private String           fileId;
    private ExtractedData    extractedData;
    private ValidationResult validationResult;
    private String           status;       // SUCCESS | PARTIAL | FAILED
    private List<String>     processingLog;

    public ProcessingResponse() {}

    public String getFileId()                           { return fileId; }
    public void   setFileId(String v)                   { this.fileId = v; }
    public ExtractedData getExtractedData()             { return extractedData; }
    public void setExtractedData(ExtractedData v)       { this.extractedData = v; }
    public ValidationResult getValidationResult()       { return validationResult; }
    public void setValidationResult(ValidationResult v) { this.validationResult = v; }
    public String getStatus()                           { return status; }
    public void   setStatus(String v)                   { this.status = v; }
    public List<String> getProcessingLog()              { return processingLog; }
    public void setProcessingLog(List<String> v)        { this.processingLog = v; }
}