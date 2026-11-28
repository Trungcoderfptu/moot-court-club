package com.mootcourtclub.web.service.impl;

import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.util.CommonConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocalFileStorageServiceTest {

    @TempDir
    Path tempDir;

    private LocalFileStorageService storageService;

    @BeforeEach
    void setUp() {
        storageService = new LocalFileStorageService(tempDir.toString());
    }

    private MockMultipartFile validPngFile() {
        byte[] pngBytes = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x01, 0x02};
        return new MockMultipartFile("file", "original-name.png", "image/png", pngBytes);
    }

    @Test
    void upload_shouldStoreFileWithUuidAndReturnUploadsPath() {
        String storedPath = storageService.upload(validPngFile(), "Articles");
        assertTrue(storedPath.startsWith("/uploads/articles/"));
        assertTrue(storedPath.endsWith(".png"));
        assertFalse(storedPath.contains("original-name"));

        String filename = storedPath.substring("/uploads/articles/".length());
        Path savedFile = tempDir.resolve("articles").resolve(filename);
        assertTrue(Files.exists(savedFile));

        String defaultFolderPath = storageService.upload(validPngFile(), "  ");
        assertTrue(defaultFolderPath.startsWith("/uploads/general/"));
    }

    @Test
    void upload_shouldRejectInvalidSubFolderTraversal() {
        AppException parentEx = assertThrows(
                AppException.class,
                () -> storageService.upload(validPngFile(), "../outside")
        );
        assertEquals(CommonConstants.E_FILE_PATH_TRAVERSAL, parentEx.getErrorCode());

        AppException slashEx = assertThrows(
                AppException.class,
                () -> storageService.upload(validPngFile(), "articles/nested")
        );
        assertEquals(CommonConstants.E_FILE_PATH_TRAVERSAL, slashEx.getErrorCode());
    }

    @Test
    void delete_shouldRemoveExistingFileAndRejectTraversal() {
        String storedPath = storageService.upload(validPngFile(), "media");
        Path savedFile = tempDir.resolve(storedPath.substring("/uploads/".length()));
        assertTrue(Files.exists(savedFile));

        storageService.delete(storedPath);
        assertFalse(Files.exists(savedFile));

        AppException traversalEx = assertThrows(
                AppException.class,
                () -> storageService.delete("/uploads/../secret.png")
        );
        assertEquals(CommonConstants.E_FILE_PATH_TRAVERSAL, traversalEx.getErrorCode());

        AppException controlCharEx = assertThrows(
                AppException.class,
                () -> storageService.delete("/uploads/media/bad\u0000.png")
        );
        assertEquals(CommonConstants.E_FILE_PATH_TRAVERSAL, controlCharEx.getErrorCode());
    }

    @Test
    void delete_shouldSkipGracefullyForPlaceholdersExternalUrlsAndMissingFiles() {
        assertDoesNotThrow(() -> storageService.delete("/images/placeholders/article-1.svg"));
        assertDoesNotThrow(() -> storageService.delete("https://res.cloudinary.com/demo/image/upload/v1/sample.jpg"));
        assertDoesNotThrow(() -> storageService.delete("/uploads/media/non-existent.png"));
        assertDoesNotThrow(() -> storageService.delete(null));
    }
}
