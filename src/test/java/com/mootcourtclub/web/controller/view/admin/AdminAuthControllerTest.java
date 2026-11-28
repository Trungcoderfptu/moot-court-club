package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.config.MessageConfig;
import com.mootcourtclub.web.config.SecurityConfig;
import com.mootcourtclub.web.dto.admin.ChangePasswordRequest;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.service.admin.AdminAuthService;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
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

@WebMvcTest(AdminAuthController.class)
@Import({SecurityConfig.class, MessageConfig.class})
class AdminAuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminAuthService adminAuthService;

    @Test
    void loginPage_shouldRenderLoginViewWithErrorAndLogoutMessages() throws Exception {
        mockMvc.perform(get("/admin/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/login"))
                .andExpect(content().string(containsString("name=\"_csrf\"")));

        mockMvc.perform(get("/admin/login").param("error", "true"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("loginError"))
                .andExpect(content().string(containsString("Tên đăng nhập/email hoặc mật khẩu không chính xác.")));

        mockMvc.perform(get("/admin/login").param("logout", "true"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("logoutMessage"))
                .andExpect(content().string(containsString("Bạn đã đăng xuất khỏi hệ thống quản trị.")));
    }

    @Test
    void loginPage_shouldRedirectToAdminWhenAlreadyAuthenticated() throws Exception {
        mockMvc.perform(get("/admin/login").with(user("admin").roles("ADMIN")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"));
    }

    @Test
    void changePasswordPage_shouldRequireAuthAndRenderForAdmin() throws Exception {
        mockMvc.perform(get("/admin/change-password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login"));

        mockMvc.perform(get("/admin/change-password").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/change_password"))
                .andExpect(model().attributeExists("changePasswordRequest"))
                .andExpect(content().string(containsString("/admin/logout")));
    }

    @Test
    void changePasswordSubmit_shouldRedirectWithSuccessFlashWhenValid() throws Exception {
        doNothing().when(adminAuthService).changePassword(eq("admin"), any(ChangePasswordRequest.class));

        mockMvc.perform(post("/admin/change-password")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("currentPassword", "OldPass123")
                        .param("newPassword", "NewPass456")
                        .param("confirmPassword", "NewPass456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/change-password"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE));

        verify(adminAuthService).changePassword(eq("admin"), any(ChangePasswordRequest.class));
    }

    @Test
    void changePasswordSubmit_shouldReturnFormWithErrorsWhenFormatInvalid() throws Exception {
        mockMvc.perform(post("/admin/change-password")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("currentPassword", "OldPass123")
                        .param("newPassword", "weak")
                        .param("confirmPassword", "weak"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/change_password"))
                .andExpect(model().attributeHasFieldErrors("changePasswordRequest", "newPassword"));

        verify(adminAuthService, never()).changePassword(any(), any());
    }

    @Test
    void changePasswordSubmit_shouldRedirectWithFlashErrorWhenServiceThrowsAppException() throws Exception {
        doThrow(new AppException(AdminConstants.E_OLD_PASSWORD_INCORRECT))
                .when(adminAuthService).changePassword(eq("admin"), any(ChangePasswordRequest.class));

        mockMvc.perform(post("/admin/change-password")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .header("Referer", "/admin/change-password")
                        .param("currentPassword", "WrongPass1")
                        .param("newPassword", "NewPass456")
                        .param("confirmPassword", "NewPass456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/change-password"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_ERROR_MESSAGE));
    }

    @Test
    void changePasswordSubmit_shouldRejectWithoutCsrf() throws Exception {
        mockMvc.perform(post("/admin/change-password")
                        .with(user("admin").roles("ADMIN"))
                        .param("currentPassword", "OldPass123")
                        .param("newPassword", "NewPass456")
                        .param("confirmPassword", "NewPass456"))
                .andExpect(status().isForbidden());
    }
}
