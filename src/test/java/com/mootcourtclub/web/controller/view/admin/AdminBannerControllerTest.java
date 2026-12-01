package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.config.MessageConfig;
import com.mootcourtclub.web.config.SecurityConfig;
import com.mootcourtclub.web.dto.admin.BannerAdminResponse;
import com.mootcourtclub.web.dto.admin.BannerSaveRequest;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.service.admin.BannerAdminService;
import com.mootcourtclub.web.util.CommonConstants;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(AdminBannerController.class)
@Import({SecurityConfig.class, MessageConfig.class})
class AdminBannerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BannerAdminService bannerAdminService;

    @Test
    void listBanners_shouldReturnListView() throws Exception {
        BannerAdminResponse banner = BannerAdminResponse.builder()
                .id(1)
                .title("Banner Tuyển thành viên")
                .imageUrl("/images/placeholders/banner-1.svg")
                .displayOrder(1)
                .isActive(true)
                .build();
        when(bannerAdminService.getAllBanners()).thenReturn(List.of(banner));

        mockMvc.perform(get("/admin/banners").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/banner_list"))
                .andExpect(content().string(containsString("Banner Tuyển thành viên")));
    }

    @Test
    void createBannerForm_shouldReturnFormView() throws Exception {
        mockMvc.perform(get("/admin/banners/create").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/banner_form"))
                .andExpect(model().attributeExists("bannerForm"));
    }

    @Test
    void editBannerForm_shouldReturnFormViewWithData() throws Exception {
        BannerSaveRequest form = BannerSaveRequest.builder()
                .id(1)
                .title("Banner Đang sửa")
                .imageUrl("/uploads/banner.png")
                .displayOrder(2)
                .isActive(true)
                .build();
        when(bannerAdminService.getBannerFormById(1)).thenReturn(form);

        mockMvc.perform(get("/admin/banners/1/edit").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/banner_form"))
                .andExpect(content().string(containsString("Banner Đang sửa")));
    }

    @Test
    void saveBanner_whenValid_shouldRedirectWithFlashSuccess() throws Exception {
        BannerAdminResponse saved = BannerAdminResponse.builder().id(1).build();
        when(bannerAdminService.saveBanner(any(BannerSaveRequest.class))).thenReturn(saved);

        mockMvc.perform(post("/admin/banners/save")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("title", "Tiêu đề hợp lệ")
                        .param("imageUrl", "/uploads/banners/banner.png")
                        .param("displayOrder", "1")
                        .param("isActive", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/banners"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE));
    }

    @Test
    void saveBanner_whenBindingErrors_shouldReturnFormView() throws Exception {
        mockMvc.perform(post("/admin/banners/save")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("title", "")
                        .param("imageUrl", "")
                        .param("displayOrder", "-1"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/banner_form"))
                .andExpect(model().attributeHasFieldErrors("bannerForm", "title", "imageUrl", "displayOrder"));
    }

    @Test
    void saveBanner_whenAppExceptionInvalidUrl_shouldRejectFieldAndReturnFormView() throws Exception {
        when(bannerAdminService.saveBanner(any(BannerSaveRequest.class)))
                .thenThrow(new AppException(CommonConstants.E_INVALID_URL, HttpStatus.BAD_REQUEST));

        mockMvc.perform(post("/admin/banners/save")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("title", "Tiêu đề hợp lệ")
                        .param("imageUrl", "javascript:alert(1)")
                        .param("displayOrder", "0"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/banner_form"))
                .andExpect(model().attributeHasFieldErrors("bannerForm", "imageUrl"));
    }

    @Test
    void toggleBannerStatus_shouldRedirectWithFlashSuccess() throws Exception {
        mockMvc.perform(post("/admin/banners/1/toggle-status")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/banners"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE));

        verify(bannerAdminService).toggleBannerStatus(1);
    }

    @Test
    void deleteBanner_shouldRedirectWithFlashSuccess() throws Exception {
        mockMvc.perform(post("/admin/banners/1/delete")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/banners"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE));

        verify(bannerAdminService).deleteBanner(1);
    }

    @Test
    void unauthenticatedUser_shouldRedirectToLogin() throws Exception {
        mockMvc.perform(get("/admin/banners"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login"));
    }
}
