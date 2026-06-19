package com.rebootchan.service;

import com.rebootchan.config.AppProperties;
import com.rebootchan.dto.MediaAttachment;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class UploadStorageService {

    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
        "image/jpeg",
        "image/png",
        "image/gif",
        "image/webp"
    );
    private static final Map<String, String> MIME_EXTENSIONS = Map.of(
        "image/jpeg", ".jpg",
        "image/png", ".png",
        "image/gif", ".gif",
        "image/webp", ".webp"
    );

    private final Path root;

    public UploadStorageService(AppProperties appProperties) {
        this.root = Path.of(appProperties.getUploadRoot()).toAbsolutePath().normalize();
    }

    public MediaAttachment store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return new MediaAttachment(null, null, null, null);
        }
        String mimeType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!ALLOWED_MIME_TYPES.contains(mimeType)) {
            throw new IllegalArgumentException("Only JPEG, PNG, GIF, and WebP images are allowed.");
        }
        try {
            byte[] bytes = file.getBytes();
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String sha256 = HexFormat.of().formatHex(digest.digest(bytes));
            LocalDate today = LocalDate.now();
            Path directory = root.resolve(Path.of(String.valueOf(today.getYear()), String.format("%02d", today.getMonthValue())));
            Files.createDirectories(directory);
            String extension = MIME_EXTENSIONS.get(mimeType);
            Path destination = directory.resolve(sha256 + extension);
            if (!Files.exists(destination)) {
                Files.write(destination, bytes);
            }
            String relativePath = root.relativize(destination).toString().replace('\\', '/');
            String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "image" + extension : file.getOriginalFilename());
            return new MediaAttachment(relativePath, originalName, mimeType, sha256);
        } catch (IOException e) {
            throw new IllegalStateException("Could not store uploaded image", e);
        } catch (Exception e) {
            throw new IllegalArgumentException("Could not inspect uploaded image.", e);
        }
    }

    public Path resolve(String relativePath) {
        return root.resolve(relativePath).normalize();
    }
}
