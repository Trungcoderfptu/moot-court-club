package com.mootcourtclub.web.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.util.CommonConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CloudinaryStorageServiceTest {

    @Mock
    private Cloudinary cloudinary;

    @Mock
    private Uploader uploader;

    private CloudinaryStorageService storageService;

    @BeforeEach
    void setUp() {
        lenient().when(cloudinary.uploader()).thenReturn(uploader);
        storageService = new CloudinaryStorageService(cloudinary);
    }

    @Test
    void upload_shouldReturnSecureUrlFromCloudinary() throws Exception {
        byte[] pngBytes = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x01};
        MockMultipartFile file = new MockMultipartFile("file", "photo.png", "image/png", pngBytes);

        when(uploader.upload(any(byte[].class), anyMap()))
                .thenReturn(Map.of("secure_url", "https://res.cloudinary.com/demo/image/upload/v1/moot-court-club/articles/uuid.png"));

        String url = storageService.upload(file, "articles");

        assertEquals("https://res.cloudinary.com/demo/image/upload/v1/moot-court-club/articles/uuid.png", url);
        verify(uploader).upload(any(byte[].class), anyMap());
    }

    @Test
    void delete_shouldExtractPublicIdAndIgnorePlaceholders() throws Exception {
        storageService.delete("https://res.cloudinary.com/demo/image/upload/v1700000000/moot-court-club/articles/abc-123.png");
        verify(uploader).destroy(eq("moot-court-club/articles/abc-123"), anyMap());

        storageService.delete("/images/placeholders/article-1.svg");
        verify(uploader, never()).destroy(eq("/images/placeholders/article-1.svg"), anyMap());

        AppException ex = assertThrows(
                AppException.class,
                () -> storageService.delete("https://res.cloudinary.com/demo/image/upload/../evil.png")
        );
        assertEquals(CommonConstants.E_FILE_PATH_TRAVERSAL, ex.getErrorCode());
    }
}
