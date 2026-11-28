package com.mootcourtclub.web.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.service.FileStorageService;
import com.mootcourtclub.web.util.CommonConstants;
import com.mootcourtclub.web.util.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.storage.type", havingValue = "cloudinary")
public class CloudinaryStorageService implements FileStorageService {

    private static final String ROOT_FOLDER = "moot-court-club";
    private static final String CLOUDINARY_HOST = "res.cloudinary.com";
    private static final String UPLOAD_MARKER = "/upload/";

    private final Cloudinary cloudinary;

    @Override
    public String upload(MultipartFile file, String subFolder) {
        Validator.validateImageFile(file);
        String safeSubFolder = StoragePathHelper.normalizeSubFolder(subFolder);
        String publicId = UUID.randomUUID().toString();
        String folder = ROOT_FOLDER + "/" + safeSubFolder;

        try {
            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", folder,
                            "public_id", publicId,
                            "resource_type", "image",
                            "overwrite", false
                    )
            );
            Object secureUrl = result.get("secure_url");
            if (secureUrl == null || secureUrl.toString().isBlank()) {
                throw new AppException(CommonConstants.DE_FILE_STORAGE_ERROR, HttpStatus.INTERNAL_SERVER_ERROR);
            }
            return secureUrl.toString();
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

        String publicId = extractCloudinaryPublicId(trimmed);
        if (publicId == null) {
            log.warn("Skip Cloudinary delete for non-Cloudinary path: {}", trimmed);
            return;
        }

        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.asMap("resource_type", "image"));
        } catch (IOException ex) {
            throw new AppException(CommonConstants.DE_FILE_STORAGE_ERROR, HttpStatus.INTERNAL_SERVER_ERROR, ex);
        }
    }

    private String extractCloudinaryPublicId(String fileUrl) {
        try {
            URI uri = URI.create(fileUrl);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || !CLOUDINARY_HOST.equalsIgnoreCase(uri.getHost())) {
                return null;
            }
            String path = uri.getPath();
            if (path == null) {
                return null;
            }
            int uploadIdx = path.indexOf(UPLOAD_MARKER);
            if (uploadIdx < 0) {
                return null;
            }
            String afterUpload = path.substring(uploadIdx + UPLOAD_MARKER.length());
            if (afterUpload.matches("^v\\d+/.*")) {
                int slashIdx = afterUpload.indexOf('/');
                afterUpload = afterUpload.substring(slashIdx + 1);
            }
            int dotIdx = afterUpload.lastIndexOf('.');
            return dotIdx > 0 ? afterUpload.substring(0, dotIdx) : afterUpload;
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
