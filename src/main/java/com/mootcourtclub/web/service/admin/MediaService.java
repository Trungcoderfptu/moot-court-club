package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.MediaFileResponse;
import com.mootcourtclub.web.entity.AdminUser;
import com.mootcourtclub.web.entity.MediaFile;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.AdminUserRepository;
import com.mootcourtclub.web.repository.MediaFileRepository;
import com.mootcourtclub.web.service.FileStorageService;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.PageIndexUtil;
import com.mootcourtclub.web.util.CommonConstants;
import com.mootcourtclub.web.util.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class MediaService {

    private static final int MAX_DISPLAY_FILENAME_LENGTH = 255;

    private final FileStorageService fileStorageService;
    private final MediaFileRepository mediaFileRepository;
    private final AdminUserRepository adminUserRepository;

    @Transactional(readOnly = true)
    public Page<MediaFileResponse> getMediaPage(int page, int size) {
        int safeSize = (size <= 0)
                ? AdminConstants.MEDIA_PAGE_SIZE
                : Math.min(size, AdminConstants.MAX_ADMIN_PAGE_SIZE);
        int safePage = PageIndexUtil.toQueryIndex(page, safeSize);

        return mediaFileRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(safePage, safeSize))
                .map(this::toResponse);
    }

    @Transactional
    public MediaFileResponse uploadMedia(MultipartFile file, String subFolder, String uploaderUsername) {
        Validator.validateImageFile(file);

        AdminUser uploader = adminUserRepository.findByUsername(uploaderUsername)
                .orElseThrow(() -> new AppException(CommonConstants.E_ACCESS_DENIED, HttpStatus.FORBIDDEN));

        String storedPath = fileStorageService.upload(file, subFolder);

        try {
            MediaFile entity = MediaFile.builder()
                    .fileName(sanitizeDisplayFileName(file.getOriginalFilename()))
                    .filePath(storedPath)
                    .mimeType(normalizeMimeType(file.getContentType()))
                    .fileSize(file.getSize())
                    .uploadedBy(uploader)
                    .build();

            MediaFile saved = mediaFileRepository.save(entity);
            return toResponse(saved);
        } catch (RuntimeException ex) {
            cleanupUploadedFileSafely(storedPath);
            throw ex;
        }
    }

    @Transactional
    public void deleteMedia(Integer id) {
        if (id == null) {
            throw new AppException(AdminConstants.E_MEDIA_NOT_FOUND, HttpStatus.NOT_FOUND);
        }

        MediaFile mediaFile = mediaFileRepository.findById(id)
                .orElseThrow(() -> new AppException(AdminConstants.E_MEDIA_NOT_FOUND, HttpStatus.NOT_FOUND));

        String filePath = mediaFile.getFilePath();
        mediaFileRepository.delete(mediaFile);
        mediaFileRepository.flush();

        fileStorageService.delete(filePath);
    }

    private void cleanupUploadedFileSafely(String storedPath) {
        try {
            fileStorageService.delete(storedPath);
        } catch (RuntimeException cleanupEx) {
            log.warn("Failed to cleanup uploaded file after DB error, path={}", storedPath, cleanupEx);
        }
    }

    private String sanitizeDisplayFileName(String originalFilename) {
        String name = originalFilename != null ? originalFilename.trim() : "image";
        if (name.length() > MAX_DISPLAY_FILENAME_LENGTH) {
            return name.substring(0, MAX_DISPLAY_FILENAME_LENGTH);
        }
        return name;
    }

    private String normalizeMimeType(String contentType) {
        if (contentType == null) {
            return "";
        }
        int semicolon = contentType.indexOf(';');
        String base = semicolon >= 0 ? contentType.substring(0, semicolon) : contentType;
        return base.trim().toLowerCase(Locale.ROOT);
    }

    private MediaFileResponse toResponse(MediaFile mediaFile) {
        String uploaderUsername = mediaFile.getUploadedBy() != null
                ? mediaFile.getUploadedBy().getUsername()
                : "";
        return MediaFileResponse.builder()
                .id(mediaFile.getId())
                .fileName(mediaFile.getFileName())
                .filePath(mediaFile.getFilePath())
                .mimeType(mediaFile.getMimeType())
                .fileSize(mediaFile.getFileSize())
                .uploadedByUsername(uploaderUsername)
                .createdAt(mediaFile.getCreatedAt())
                .build();
    }
}
