package com.innowise.marketplace.service;

import com.innowise.marketplace.exception.InvalidPhotoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PhotoStorageTest {

    @TempDir
    private Path tempDir;

    @Test
    void saveStoresImageUnderRandomNameInsideUploadDir() throws IOException {
        PhotoStorage storage = new PhotoStorage(tempDir.toString());
        MockMultipartFile file = new MockMultipartFile(
                "photos", "../../evil.jpg", "image/jpeg", new byte[]{1, 2, 3});

        String fileName = storage.save(file);

        assertThat(fileName).endsWith(".jpg").doesNotContain("evil").doesNotContain("..");
        assertThat(tempDir.resolve(fileName)).exists();
    }

    @Test
    void saveRejectsNonImage() throws IOException {
        PhotoStorage storage = new PhotoStorage(tempDir.toString());
        MockMultipartFile file = new MockMultipartFile(
                "photos", "doc.pdf", "application/pdf", new byte[]{1});

        assertThatThrownBy(() -> storage.save(file)).isInstanceOf(InvalidPhotoException.class);
        assertThat(tempDir).isEmptyDirectory();
    }

    @Test
    void deleteRemovesFile() throws IOException {
        PhotoStorage storage = new PhotoStorage(tempDir.toString());
        String fileName = storage.save(new MockMultipartFile(
                "photos", "a.png", "image/png", new byte[]{1}));

        storage.delete(fileName);

        assertThat(tempDir.resolve(fileName)).doesNotExist();
    }

    @Test
    void saveRejectsTooLargeFile() throws IOException {
        PhotoStorage storage = new PhotoStorage(tempDir.toString());
        byte[] content = new byte[(int) PhotoStorage.MAX_SIZE_BYTES + 1];
        MockMultipartFile file = new MockMultipartFile("photos", "big.jpg", "image/jpeg", content);

        assertThatThrownBy(() -> storage.save(file)).isInstanceOf(InvalidPhotoException.class);
        assertThat(tempDir).isEmptyDirectory();
    }
}