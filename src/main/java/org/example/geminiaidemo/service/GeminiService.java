package org.example.geminiaidemo.service;

import org.example.geminiaidemo.model.ExtractedData;
import org.example.geminiaidemo.util.PromptTemplates;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.*;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Service
public class GeminiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiService.class);

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String geminiUrl;   // ✅ matches YAML exactly — no model field needed

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient   httpClient   = HttpClient.newHttpClient();

    // Phase 3 — base extraction
    public ExtractedData extractData(byte[] fileBytes, String mimeType) throws Exception {
        return callGemini(fileBytes, mimeType, PromptTemplates.BASE_EXTRACTION);
    }

    // Phase 6 — detect document type
    public String detectDocumentType(byte[] fileBytes, String mimeType) throws Exception {
        String raw = callGeminiRaw(fileBytes, mimeType, PromptTemplates.DETECT_TYPE);
        JsonNode n = objectMapper.readTree(stripMarkdown(raw));
        return n.path("documentType").asText("UNKNOWN");
    }

    // Phase 6 — extract with a specific prompt
    public ExtractedData extractWithPrompt(byte[] fileBytes, String mimeType,
                                           String prompt) throws Exception {
        return callGemini(fileBytes, mimeType, prompt);
    }

    // ── Private helpers ───────────────────────────────────────────

    private ExtractedData callGemini(byte[] fileBytes, String mimeType,
                                     String prompt) throws Exception {
        String raw    = callGeminiRaw(fileBytes, mimeType, prompt);
        ExtractedData d = parseExtractedData(stripMarkdown(raw));
        d.setRawGeminiResponse(raw);
        return d;
    }

    private String callGeminiRaw(byte[] fileBytes, String mimeType,
                                 String prompt) throws Exception {

        // ✅ geminiUrl already contains full path — just append the key
        String url     = geminiUrl + "?key=" + apiKey;
        String b64Data = Base64.getEncoder().encodeToString(fileBytes);

        String requestBody = """
            {
              "contents": [{
                "parts": [
                  { "inline_data": { "mime_type": "%s", "data": "%s" } },
                  { "text": %s }
                ]
              }],
              "generationConfig": { "temperature": 0.1, "maxOutputTokens": 1024 }
            }
            """.formatted(mimeType, b64Data, objectMapper.writeValueAsString(prompt));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        log.debug("Calling Gemini: {}", geminiUrl);

        HttpResponse<String> response = httpClient.send(request,
                HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 429)
            throw new RuntimeException("Gemini quota exceeded (429). Wait and retry.");

        if (response.statusCode() != 200)
            throw new RuntimeException("Gemini API error "
                    + response.statusCode() + ": " + response.body());

        // Navigate: candidates[0].content.parts[0].text
        JsonNode root = objectMapper.readTree(response.body());
        String text = root.path("candidates").get(0)
                .path("content").path("parts").get(0)
                .path("text").asText();

        log.debug("Gemini response: {}", text);
        return text;
    }

    private ExtractedData parseExtractedData(String json) throws Exception {
        JsonNode node = objectMapper.readTree(json);
        ExtractedData d = new ExtractedData();
        d.setName(        nodeText(node, "name"));
        d.setPolicyNumber(nodeText(node, "policyNumber"));
        d.setDate(        nodeText(node, "date"));
        d.setIssuerName(  nodeText(node, "issuerName"));
        d.setAddress(     nodeText(node, "address"));
        d.setTotalAmount( nodeText(node, "totalAmount"));
        d.setExpiryDate(  nodeText(node, "expiryDate"));

        JsonNode items = node.path("lineItems");
        if (items.isArray()) {
            List<String> list = new ArrayList<>();
            items.forEach(i -> list.add(i.asText()));
            d.setLineItems(list);
        }
        return d;
    }

    private String nodeText(JsonNode node, String field) {
        JsonNode n = node.path(field);
        return (n.isNull() || n.isMissingNode()) ? null : n.asText();
    }

    private String stripMarkdown(String raw) {
        if (raw == null) return "{}";
        String s = raw.trim();
        if (s.startsWith("```")) {
            s = s.replaceFirst("^```[a-zA-Z]*\\n?", "").replaceFirst("```$", "").trim();
        }
        return s;
    }
}