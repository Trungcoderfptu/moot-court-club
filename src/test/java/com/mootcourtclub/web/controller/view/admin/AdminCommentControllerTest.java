package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.config.MessageConfig;
import com.mootcourtclub.web.config.SecurityConfig;
import com.mootcourtclub.web.dto.admin.AdminCommentResponse;
import com.mootcourtclub.web.entity.CommentStatus;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.service.admin.CommentAdminService;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.any;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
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

@WebMvcTest(AdminCommentController.class)
@Import({SecurityConfig.class, MessageConfig.class})
class AdminCommentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CommentAdminService commentAdminService;

    @Test
    void listComments_shouldRequireAuthEscapeXssAndSupportStatusFallback() throws Exception {
        mockMvc.perform(get("/admin/comments"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login"));

        AdminCommentResponse xssRow = AdminCommentResponse.builder()
                .id(12)
                .articleId(3)
                .articleTitle("Bài viết Moot")
                .articleSlug("bai-viet-moot")
                .authorName("<script>alert('xss')</script>")
                .authorEmail("spam@example.com")
                .clientIp("10.0.0.5")
                .content("Nội dung <script>steal()</script> thử nghiệm")
                .status(CommentStatus.PENDING)
                .createdAt(LocalDateTime.of(2026, 11, 29, 11, 0))
                .build();
        Page<AdminCommentResponse> page = new PageImpl<>(List.of(xssRow), PageRequest.of(0, 10), 1);

        when(commentAdminService.getCommentPage("BAD_STATUS", 0, AdminConstants.DEFAULT_ADMIN_PAGE_SIZE))
                .thenReturn(page);
        when(commentAdminService.normalizeFilterStatus("BAD_STATUS")).thenReturn("");

        mockMvc.perform(get("/admin/comments")
                        .with(user("admin").roles("ADMIN"))
                        .param("status", "BAD_STATUS"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/comment_list"))
                .andExpect(model().attribute("selectedStatus", ""))
                .andExpect(content().string(containsString("spam@example.com")))
                .andExpect(content().string(containsString("10.0.0.5")))
                .andExpect(content().string(containsString("bai-viet-moot")))
                .andExpect(content().string(containsString("Sửa bài viết")))
                .andExpect(content().string(containsString("badge badge--warning")))
                .andExpect(content().string(not(containsString("<script>steal()</script>"))))
                .andExpect(content().string(containsString("&lt;script&gt;steal()&lt;/script&gt;")));
    }

    @Test
    void moderateActions_shouldFollowPrgPreserveFiltersHandleMissingAndEnforceCsrf() throws Exception {
        doNothing().when(commentAdminService).approveComment(10);
        doNothing().when(commentAdminService).hideComment(10);
        doNothing().when(commentAdminService).deleteComment(10);

        mockMvc.perform(post("/admin/comments/10/approve")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("filterStatus", "PENDING")
                        .param("filterPage", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/comments?status=PENDING&page=2"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE));

        mockMvc.perform(post("/admin/comments/10/hide")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("filterStatus", "APPROVED")
                        .param("filterPage", "0"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/comments?status=APPROVED"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE));

        mockMvc.perform(post("/admin/comments/10/delete")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("filterStatus", "HIDDEN")
                        .param("filterPage", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/comments?status=HIDDEN&page=1"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE));

        doThrow(new AppException(AdminConstants.E_COMMENT_NOT_FOUND, HttpStatus.NOT_FOUND))
                .when(commentAdminService).approveComment(999);

        mockMvc.perform(post("/admin/comments/999/approve")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("filterStatus", "PENDING"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/comments?status=PENDING"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_ERROR_MESSAGE));

        mockMvc.perform(post("/admin/comments/10/delete")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isForbidden());

        verify(commentAdminService).approveComment(10);
        verify(commentAdminService).hideComment(10);
        verify(commentAdminService).deleteComment(10);
    }
    @Test
    void listComments_pageOutOfRange_shouldRedirectKeepingFilterAndFlash() throws Exception {
        when(commentAdminService.getCommentPage(any(), anyInt(), anyInt()))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(98, 10), 25));

        mockMvc.perform(get("/admin/comments").with(user("admin").roles("ADMIN"))
                        .param("status", "PENDING").param("page", "99")
                        .flashAttr(CommonConstants.FLASH_ERROR_MESSAGE, "Không tìm thấy bình luận."))
                .andExpect(redirectedUrl("/admin/comments?status=PENDING&page=2"))
                .andExpect(flash().attribute(CommonConstants.FLASH_ERROR_MESSAGE, "Không tìm thấy bình luận."));
        mockMvc.perform(get("/admin/comments").with(user("admin").roles("ADMIN")).param("page", "-3"))
                .andExpect(redirectedUrl("/admin/comments"));
    }
}
