package org.example.geminiaidemo.service;


import org.example.geminiaidemo.model.DocumentJob;
import org.example.geminiaidemo.model.DocumentJob.Status;
import org.example.geminiaidemo.model.ExtractedData;
import org.example.geminiaidemo.model.ValidationResult;
import org.example.geminiaidemo.util.PromptTemplates;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.UUID;

@Service
public class DocumentProcessingService {

    private static final Logger log = LoggerFactory.getLogger(DocumentProcessingService.class);

    private final FileStorageService fileStorageService;
    private final GeminiService      geminiService;
    private final ValidationService  validationService;
    private final JobStore           jobStore;

    public DocumentProcessingService(FileStorageService f, GeminiService g,
                                     ValidationService v, JobStore j) {
        this.fileStorageService = f;
        this.geminiService      = g;
        this.validationService  = v;
        this.jobStore           = j;
    }

    // ── Phase 5: Submit async job — returns jobId immediately ─────
    public String submitJob(String fileId, String originalFileName) {
        DocumentJob job = newJob(fileId, originalFileName);
        jobStore.save(job);
        processAsync(job.getJobId());   // fire-and-forget
        log.info("Job [{}] queued for [{}]", job.getJobId(), originalFileName);
        return job.getJobId();
    }

    @Async("documentProcessingExecutor")
    public void processAsync(String jobId) {
        DocumentJob job = jobStore.get(jobId);
        if (job == null) { log.error("Job [{}] not found.", jobId); return; }
        try {
            runPipeline(job);
        } catch (Exception e) {
            log.error("Job [{}] failed: {}", jobId, e.getMessage(), e);
            job.setStatus(Status.FAILED);
            job.setErrorMessage(e.getMessage());
            job.addLog("FAILED: " + e.getMessage());
            job.setCompletedAt(Instant.now());
            jobStore.save(job);
        }
    }

    // ── Phase 7: Synchronous processing — returns full result ─────
    public DocumentJob processSynchronously(String fileId,
                                            String originalFileName) throws Exception {
        DocumentJob job = newJob(fileId, originalFileName);
        jobStore.save(job);
        runPipeline(job);
        return job;
    }

    // ── Pipeline: 6 logged steps ──────────────────────────────────
    private void runPipeline(DocumentJob job) throws Exception {
        job.setStatus(Status.PROCESSING);

        // Step 1 — Load file
        job.addLog("Step 1: Loading file from storage");
        byte[] bytes   = fileStorageService.loadBytes(job.getFileId());
        String mime    = fileStorageService.getContentType(job.getFileId());
        job.addLog("Step 1: Loaded " + bytes.length + " bytes, mimeType=" + mime);

        // Step 2 — Detect document type (Phase 6)
        job.addLog("Step 2: Detecting document type");
        String docType = geminiService.detectDocumentType(bytes, mime);
        job.addLog("Step 2: Document type = " + docType);

        // Step 3 — Select prompt template (Phase 6)
        job.addLog("Step 3: Selecting prompt for type=" + docType);
        String prompt = selectPrompt(docType);
        job.addLog("Step 3: Prompt selected");

        // Step 4 — Call Gemini (Phase 3)
        job.addLog("Step 4: Calling Gemini API");
        ExtractedData extracted = geminiService.extractWithPrompt(bytes, mime, prompt);
        extracted.setDocumentType(docType);
        job.addLog("Step 4: Extraction complete");

        // Step 5 — Validate (Phase 4)
        job.addLog("Step 5: Running validation");
        ValidationResult validation = validationService.validate(extracted);
        job.addLog("Step 5: Validation — valid=" + validation.isValid()
                + ", errors=" + validation.getErrors().size());

        // Step 6 — Finalise
        job.setResult(extracted);
        job.setValidationResult(validation);
        job.setStatus(Status.COMPLETED);
        job.setCompletedAt(Instant.now());
        job.addLog("Step 6: Pipeline complete");
        jobStore.save(job);

        log.info("Pipeline DONE — job={}", job.getJobId());
    }

    private DocumentJob newJob(String fileId, String fileName) {
        DocumentJob job = new DocumentJob();
        job.setJobId(UUID.randomUUID().toString());
        job.setFileId(fileId);
        job.setFileName(fileName);
        job.addLog("Job created — fileId=" + fileId);
        return job;
    }

    private String selectPrompt(String docType) {
        return switch (docType.toUpperCase()) {
            case "INSURANCE" -> PromptTemplates.INSURANCE;
            case "INVOICE"   -> PromptTemplates.INVOICE;
            case "MEDICAL"   -> PromptTemplates.MEDICAL;
            case "IDENTITY"  -> PromptTemplates.IDENTITY;
            default          -> PromptTemplates.BASE_EXTRACTION;
        };
    }
}