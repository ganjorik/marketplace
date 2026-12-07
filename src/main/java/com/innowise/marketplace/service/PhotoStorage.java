package com.innowise.marketplace.service;

import com.innowise.marketplace.exception.InvalidPhotoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

@Component
public class PhotoStorage {

    public static final long MAX_SIZE_BYTES = 10L * 1024 * 1024;   // 10 МБ

    private static final Logger log = LoggerFactory.getLogger(PhotoStorage.class);

    private static final Map<String, String> EXTENSIONS = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp");

    private final Path uploadDir;

    public PhotoStorage(@Value("${app.upload-dir}") String uploadDir) throws IOException {
        this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(this.uploadDir);
    }

    public String save(MultipartFile file) {
        String contentType = file.getContentType();
        String extension = contentType == null ? null : EXTENSIONS.get(contentType);
        if (extension == null) {
            throw new InvalidPhotoException(
                    "Файл «" + file.getOriginalFilename() + "» — не JPEG, PNG или WEBP");
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new InvalidPhotoException(
                    "Файл «" + file.getOriginalFilename() + "» больше 10 МБ");
        }
        String fileName = UUID.randomUUID() + extension;
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, uploadDir.resolve(fileName));
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось сохранить фото " + fileName, e);
        }
        return fileName;
    }

    public void delete(String fileName) {
        try {
            Files.deleteIfExists(uploadDir.resolve(fileName));
        } catch (IOException e) {
            log.warn("Не удалось удалить фото {}", fileName, e);
        }
    }
}