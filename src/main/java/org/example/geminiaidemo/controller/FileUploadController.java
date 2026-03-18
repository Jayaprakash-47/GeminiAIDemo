package org.example.geminiaidemo.controller;

import org.example.geminiaidemo.model.UploadResponse;
import org.example.geminiaidemo.service.FileStorageService;
import org.example.geminiaidemo.util.FileValidator;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
        import org.springframework.web.multipart.MultipartFile;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class FileUploadController {

    private final FileStorageService fileStorageService;
    private final FileValidator      fileValidator;

    public FileUploadController(FileStorageService f, FileValidator v) {
        this.fileStorageService = f;
        this.fileValidator = v;
    }

    // POST /api/upload
    @PostMapping("/upload")
    public ResponseEntity<UploadResponse> upload(
            @RequestParam("file") MultipartFile file) throws Exception {
        fileValidator.validate(file);
        String fileId = fileStorageService.store(file);
        return ResponseEntity.ok(new UploadResponse(
                fileId, file.getOriginalFilename(), file.getContentType(), file.getSize()));
    }

    // POST /api/upload/batch
    @PostMapping("/upload/batch")
    public ResponseEntity<List<UploadResponse>> uploadBatch(
            @RequestParam("files") List<MultipartFile> files) throws Exception {
        fileValidator.validateBatch(files);
        List<UploadResponse> responses = new ArrayList<>();
        for (MultipartFile f : files) {
            String fileId = fileStorageService.store(f);
            responses.add(new UploadResponse(
                    fileId, f.getOriginalFilename(), f.getContentType(), f.getSize()));
        }
        return ResponseEntity.ok(responses);
    }

    // GET /api/upload/{fileId}/exists
    @GetMapping("/upload/{fileId}/exists")
    public ResponseEntity<Map<String, Object>> checkExists(@PathVariable String fileId) {
        return ResponseEntity.ok(Map.of(
                "fileId", fileId, "exists", fileStorageService.exists(fileId)));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleValidation(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}