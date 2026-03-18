package org.example.geminiaidemo.model;

public class UploadResponse {
    private String fileId;
    private String originalFileName;
    private String contentType;
    private long   fileSizeBytes;
    private String message;

    public UploadResponse() {}

    public UploadResponse(String fileId, String originalFileName,
                          String contentType, long fileSizeBytes) {
        this.fileId           = fileId;
        this.originalFileName = originalFileName;
        this.contentType      = contentType;
        this.fileSizeBytes    = fileSizeBytes;
        this.message          = "File uploaded successfully";
    }

    public String getFileId()                   { return fileId; }
    public void   setFileId(String v)           { this.fileId = v; }
    public String getOriginalFileName()         { return originalFileName; }
    public void   setOriginalFileName(String v) { this.originalFileName = v; }
    public String getContentType()              { return contentType; }
    public void   setContentType(String v)      { this.contentType = v; }
    public long   getFileSizeBytes()            { return fileSizeBytes; }
    public void   setFileSizeBytes(long v)      { this.fileSizeBytes = v; }
    public String getMessage()                  { return message; }
    public void   setMessage(String v)          { this.message = v; }
}