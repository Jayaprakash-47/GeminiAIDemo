package org.example.geminiaidemo.service;


import org.example.geminiaidemo.model.ExtractedData;
import org.example.geminiaidemo.model.ValidationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class ValidationService {

    private static final Logger log = LoggerFactory.getLogger(ValidationService.class);

    private static final List<DateTimeFormatter> DATE_FORMATS = List.of(
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("MM/dd/yyyy"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("d MMMM yyyy"),
            DateTimeFormatter.ofPattern("MMMM d, yyyy")
    );

    private static final Pattern NUMERIC = Pattern.compile("-?\\d+(\\.\\d+)?");

    public ValidationResult validate(ExtractedData data) {
        ValidationResult result = new ValidationResult();

        if (data == null) {
            result.addError("Extracted data is null.");
            return result;
        }

        // Required fields
        if (isBlank(data.getName()))         result.addError("Required field 'name' is missing.");
        if (isBlank(data.getPolicyNumber())) result.addError("Required field 'policyNumber' is missing.");
        if (isBlank(data.getDate()))         result.addError("Required field 'date' is missing.");

        // Date format validation
        if (!isBlank(data.getDate()) && !isValidDate(data.getDate()))
            result.addError("'date' has unrecognised format: '" + data.getDate() + "'.");

        if (!isBlank(data.getExpiryDate()) && !isValidDate(data.getExpiryDate()))
            result.addWarning("'expiryDate' has unrecognised format: '" + data.getExpiryDate() + "'.");

        // Numeric validation
        if (!isBlank(data.getTotalAmount())) {
            String amt = data.getTotalAmount().replaceAll("[^\\d.-]", "");
            if (!NUMERIC.matcher(amt).matches())
                result.addError("'totalAmount' is not a valid number: '" + data.getTotalAmount() + "'.");
        }

        // Short policy number warning
        if (!isBlank(data.getPolicyNumber()) && data.getPolicyNumber().length() < 3)
            result.addWarning("'policyNumber' seems unusually short.");

        // Compute confidence score (Phase 4 bonus)
        if (data.getConfidenceScore() == null)
            data.setConfidenceScore(computeConfidence(data, result));

        if (data.getConfidenceScore() < 0.6)
            result.addWarning("Low confidence score (" + data.getConfidenceScore()
                    + "). Manual review recommended.");

        log.debug("Validation — valid={}, errors={}, warnings={}",
                result.isValid(), result.getErrors().size(), result.getWarnings().size());

        return result;
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank() || s.equalsIgnoreCase("null");
    }

    private boolean isValidDate(String dateStr) {
        for (DateTimeFormatter fmt : DATE_FORMATS) {
            try { LocalDate.parse(dateStr.trim(), fmt); return true; }
            catch (DateTimeParseException ignored) {}
        }
        return false;
    }

    // Confidence = weighted field completeness minus error penalty
    private double computeConfidence(ExtractedData d, ValidationResult r) {
        double score = 0.0;
        if (!isBlank(d.getName()))         score += 0.30;
        if (!isBlank(d.getPolicyNumber())) score += 0.30;
        if (!isBlank(d.getDate()))         score += 0.20;
        if (!isBlank(d.getIssuerName()))   score += 0.05;
        if (!isBlank(d.getAddress()))      score += 0.05;
        if (!isBlank(d.getTotalAmount()))  score += 0.05;
        if (!isBlank(d.getExpiryDate()))   score += 0.05;
        score -= r.getErrors().size() * 0.10;
        return Math.max(0.0, Math.min(1.0, score));
    }
}