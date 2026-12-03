package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.config.MessageConfig;
import com.mootcourtclub.web.config.SecurityConfig;
import com.mootcourtclub.web.dto.admin.MediaFileResponse;
import com.mootcourtclub.web.service.admin.MediaService;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(AdminMediaController.class)
@Import({SecurityConfig.class, MessageConfig.class})
class AdminMediaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MediaService mediaService;

    @Test
    void mediaListPage_shouldRenderBothLocalAndCloudUrls() throws Exception {
        MediaFileResponse localItem = MediaFileResponse.builder()
                .id(1)
                .fileName("local.png")
                .filePath("/uploads/media/local.png")
                .mimeType("image/png")
                .fileSize(1200L)
                .uploadedByUsername("admin")
                .createdAt(LocalDateTime.now())
                .build();
        MediaFileResponse cloudItem = MediaFileResponse.builder()
                .id(2)
                .fileName("cloud.jpg")
                .filePath("https://res.cloudinary.com/demo/image/upload/v1/cloud.jpg")
                .mimeType("image/jpeg")
                .fileSize(2400L)
                .uploadedByUsername("admin")
                .createdAt(LocalDateTime.now())
                .build();

        when(mediaService.getMediaPage(0, AdminConstants.MEDIA_PAGE_SIZE))
                .thenReturn(new PageImpl<>(List.of(localItem, cloudItem), PageRequest.of(0, 12), 2));

        mockMvc.perform(get("/admin/media").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/media_list"))
                .andExpect(content().string(containsString("js-image-upload-form")))
                .andExpect(content().string(containsString("data-max-size-bytes=\"5242880\"")))
                .andExpect(content().string(containsString("/uploads/media/local.png")))
                .andExpect(content().string(containsString("js-copy-btn")))
                .andExpect(content().string(containsString("data-copy-text=\"/uploads/media/local.png\"")))
                .andExpect(content().string(containsString("https://res.cloudinary.com/demo/image/upload/v1/cloud.jpg")));
    }

    @Test
    void uploadMedia_whenMaxUploadSizeExceeded_shouldRedirectWithE009Error() throws Exception {
        MockMultipartFile largeFile = new MockMultipartFile("file", "large.png", "image/png", new byte[]{1, 2, 3});
        when(mediaService.uploadMedia(any(), eq("media"), eq("admin")))
                .thenThrow(new MaxUploadSizeExceededException(CommonConstants.MAX_IMAGE_SIZE_BYTES));

        mockMvc.perform(multipart("/admin/media/upload")
                        .file(largeFile)
                        .header("Referer", "http://localhost/admin/media")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/media"))
                .andExpect(flash().attribute(
                        CommonConstants.FLASH_ERROR_MESSAGE,
                        "Dung lượng tệp hình ảnh không được vượt quá 5MB."
                ));
    }

    @Test
    void uploadAndDeleteMediaView_shouldFollowPrgWithSuccessFlash() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "pic.png", "image/png", new byte[]{1, 2, 3});
        when(mediaService.uploadMedia(any(), eq("media"), eq("admin")))
                .thenReturn(MediaFileResponse.builder().id(1).filePath("/uploads/media/pic.png").build());

        mockMvc.perform(multipart("/admin/media/upload")
                        .file(file)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/media"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE));

        doNothing().when(mediaService).deleteMedia(1);

        mockMvc.perform(post("/admin/media/1/delete")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/media"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE));

        verify(mediaService).deleteMedia(1);
    }
    @Test
    void mediaList_pageOutOfRange_shouldRedirectToNearestValidPage() throws Exception {
        when(mediaService.getMediaPage(anyInt(), anyInt()))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(98, 12), 20));

        mockMvc.perform(get("/admin/media").with(user("admin").roles("ADMIN")).param("page", "99"))
                .andExpect(redirectedUrl("/admin/media?page=1"));
        mockMvc.perform(get("/admin/media").with(user("admin").roles("ADMIN")).param("page", "-3"))
                .andExpect(redirectedUrl("/admin/media"));
    }
}
