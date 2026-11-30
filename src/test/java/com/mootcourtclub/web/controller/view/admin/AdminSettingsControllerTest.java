package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.config.MessageConfig;
import com.mootcourtclub.web.config.SecurityConfig;
import com.mootcourtclub.web.dto.admin.ClubSettingsUpdateRequest;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.service.admin.ClubSettingsAdminService;
import com.mootcourtclub.web.util.CommonConstants;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(AdminSettingsController.class)
@Import({SecurityConfig.class, MessageConfig.class})
class AdminSettingsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClubSettingsAdminService clubSettingsAdminService;

    @Test
    void showSettingsForm_whenAuthenticated_shouldReturnSettingsFormView() throws Exception {
        ClubSettingsUpdateRequest form = ClubSettingsUpdateRequest.builder()
                .clubName("Moot Court Club")
                .clubShortIntro("Giới thiệu ngắn")
                .aboutUsHtml("<p>Về chúng tôi</p>")
                .contactEmail("contact@mootcourtclub.edu.vn")
                .contactFacebook("https://facebook.com/mootcourtclub")
                .contactAddress("Phòng CLB")
                .build();
        when(clubSettingsAdminService.getSettingsForm()).thenReturn(form);

        mockMvc.perform(get("/admin/settings").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/settings_form"))
                .andExpect(model().attributeExists("settingsForm", "useQuillEditor"));
    }

    @Test
    void showSettingsForm_whenUnauthenticated_shouldRedirectToLogin() throws Exception {
        mockMvc.perform(get("/admin/settings"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login"));
    }

    @Test
    void updateSettings_whenValidData_shouldRedirectWithFlashMessage() throws Exception {
        mockMvc.perform(post("/admin/settings")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("clubName", "CLB Moot Court")
                        .param("clubShortIntro", "Giới thiệu ngắn")
                        .param("aboutUsHtml", "<p>Nội dung giới thiệu</p>")
                        .param("contactEmail", "admin@mootcourtclub.edu.vn")
                        .param("contactFacebook", "https://facebook.com/mootcourtclub")
                        .param("contactAddress", "Phòng 101"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/settings"))
                .andExpect(flash().attribute(CommonConstants.FLASH_SUCCESS_MESSAGE, containsString("thành công")));

        verify(clubSettingsAdminService).updateSettings(any(ClubSettingsUpdateRequest.class));
    }

    @Test
    void updateSettings_whenBeanValidationFails_shouldReturnFormViewWithErrors() throws Exception {
        mockMvc.perform(post("/admin/settings")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("clubName", "")
                        .param("contactEmail", "invalid-email"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/settings_form"))
                .andExpect(model().hasErrors())
                .andExpect(model().attributeHasFieldErrors("settingsForm", "clubName", "contactEmail"))
                .andExpect(model().attributeExists(CommonConstants.FLASH_ERROR_MESSAGE));
    }

    @Test
    void updateSettings_whenServiceThrowsAppException_shouldMapFieldAndReturnFormView() throws Exception {
        doThrow(new AppException(CommonConstants.E_INVALID_URL, HttpStatus.BAD_REQUEST))
                .when(clubSettingsAdminService).updateSettings(any(ClubSettingsUpdateRequest.class));

        mockMvc.perform(post("/admin/settings")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("clubName", "CLB Moot Court")
                        .param("contactFacebook", "javascript:alert(1)"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/settings_form"))
                .andExpect(model().attributeHasFieldErrors("settingsForm", "contactFacebook"))
                .andExpect(model().attributeExists(CommonConstants.FLASH_ERROR_MESSAGE));
    }

    @Test
    void updateSettings_whenUnauthenticated_shouldRedirectToLogin() throws Exception {
        mockMvc.perform(post("/admin/settings")
                        .with(csrf())
                        .param("clubName", "CLB Moot Court"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login"));
    }

    @Test
    void updateSettings_whenNoCsrfToken_shouldReturn403() throws Exception {
        mockMvc.perform(post("/admin/settings")
                        .with(user("admin").roles("ADMIN"))
                        .param("clubName", "CLB Moot Court"))
                .andExpect(status().isForbidden());
    }
}
