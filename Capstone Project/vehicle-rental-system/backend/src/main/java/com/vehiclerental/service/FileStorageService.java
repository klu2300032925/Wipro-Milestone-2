package com.vehiclerental.service;

import com.vehiclerental.exception.BadRequestException;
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

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp"
    );

    private final Path uploadRoot;

    public FileStorageService(@Value("${app.upload.dir:./uploads/vehicles}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadRoot);
        } catch (IOException ex) {
            throw new RuntimeException("Could not initialize upload directory", ex);
        }
    }

    public String storeVehicleImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please select an image file to upload.");
        }
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase();
        if (!ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new BadRequestException("Only JPG, PNG, and WEBP image files are allowed.");
        }
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        int dotIdx = original.lastIndexOf('.');
        String ext = dotIdx >= 0 ? original.substring(dotIdx + 1).toLowerCase() : "";
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new BadRequestException("Invalid file extension. Allowed: .jpg, .jpeg, .png, .webp");
        }
        String filename = "veh-" + UUID.randomUUID() + "." + ext;
        Path target = this.uploadRoot.resolve(filename).normalize();
        if (!target.startsWith(this.uploadRoot)) {
            throw new BadRequestException("Invalid upload path.");
        }
        try {
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/vehicles/" + filename;
        } catch (IOException ex) {
            throw new RuntimeException("Failed to save uploaded image.", ex);
        }
    }
}
