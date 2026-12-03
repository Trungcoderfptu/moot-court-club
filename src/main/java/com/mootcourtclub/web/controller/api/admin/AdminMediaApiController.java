package com.mootcourtclub.web.controller.api.admin;

import com.mootcourtclub.web.dto.admin.AdminActionResponse;
import com.mootcourtclub.web.dto.admin.AdminPageResponse;
import com.mootcourtclub.web.dto.admin.MediaFileResponse;
import com.mootcourtclub.web.service.admin.MediaService;
import com.mootcourtclub.web.util.PageIndexUtil;
import com.mootcourtclub.web.util.AdminConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.OptionalInt;
import java.util.Locale;

@RestController
@RequestMapping("/api/admin/media")
@RequiredArgsConstructor
public class AdminMediaApiController {

    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("vi-VN");

    private final MediaService mediaService;
    private final MessageSource messageSource;

    @GetMapping
    public ResponseEntity<AdminPageResponse<MediaFileResponse>> listMedia(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        Page<MediaFileResponse> mediaPage = mediaService.getMediaPage(page, size);
        // API trả JSON nên không chuyển hướng: quá trang cuối thì lấy luôn trang cuối (số âm Service đã đưa về 0)
        OptionalInt validPage = PageIndexUtil.redirectIndex(page, mediaPage.getTotalPages());
        if (page > 0 && validPage.isPresent()) {
            mediaPage = mediaService.getMediaPage(validPage.getAsInt(), size);
        }
        return ResponseEntity.ok(AdminPageResponse.from(mediaPage));
    }

    @PostMapping("/upload")
    public ResponseEntity<MediaFileResponse> uploadMedia(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "subFolder", defaultValue = "articles") String subFolder,
            Authentication authentication
    ) {
        MediaFileResponse created = mediaService.uploadMedia(file, subFolder, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<AdminActionResponse> deleteMedia(@PathVariable Integer id) {
        mediaService.deleteMedia(id);
        String message = messageSource.getMessage(
                AdminConstants.S_MEDIA_DELETED,
                null,
                AdminConstants.S_MEDIA_DELETED,
                DEFAULT_LOCALE
        );
        return ResponseEntity.ok(new AdminActionResponse(AdminConstants.S_MEDIA_DELETED, message));
    }
}
