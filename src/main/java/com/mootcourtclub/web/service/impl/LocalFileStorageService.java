package com.mootcourtclub.web.service.impl;

import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.service.FileStorageService;
import com.mootcourtclub.web.util.CommonConstants;
import com.mootcourtclub.web.util.Validator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Slf4j
@Service
@ConditionalOnProperty(name = "app.storage.type", havingValue = "local", matchIfMissing = true)
public class LocalFileStorageService implements FileStorageService {

    private static final String UPLOADS_URL_PREFIX = "/uploads/";

    private final Path rootPath;
    private final String rootCanonicalPath;

    public LocalFileStorageService(
            @Value("${app.storage.local-dir:${user.home}/moot-court-uploads}") String localDir
    ) {
        try {
            this.rootPath = Paths.get(localDir).toAbsolutePath().normalize();
            Files.createDirectories(this.rootPath);
            this.rootCanonicalPath = this.rootPath.toFile().getCanonicalPath();
        } catch (IOException ex) {
            throw new AppException(CommonConstants.DE_FILE_STORAGE_ERROR, HttpStatus.INTERNAL_SERVER_ERROR, ex);
        }
    }

    @Override
    public String upload(MultipartFile file, String subFolder) {
        Validator.validateImageFile(file);
        String safeSubFolder = StoragePathHelper.normalizeSubFolder(subFolder);
        String extension = StoragePathHelper.extractExtension(file.getOriginalFilename());
        String generatedFilename = UUID.randomUUID() + "." + extension;

        try {
            Path targetDir = rootPath.resolve(safeSubFolder).normalize();
            Path targetFile = targetDir.resolve(generatedFilename).normalize();
            ensureInsideRootDirectory(targetFile);

            Files.createDirectories(targetDir);
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetFile, StandardCopyOption.REPLACE_EXISTING);
            }
            return UPLOADS_URL_PREFIX + safeSubFolder + "/" + generatedFilename;
        } catch (AppException ex) {
            throw ex;
        } catch (IOException ex) {
            throw new AppException(CommonConstants.DE_FILE_STORAGE_ERROR, HttpStatus.INTERNAL_SERVER_ERROR, ex);
        }
    }

    @Override
    public void delete(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            return;
        }
        String trimmed = filePath.trim();
        StoragePathHelper.rejectTraversalOrControlChars(trimmed);

        if (!trimmed.startsWith(UPLOADS_URL_PREFIX)) {
            log.warn("Skip local file delete for non-local path: {}", trimmed);
            return;
        }

        String relativePath = trimmed.substring(UPLOADS_URL_PREFIX.length());
        if (relativePath.isEmpty()) {
            throw new AppException(CommonConstants.E_FILE_PATH_TRAVERSAL, HttpStatus.BAD_REQUEST);
        }

        try {
            Path targetFile = rootPath.resolve(relativePath).normalize();
            ensureInsideRootDirectory(targetFile);

            if (!Files.exists(targetFile) || Files.isDirectory(targetFile)) {
                log.warn("Local file not found for delete, skipping: {}", trimmed);
                return;
            }
            Files.delete(targetFile);
        } catch (AppException ex) {
            throw ex;
        } catch (IOException ex) {
            throw new AppException(CommonConstants.DE_FILE_STORAGE_ERROR, HttpStatus.INTERNAL_SERVER_ERROR, ex);
        }
    }

    private void ensureInsideRootDirectory(Path targetFile) throws IOException {
        String targetCanonical = targetFile.toFile().getCanonicalPath();
        String expectedPrefix = rootCanonicalPath.endsWith(File.separator)
                ? rootCanonicalPath
                : rootCanonicalPath + File.separator;
        if (!targetCanonical.startsWith(expectedPrefix)) {
            throw new AppException(CommonConstants.E_FILE_PATH_TRAVERSAL, HttpStatus.BAD_REQUEST);
        }
    }
}
