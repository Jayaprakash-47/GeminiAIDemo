package org.example.geminiaidemo.controller;


import org.example.geminiaidemo.model.*;
import org.example.geminiaidemo.service.DocumentProcessingService;
import org.example.geminiaidemo.service.FileStorageService;
import org.example.geminiaidemo.service.JobStore;
import org.example.geminiaidemo.util.FileValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
        import org.springframework.web.multipart.MultipartFile;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class DocumentController {

    private static final Logger log = LoggerFactory.getLogger(DocumentController.class);

    private final FileStorageService        fileStorageService;
    private final DocumentProcessingService processingService;
    private final JobStore                  jobStore;
    private final FileValidator             fileValidator;

    public DocumentController(FileStorageService f, DocumentProcessingService p,
                              JobStore j, FileValidator v) {
        this.fileStorageService = f;
        this.processingService  = p;
        this.jobStore           = j;
        this.fileValidator      = v;
    }

    // Phase 7 — POST /api/process  (sync: upload → full pipeline → result)
    @PostMapping("/process")
    public ResponseEntity<ProcessingResponse> processSynchronously(
            @RequestParam("file") MultipartFile file) throws Exception {
        fileValidator.validate(file);
        String fileId      = fileStorageService.store(file);
        DocumentJob job    = processingService.processSynchronously(fileId, file.getOriginalFilename());
        return ResponseEntity.ok(toResponse(job));
    }

    // Phase 5 — POST /api/process/async  (returns jobId immediately)
    @PostMapping("/process/async")
    public ResponseEntity<Map<String, String>> processAsync(
            @RequestParam("file") MultipartFile file) throws Exception {
        fileValidator.validate(file);
        String fileId = fileStorageService.store(file);
        String jobId  = processingService.submitJob(fileId, file.getOriginalFilename());
        return ResponseEntity.accepted().body(Map.of(
                "jobId",   jobId,
                "status",  "QUEUED",
                "message", "Poll: GET /api/status/" + jobId
        ));
    }

    // Phase 5 — GET /api/status/{jobId}
    @GetMapping("/status/{jobId}")
    public ResponseEntity<?> getJobStatus(@PathVariable String jobId) {
        DocumentJob job = jobStore.get(jobId);
        if (job == null) return ResponseEntity.notFound().build();

        boolean done = job.getStatus() == DocumentJob.Status.COMPLETED
                || job.getStatus() == DocumentJob.Status.FAILED;

        return done
                ? ResponseEntity.ok(toResponse(job))
                : ResponseEntity.ok(Map.of("jobId", jobId, "status", job.getStatus().name()));
    }

    // Phase 6 — POST /api/process/batch  (multi-doc async)
    @PostMapping("/process/batch")
    public ResponseEntity<List<Map<String, String>>> processBatch(
            @RequestParam("files") List<MultipartFile> files) throws Exception {
        fileValidator.validateBatch(files);
        List<Map<String, String>> results = new ArrayList<>();
        for (MultipartFile file : files) {
            String fileId = fileStorageService.store(file);
            String jobId  = processingService.submitJob(fileId, file.getOriginalFilename());
            results.add(Map.of(
                    "fileName",  file.getOriginalFilename(),
                    "fileId",    fileId,
                    "jobId",     jobId,
                    "statusUrl", "/api/status/" + jobId
            ));
        }
        return ResponseEntity.accepted().body(results);
    }

    // POST /api/process/{fileId}  (process already-uploaded file)
    @PostMapping("/process/{fileId}")
    public ResponseEntity<?> processExisting(@PathVariable String fileId) {
        if (!fileStorageService.exists(fileId)) return ResponseEntity.notFound().build();
        String jobId = processingService.submitJob(fileId, "file-" + fileId);
        return ResponseEntity.accepted().body(Map.of(
                "jobId", jobId, "statusUrl", "/api/status/" + jobId));
    }

    private ProcessingResponse toResponse(DocumentJob job) {
        ProcessingResponse r = new ProcessingResponse();
        r.setFileId(job.getFileId());
        r.setExtractedData(job.getResult());
        r.setValidationResult(job.getValidationResult());
        r.setProcessingLog(job.getProcessingLog());
        r.setStatus(job.getStatus() == DocumentJob.Status.FAILED ? "FAILED"
                : (job.getValidationResult() != null && !job.getValidationResult().isValid())
                ? "PARTIAL" : "SUCCESS");
        return r;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleValidation(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneral(Exception ex) {
        log.error("Error: {}", ex.getMessage(), ex);
        return ResponseEntity.internalServerError().body(Map.of("error", ex.getMessage()));
    }
}