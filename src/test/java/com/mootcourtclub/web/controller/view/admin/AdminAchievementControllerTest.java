package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.config.MessageConfig;
import com.mootcourtclub.web.config.SecurityConfig;
import com.mootcourtclub.web.dto.admin.AchievementAdminResponse;
import com.mootcourtclub.web.dto.admin.AchievementSaveRequest;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.service.admin.AchievementAdminService;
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

@WebMvcTest(AdminAchievementController.class)
@Import({SecurityConfig.class, MessageConfig.class})
class AdminAchievementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AchievementAdminService achievementAdminService;

    @Test
    void listAchievements_shouldReturnListView() throws Exception {
        AchievementAdminResponse ach = AchievementAdminResponse.builder()
                .id(1)
                .title("Giải Nhất Toàn Đoàn")
                .achievedYear("2026")
                .displayOrder(1)
                .build();
        when(achievementAdminService.getAllAchievements()).thenReturn(List.of(ach));

        mockMvc.perform(get("/admin/achievements").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/achievement_list"))
                .andExpect(content().string(containsString("Giải Nhất Toàn Đoàn")));
    }

    @Test
    void createAchievementForm_shouldReturnFormView() throws Exception {
        mockMvc.perform(get("/admin/achievements/create").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/achievement_form"))
                .andExpect(model().attributeExists("achievementForm"));
    }

    @Test
    void editAchievementForm_shouldReturnFormViewWithData() throws Exception {
        AchievementSaveRequest form = AchievementSaveRequest.builder()
                .id(1)
                .title("CLB Xuất Sắc")
                .achievedYear("2025")
                .displayOrder(2)
                .build();
        when(achievementAdminService.getAchievementFormById(1)).thenReturn(form);

        mockMvc.perform(get("/admin/achievements/1/edit").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/achievement_form"))
                .andExpect(content().string(containsString("CLB Xuất Sắc")));
    }

    @Test
    void saveAchievement_whenValid_shouldRedirectWithFlashSuccess() throws Exception {
        AchievementAdminResponse saved = AchievementAdminResponse.builder().id(1).build();
        when(achievementAdminService.saveAchievement(any(AchievementSaveRequest.class))).thenReturn(saved);

        mockMvc.perform(post("/admin/achievements/save")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("title", "Giải Nhất Quốc Gia")
                        .param("achievedYear", "2026")
                        .param("imageUrl", "/uploads/ach.png")
                        .param("displayOrder", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/achievements"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE));
    }

    @Test
    void saveAchievement_whenBindingErrors_shouldReturnFormView() throws Exception {
        mockMvc.perform(post("/admin/achievements/save")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("title", "")
                        .param("achievedYear", "")
                        .param("displayOrder", "-1"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/achievement_form"))
                .andExpect(model().attributeHasFieldErrors("achievementForm", "title", "achievedYear", "displayOrder"));
    }

    @Test
    void saveAchievement_whenAppExceptionInvalidUrl_shouldRejectFieldAndReturnFormView() throws Exception {
        when(achievementAdminService.saveAchievement(any(AchievementSaveRequest.class)))
                .thenThrow(new AppException(CommonConstants.E_INVALID_URL, HttpStatus.BAD_REQUEST));

        mockMvc.perform(post("/admin/achievements/save")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("title", "Giải Nhất")
                        .param("achievedYear", "2026")
                        .param("imageUrl", "javascript:alert(1)")
                        .param("displayOrder", "0"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/achievement_form"))
                .andExpect(model().attributeHasFieldErrors("achievementForm", "imageUrl"));
    }

    @Test
    void deleteAchievement_shouldRedirectWithFlashSuccess() throws Exception {
        mockMvc.perform(post("/admin/achievements/1/delete")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/achievements"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE));

        verify(achievementAdminService).deleteAchievement(1);
    }

    @Test
    void unauthenticatedUser_shouldRedirectToLogin() throws Exception {
        mockMvc.perform(get("/admin/achievements"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login"));
    }
}
