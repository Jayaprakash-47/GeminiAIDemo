package org.example.geminiaidemo.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class DocumentJob {

    public enum Status { QUEUED, PROCESSING, COMPLETED, FAILED }

    private String           jobId;
    private Status           status;
    private String           fileName;
    private String           fileId;
    private Instant          createdAt;
    private Instant          completedAt;
    private ExtractedData    result;
    private ValidationResult validationResult;
    private String           errorMessage;
    private List<String>     processingLog;   // Phase 7 step log

    public DocumentJob() {
        this.processingLog = new ArrayList<>();
        this.createdAt     = Instant.now();
        this.status        = Status.QUEUED;
    }

    public void addLog(String message) {
        processingLog.add("[" + Instant.now() + "] " + message);
    }

    public String getJobId()                              { return jobId; }
    public void   setJobId(String v)                      { this.jobId = v; }
    public Status getStatus()                             { return status; }
    public void   setStatus(Status v)                     { this.status = v; }
    public String getFileName()                           { return fileName; }
    public void   setFileName(String v)                   { this.fileName = v; }
    public String getFileId()                             { return fileId; }
    public void   setFileId(String v)                     { this.fileId = v; }
    public Instant getCreatedAt()                         { return createdAt; }
    public void    setCreatedAt(Instant v)                { this.createdAt = v; }
    public Instant getCompletedAt()                       { return completedAt; }
    public void    setCompletedAt(Instant v)              { this.completedAt = v; }
    public ExtractedData getResult()                      { return result; }
    public void          setResult(ExtractedData v)       { this.result = v; }
    public ValidationResult getValidationResult()         { return validationResult; }
    public void setValidationResult(ValidationResult v)   { this.validationResult = v; }
    public String getErrorMessage()                       { return errorMessage; }
    public void   setErrorMessage(String v)               { this.errorMessage = v; }
    public List<String> getProcessingLog()                { return processingLog; }
    public void         setProcessingLog(List<String> v)  { this.processingLog = v; }
}