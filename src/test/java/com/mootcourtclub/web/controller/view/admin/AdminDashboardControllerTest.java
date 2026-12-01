package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.config.MessageConfig;
import com.mootcourtclub.web.config.SecurityConfig;
import com.mootcourtclub.web.dto.admin.DashboardStatsResponse;
import com.mootcourtclub.web.service.admin.DashboardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(AdminDashboardController.class)
@Import({SecurityConfig.class, MessageConfig.class})
class AdminDashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DashboardService dashboardService;

    @Test
    void dashboard_shouldRequireAdminAuthentication() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login"));
    }

    @Test
    void dashboard_shouldRenderRealTimeStatsQuickLinksAndTopArticles() throws Exception {
        DashboardStatsResponse stats = DashboardStatsResponse.builder()
                .totalArticles(15L)
                .publishedArticles(10L)
                .draftArticles(3L)
                .hiddenArticles(2L)
                .pendingComments(4L)
                .approvedComments(19L)
                .topViewedArticles(List.of(
                        DashboardStatsResponse.TopViewedArticleItem.builder()
                                .id(42)
                                .title("Chung kết Moot Court Quốc gia")
                                .slug("chung-ket-moot-court-quoc-gia")
                                .categoryName("Sự kiện")
                                .viewCount(1250)
                                .publishedAt(LocalDateTime.of(2026, 11, 20, 14, 0))
                                .build()
                ))
                .build();
        when(dashboardService.getDashboardStats()).thenReturn(stats);

        mockMvc.perform(get("/admin").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(content().string(containsString("15")))
                .andExpect(content().string(containsString("1250")))
                .andExpect(content().string(containsString("/admin/articles/create")))
                .andExpect(content().string(containsString("/admin/articles?status=DRAFT")))
                .andExpect(content().string(containsString("/admin/comments?status=PENDING")))
                .andExpect(content().string(containsString("/admin/articles/42/edit")));
    }

    @Test
    void dashboard_shouldHandleEmptyTopArticlesAndRedirectAliasRoute() throws Exception {
        when(dashboardService.getDashboardStats()).thenReturn(DashboardStatsResponse.builder()
                .totalArticles(0L)
                .publishedArticles(0L)
                .draftArticles(0L)
                .hiddenArticles(0L)
                .pendingComments(0L)
                .approvedComments(0L)
                .topViewedArticles(List.of())
                .build());

        mockMvc.perform(get("/admin").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(content().string(containsString("Chưa có bài viết đã xuất bản nào.")));

        mockMvc.perform(get("/admin/dashboard").with(user("admin").roles("ADMIN")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"));
    }
}
