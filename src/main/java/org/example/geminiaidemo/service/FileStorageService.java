package org.example.geminiaidemo.service;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
        import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);

    @Value("${file.upload.dir:./uploads}")
    private String uploadDir;

    // fileId → absolute Path
    private final ConcurrentHashMap<String, Path> fileRegistry = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() throws IOException {
        Path dir = Paths.get(uploadDir);
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
            log.info("Created upload directory: {}", dir.toAbsolutePath());
        }
    }

    public String store(MultipartFile file) throws IOException {
        String fileId     = UUID.randomUUID().toString();
        String extension  = getExtension(file.getOriginalFilename());
        Path   targetPath = Paths.get(uploadDir).resolve(fileId + extension);

        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        fileRegistry.put(fileId, targetPath);

        log.info("Stored [{}] as [{}] ({} bytes)",
                file.getOriginalFilename(), targetPath.getFileName(), file.getSize());
        return fileId;
    }

    public byte[] loadBytes(String fileId) throws IOException {
        return Files.readAllBytes(getPath(fileId));
    }

    public Path getPath(String fileId) {
        Path path = fileRegistry.get(fileId);
        if (path == null) throw new IllegalArgumentException("File not found: " + fileId);
        return path;
    }

    public String getContentType(String fileId) {
        String name = getPath(fileId).getFileName().toString().toLowerCase();
        if (name.endsWith(".pdf"))  return "application/pdf";
        if (name.endsWith(".png"))  return "image/png";
        if (name.endsWith(".webp")) return "image/webp";
        return "image/jpeg";
    }

    public boolean exists(String fileId) { return fileRegistry.containsKey(fileId); }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) return "";
        return filename.substring(filename.lastIndexOf("."));
    }
}