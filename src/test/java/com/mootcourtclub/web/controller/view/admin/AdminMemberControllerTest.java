package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.config.MessageConfig;
import com.mootcourtclub.web.config.SecurityConfig;
import com.mootcourtclub.web.dto.admin.ExecutiveMemberAdminResponse;
import com.mootcourtclub.web.dto.admin.ExecutiveMemberSaveRequest;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.service.admin.ExecutiveMemberAdminService;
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

@WebMvcTest(AdminMemberController.class)
@Import({SecurityConfig.class, MessageConfig.class})
class AdminMemberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ExecutiveMemberAdminService memberAdminService;

    @Test
    void listMembers_shouldReturnListView() throws Exception {
        ExecutiveMemberAdminResponse member = ExecutiveMemberAdminResponse.builder()
                .id(1)
                .fullName("Lê Hoàng Nam")
                .roleTitle("Chủ nhiệm CLB")
                .term("2025 - 2026")
                .displayOrder(1)
                .isActive(true)
                .build();
        when(memberAdminService.getAllMembers()).thenReturn(List.of(member));

        mockMvc.perform(get("/admin/members").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/member_list"))
                .andExpect(content().string(containsString("Lê Hoàng Nam")));
    }

    @Test
    void createMemberForm_shouldReturnFormView() throws Exception {
        mockMvc.perform(get("/admin/members/create").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/member_form"))
                .andExpect(model().attributeExists("memberForm"));
    }

    @Test
    void editMemberForm_shouldReturnFormViewWithData() throws Exception {
        ExecutiveMemberSaveRequest form = ExecutiveMemberSaveRequest.builder()
                .id(1)
                .fullName("Phạm Thu Hà")
                .roleTitle("Phó Chủ nhiệm")
                .term("2025 - 2026")
                .displayOrder(2)
                .isActive(true)
                .build();
        when(memberAdminService.getMemberFormById(1)).thenReturn(form);

        mockMvc.perform(get("/admin/members/1/edit").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/member_form"))
                .andExpect(model().attributeExists("memberForm"))
                .andExpect(content().string(containsString("2025 - 2026")));
    }

    @Test
    void saveMember_whenValid_shouldRedirectWithFlashSuccess() throws Exception {
        ExecutiveMemberAdminResponse saved = ExecutiveMemberAdminResponse.builder().id(1).build();
        when(memberAdminService.saveMember(any(ExecutiveMemberSaveRequest.class))).thenReturn(saved);

        mockMvc.perform(post("/admin/members/save")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("fullName", "Lê Hoàng Nam")
                        .param("roleTitle", "Chủ nhiệm")
                        .param("term", "2025 - 2026")
                        .param("avatarUrl", "/uploads/avatar.png")
                        .param("displayOrder", "1")
                        .param("isActive", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/members"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE));
    }

    @Test
    void saveMember_whenBindingErrors_shouldReturnFormView() throws Exception {
        mockMvc.perform(post("/admin/members/save")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("fullName", "")
                        .param("roleTitle", "")
                        .param("term", "")
                        .param("displayOrder", "-1"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/member_form"))
                .andExpect(model().attributeHasFieldErrors("memberForm", "fullName", "roleTitle", "term", "displayOrder"));
    }

    @Test
    void saveMember_whenAppExceptionInvalidUrl_shouldRejectFieldAndReturnFormView() throws Exception {
        when(memberAdminService.saveMember(any(ExecutiveMemberSaveRequest.class)))
                .thenThrow(new AppException(CommonConstants.E_INVALID_URL, HttpStatus.BAD_REQUEST));

        mockMvc.perform(post("/admin/members/save")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("fullName", "Lê Hoàng Nam")
                        .param("roleTitle", "Chủ nhiệm")
                        .param("term", "2025 - 2026")
                        .param("avatarUrl", "javascript:alert(1)")
                        .param("displayOrder", "0"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/member_form"))
                .andExpect(model().attributeHasFieldErrors("memberForm", "avatarUrl"));
    }

    @Test
    void toggleMemberStatus_shouldRedirectWithFlashSuccess() throws Exception {
        mockMvc.perform(post("/admin/members/1/toggle-status")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/members"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE));

        verify(memberAdminService).toggleMemberStatus(1);
    }

    @Test
    void deleteMember_shouldRedirectWithFlashSuccess() throws Exception {
        mockMvc.perform(post("/admin/members/1/delete")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/members"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE));

        verify(memberAdminService).deleteMember(1);
    }

    @Test
    void unauthenticatedUser_shouldRedirectToLogin() throws Exception {
        mockMvc.perform(get("/admin/members"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login"));
    }
}
