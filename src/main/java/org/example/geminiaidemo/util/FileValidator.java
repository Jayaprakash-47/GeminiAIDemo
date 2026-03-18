package org.example.geminiaidemo.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import java.util.Arrays;
import java.util.List;

@Component
public class FileValidator {

    @Value("${file.upload.max-size-mb:10}")
    private long maxSizeMb;

    @Value("${file.upload.allowed-types:application/pdf,image/jpeg,image/png,image/webp}")
    private String allowedTypesConfig;

    public void validate(MultipartFile file) {
        if (file == null || file.isEmpty())
            throw new IllegalArgumentException("File must not be empty.");

        long maxBytes = maxSizeMb * 1024 * 1024;
        if (file.getSize() > maxBytes)
            throw new IllegalArgumentException(
                    String.format("File size %.2f MB exceeds maximum of %d MB.",
                            file.getSize() / (1024.0 * 1024.0), maxSizeMb));

        List<String> allowed = Arrays.asList(allowedTypesConfig.split(","));
        String contentType   = file.getContentType();
        if (contentType == null || !allowed.contains(contentType.trim()))
            throw new IllegalArgumentException(
                    "Unsupported file type: " + contentType + ". Allowed: " + allowedTypesConfig);
    }

    public void validateBatch(List<MultipartFile> files) {
        if (files == null || files.isEmpty())
            throw new IllegalArgumentException("No files provided.");
        files.forEach(this::validate);
    }
}