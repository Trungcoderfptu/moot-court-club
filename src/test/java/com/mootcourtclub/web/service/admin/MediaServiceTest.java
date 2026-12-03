package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.MediaFileResponse;
import com.mootcourtclub.web.entity.AdminUser;
import com.mootcourtclub.web.entity.MediaFile;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.AdminUserRepository;
import com.mootcourtclub.web.repository.MediaFileRepository;
import com.mootcourtclub.web.service.FileStorageService;
import com.mootcourtclub.web.util.AdminConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockMultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MediaServiceTest {

    @Mock
    private FileStorageService fileStorageService;

    @Mock
    private MediaFileRepository mediaFileRepository;

    @Mock
    private AdminUserRepository adminUserRepository;

    @InjectMocks
    private MediaService mediaService;

    private AdminUser adminUser;

    @BeforeEach
    void setUp() {
        adminUser = AdminUser.builder()
                .id(1)
                .username("admin")
                .email("admin@mootcourtclub.edu.vn")
                .passwordHash("hash")
                .fullName("Admin")
                .isActive(true)
                .build();
    }

    private MockMultipartFile validPngFile() {
        byte[] pngBytes = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x01};
        return new MockMultipartFile("file", "evidence.png", "image/png", pngBytes);
    }

    @Test
    void getMediaPage_shouldClampSizeAndMapDtos() {
        MediaFile media = MediaFile.builder()
                .id(10)
                .fileName("evidence.png")
                .filePath("/uploads/media/uuid.png")
                .mimeType("image/png")
                .fileSize(1024L)
                .uploadedBy(adminUser)
                .createdAt(LocalDateTime.now())
                .build();

        when(mediaFileRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, AdminConstants.MAX_ADMIN_PAGE_SIZE)))
                .thenReturn(new PageImpl<>(List.of(media)));

        Page<MediaFileResponse> result = mediaService.getMediaPage(-1, 500);

        assertEquals(1, result.getTotalElements());
        assertEquals("evidence.png", result.getContent().get(0).getFileName());
        assertEquals("admin", result.getContent().get(0).getUploadedByUsername());
    }

    @Test
    void uploadMedia_shouldStoreFileAndPersistMetadata() {
        MockMultipartFile file = validPngFile();
        when(adminUserRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        when(fileStorageService.upload(file, "media")).thenReturn("/uploads/media/abc.png");
        when(mediaFileRepository.save(any(MediaFile.class))).thenAnswer(inv -> {
            MediaFile saved = inv.getArgument(0);
            saved.setId(5);
            saved.setCreatedAt(LocalDateTime.now());
            return saved;
        });

        MediaFileResponse response = mediaService.uploadMedia(file, "media", "admin");

        assertEquals(5, response.getId());
        assertEquals("/uploads/media/abc.png", response.getFilePath());
        assertEquals("admin", response.getUploadedByUsername());
        verify(fileStorageService).upload(file, "media");
        verify(mediaFileRepository).save(any(MediaFile.class));
    }

    @Test
    void uploadMedia_shouldCleanupUploadedFileWhenDbSaveFails() {
        MockMultipartFile file = validPngFile();
        when(adminUserRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        when(fileStorageService.upload(file, "articles")).thenReturn("/uploads/articles/orphan.png");
        when(mediaFileRepository.save(any(MediaFile.class)))
                .thenThrow(new DataIntegrityViolationException("db error"));
        doThrow(new RuntimeException("cleanup warning")).when(fileStorageService).delete("/uploads/articles/orphan.png");

        assertThrows(
                DataIntegrityViolationException.class,
                () -> mediaService.uploadMedia(file, "articles", "admin")
        );

        verify(fileStorageService).delete("/uploads/articles/orphan.png");
    }

    @Test
    void deleteMedia_shouldDeleteDbRecordThenPhysicalFile() {
        MediaFile media = MediaFile.builder()
                .id(7)
                .fileName("banner.png")
                .filePath("/uploads/media/banner.png")
                .mimeType("image/png")
                .fileSize(2048L)
                .uploadedBy(adminUser)
                .build();
        when(mediaFileRepository.findById(7)).thenReturn(Optional.of(media));

        mediaService.deleteMedia(7);

        var order = inOrder(mediaFileRepository, fileStorageService);
        order.verify(mediaFileRepository).delete(media);
        order.verify(mediaFileRepository).flush();
        order.verify(fileStorageService).delete("/uploads/media/banner.png");
    }

    @Test
    void deleteMedia_shouldThrowE114WhenMissing() {
        when(mediaFileRepository.findById(99)).thenReturn(Optional.empty());

        AppException ex = assertThrows(AppException.class, () -> mediaService.deleteMedia(99));

        assertEquals(AdminConstants.E_MEDIA_NOT_FOUND, ex.getErrorCode());
        verify(fileStorageService, never()).delete(any());
    }
    @Test
    void getMediaPage_hugePage_shouldKeepQueryOffsetInRange() {
        when(mediaFileRepository.findAllByOrderByCreatedAtDesc(any())).thenReturn(org.springframework.data.domain.Page.empty());

        mediaService.getMediaPage(Integer.MAX_VALUE, 12);

        org.mockito.ArgumentCaptor<org.springframework.data.domain.Pageable> captor =
                org.mockito.ArgumentCaptor.forClass(org.springframework.data.domain.Pageable.class);
        verify(mediaFileRepository).findAllByOrderByCreatedAtDesc(captor.capture());
        assertEquals(Integer.MAX_VALUE / 12, captor.getValue().getPageNumber());
    }
}
