package com.msdairy.service;

import com.msdairy.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {
    private final Path root;
    private static final Set<String> ALLOWED = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");

    public FileStorageService(@Value("${app.upload.dir:uploads}") String dir) {
        this.root = Paths.get(dir).toAbsolutePath().normalize();
        try { Files.createDirectories(root); } catch (IOException e) { throw new RuntimeException(e); }
    }

    public String store(MultipartFile file, String subDir) {
        if (file == null || file.isEmpty()) throw new ApiException("Empty file");
        if (!ALLOWED.contains(file.getContentType())) throw new ApiException("Unsupported file type");
        if (file.getSize() > 10 * 1024 * 1024) throw new ApiException("File too large (max 10MB)");
        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) ext = original.substring(original.lastIndexOf("."));
        String name = UUID.randomUUID() + ext;
        Path dir = root.resolve(subDir);
        try {
            Files.createDirectories(dir);
            Path target = dir.resolve(name);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + subDir + "/" + name;
        } catch (IOException e) {
            throw new ApiException("Failed to store file");
        }
    }
}
