package org.example.geminiaidemo.controller;

import org.example.geminiaidemo.service.JobStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
        import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    private final JobStore jobStore;

    @Value("${gemini.api.model:gemini-1.5-flash}") private String model;
    @Value("${gemini.api.key:NOT_SET}")            private String apiKey;

    public HealthController(JobStore jobStore) { this.jobStore = jobStore; }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        boolean configured = apiKey != null && !apiKey.isBlank()
                && !apiKey.equals("YOUR_GEMINI_API_KEY_HERE")
                && !apiKey.equals("NOT_SET");

        return ResponseEntity.ok(Map.of(
                "status",           "UP",
                "timestamp",        Instant.now().toString(),
                "geminiModel",      model,
                "apiKeyStatus",     configured ? "CONFIGURED" : "NOT_CONFIGURED",
                "totalJobsInStore", jobStore.size()
        ));
    }
}