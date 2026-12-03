package com.mootcourtclub.web.controller.api.admin;

import com.mootcourtclub.web.config.MessageConfig;
import com.mootcourtclub.web.config.SecurityConfig;
import com.mootcourtclub.web.dto.admin.MediaFileResponse;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.service.admin.MediaService;
import com.mootcourtclub.web.util.CommonConstants;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminMediaApiController.class)
@Import({SecurityConfig.class, MessageConfig.class})
class AdminMediaApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MediaService mediaService;

    @Test
    void listMedia_shouldReturn401JsonWhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/admin/media"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.errorCode").value("E012"));
    }

    @Test
    void listMedia_shouldReturnPagedJsonForAdmin() throws Exception {
        MediaFileResponse item = MediaFileResponse.builder()
                .id(1)
                .fileName("cover.png")
                .filePath("/uploads/articles/uuid.png")
                .mimeType("image/png")
                .fileSize(4096L)
                .uploadedByUsername("admin")
                .createdAt(LocalDateTime.now())
                .build();
        when(mediaService.getMediaPage(0, 12))
                .thenReturn(new PageImpl<>(List.of(item), PageRequest.of(0, 12), 1));

        mockMvc.perform(get("/api/admin/media").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].fileName").value("cover.png"))
                .andExpect(jsonPath("$.content[0].filePath").value("/uploads/articles/uuid.png"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.size").value(12));
    }

    @Test
    void uploadMedia_shouldReturn201JsonForAdminWithCsrf() throws Exception {
        byte[] pngBytes = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
        MockMultipartFile file = new MockMultipartFile("file", "photo.png", "image/png", pngBytes);

        MediaFileResponse created = MediaFileResponse.builder()
                .id(2)
                .fileName("photo.png")
                .filePath("https://res.cloudinary.com/demo/image/upload/v1/uuid.png")
                .mimeType("image/png")
                .fileSize((long) pngBytes.length)
                .uploadedByUsername("admin")
                .build();
        when(mediaService.uploadMedia(any(), eq("articles"), eq("admin"))).thenReturn(created);

        mockMvc.perform(multipart("/api/admin/media/upload")
                        .file(file)
                        .param("subFolder", "articles")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.filePath").value("https://res.cloudinary.com/demo/image/upload/v1/uuid.png"));
    }

    @Test
    void uploadMedia_shouldReturn400JsonOnAppExceptionAnd403WithoutCsrf() throws Exception {
        MockMultipartFile badFile = new MockMultipartFile("file", "bad.txt", "text/plain", "hello".getBytes());
        when(mediaService.uploadMedia(any(), eq("articles"), eq("admin")))
                .thenThrow(new AppException(CommonConstants.E_FILE_INVALID_TYPE));

        mockMvc.perform(multipart("/api/admin/media/upload")
                        .file(badFile)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("E010"));

        mockMvc.perform(multipart("/api/admin/media/upload")
                        .file(badFile)
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void deleteMedia_shouldReturn200JsonForAdmin() throws Exception {
        doNothing().when(mediaService).deleteMedia(5);

        mockMvc.perform(delete("/api/admin/media/5")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("S103"));

        verify(mediaService).deleteMedia(5);
    }

    @Test
    void listMedia_shouldReturn400JsonWhenPageTypeMismatch() throws Exception {
        mockMvc.perform(get("/api/admin/media")
                        .param("page", "abc")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("E001"));
    }

    @Test
    void uploadMedia_whenMaxUploadSizeExceeded_shouldReturn400JsonWithE009() throws Exception {
        MockMultipartFile oversizedFile = new MockMultipartFile("file", "oversized.png", "image/png", new byte[]{1, 2, 3});
        when(mediaService.uploadMedia(any(), eq("articles"), eq("admin")))
                .thenThrow(new MaxUploadSizeExceededException(CommonConstants.MAX_IMAGE_SIZE_BYTES));

        mockMvc.perform(multipart("/api/admin/media/upload")
                        .file(oversizedFile)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("E009"))
                .andExpect(jsonPath("$.message").value("Dung lượng tệp hình ảnh không được vượt quá 5MB."));
    }
    @Test
    void listMedia_pageBeyondLast_shouldReturnLastPage() throws Exception {
        when(mediaService.getMediaPage(99, 12)).thenReturn(new PageImpl<>(List.of(), PageRequest.of(99, 12), 20));
        when(mediaService.getMediaPage(1, 12)).thenReturn(new PageImpl<>(
                List.of(MediaFileResponse.builder().id(13).fileName("cu.png").build()), PageRequest.of(1, 12), 20));

        mockMvc.perform(get("/api/admin/media").with(user("admin").roles("ADMIN")).param("page", "99"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.content[0].id").value(13));
    }
}
