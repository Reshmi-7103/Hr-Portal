
package com.hrportal.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class HrProfilePhotoService {

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of(".jpg", ".jpeg", ".png");

    private final Path storageDirectory;

    public HrProfilePhotoService(
            @Value("${app.profile-photo.storage-path}")
            String storagePath) {

        this.storageDirectory = Paths.get(storagePath)
                .toAbsolutePath()
                .normalize();
    }

    public String uploadProfilePhoto(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select a profile photo."
            );
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "Profile photo must not exceed 5 MB."
            );
        }

        String originalFilename =
                StringUtils.cleanPath(file.getOriginalFilename() == null
                        ? ""
                        : file.getOriginalFilename());

        String extension = getExtension(originalFilename);

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException(
                    "Only JPG, JPEG and PNG images are allowed."
            );
        }

        try {
            String contentType = file.getContentType();

            if (!Set.of("image/jpeg", "image/png")
                    .contains(contentType)) {
                throw new IllegalArgumentException(
                        "Invalid image file type."
                );
            }

            Files.createDirectories(storageDirectory);

            String filename =
                    UUID.randomUUID().toString() + extension;

            Path destination = storageDirectory
                    .resolve(filename)
                    .normalize();

            if (!destination.startsWith(storageDirectory)) {
                throw new IllegalArgumentException(
                        "Invalid file path."
                );
            }

            Files.copy(
                    file.getInputStream(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

            return filename;

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to upload profile photo.",
                    exception
            );
        }
    }

    public Path getProfilePhotoPath(String filename) {

        if (filename == null || filename.isBlank()
                || !filename.matches(
                        "[a-fA-F0-9-]+\\.(jpg|jpeg|png)")) {
            throw new IllegalArgumentException(
                    "Invalid profile photo name."
            );
        }

        Path photoPath = storageDirectory
                .resolve(filename)
                .normalize();

        if (!photoPath.startsWith(storageDirectory)
                || !Files.isRegularFile(photoPath)) {
            throw new IllegalArgumentException(
                    "Profile photo not found."
            );
        }

        return photoPath;
    }

    private String getExtension(String filename) {

        int dotIndex = filename.lastIndexOf('.');

        if (dotIndex < 0) {
            return "";
        }

        return filename.substring(dotIndex).toLowerCase();
    }
}
