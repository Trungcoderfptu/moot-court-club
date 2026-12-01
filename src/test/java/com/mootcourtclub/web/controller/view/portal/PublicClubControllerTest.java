package com.mootcourtclub.web.controller.view.portal;

import com.mootcourtclub.web.config.MessageConfig;
import com.mootcourtclub.web.config.SecurityConfig;
import com.mootcourtclub.web.dto.portal.AchievementResponse;
import com.mootcourtclub.web.dto.portal.ArticleCardResponse;
import com.mootcourtclub.web.dto.portal.BannerResponse;
import com.mootcourtclub.web.dto.portal.ClubInfoResponse;
import com.mootcourtclub.web.dto.portal.ExecutiveMemberResponse;
import com.mootcourtclub.web.service.portal.ArticlePublicService;
import com.mootcourtclub.web.service.portal.ClubInfoService;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(PublicClubController.class)
@Import({SecurityConfig.class, MessageConfig.class, PortalLayoutModelAdvice.class})
class PublicClubControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClubInfoService clubInfoService;

    @MockitoBean
    private ArticlePublicService articlePublicService;

    private ClubInfoResponse mockClubInfo;

    @BeforeEach
    void setUp() {
        mockClubInfo = ClubInfoResponse.builder()
                .clubName("Moot Court Club")
                .clubShortIntro("Rèn luyện kỹ năng tranh tụng học thuật.")
                .aboutUsHtml("<h2>Về chúng tôi</h2><p>Lịch sử hình thành và phát triển CLB.</p>")
                .contactEmail("contact@mootcourtclub.edu.vn")
                .contactFacebook("https://www.facebook.com/mootcourtclub")
                .contactAddress("Phòng sinh hoạt CLB - Tòa nhà Pháp luật")
                .build();
        when(clubInfoService.getClubInfo()).thenReturn(mockClubInfo);
    }

    @Test
    void home_shouldReturnStatusOk_andRenderHomeViewWithBanners() throws Exception {
        BannerResponse banner = BannerResponse.builder()
                .id(1)
                .title("Workshop Tranh tụng thường niên")
                .subtitle("Phát triển kỹ năng viết bản biện hộ")
                .imageUrl("/images/placeholders/banner-1.svg")
                .targetUrl("/ve-chung-toi")
                .build();
        when(clubInfoService.getActiveBanners()).thenReturn(List.of(banner));

        ArticleCardResponse featured = ArticleCardResponse.builder()
                .id(101)
                .title("Bài viết nổi bật đầu tuần")
                .slug("bai-viet-noi-bat-dau-tuan")
                .summary("Tóm tắt bài nổi bật")
                .categoryName("Kỹ năng Tranh tụng")
                .categorySlug("ky-nang-tranh-tung")
                .publishedAt(LocalDateTime.of(2026, 11, 20, 10, 0))
                .viewCount(120)
                .build();
        when(articlePublicService.getFeaturedArticles()).thenReturn(List.of(featured));

        ArticleCardResponse latest = ArticleCardResponse.builder()
                .id(102)
                .title("Bài viết mới nhất hôm nay")
                .slug("bai-viet-moi-nhat-hom-nay")
                .summary("Tóm tắt bài mới nhất")
                .categoryName("Nghiên cứu Pháp lý")
                .categorySlug("nghien-cuu-phap-ly")
                .publishedAt(LocalDateTime.of(2026, 11, 25, 8, 30))
                .viewCount(45)
                .build();
        when(articlePublicService.getLatestArticles()).thenReturn(List.of(latest));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/home"))
                .andExpect(model().attributeExists("banners", "featuredArticles", "latestArticles", "clubInfo", "activeMenu"))
                .andExpect(model().attribute("activeMenu", "home"))
                .andExpect(content().string(containsString("aria-current=\"page\"")))
                .andExpect(content().string(containsString("Workshop Tranh tụng thường niên")))
                .andExpect(content().string(containsString("Bài viết nổi bật đầu tuần")))
                .andExpect(content().string(containsString("Bài viết mới nhất hôm nay")))
                .andExpect(content().string(containsString("Rèn luyện kỹ năng tranh tụng học thuật.")));

        verify(clubInfoService).getActiveBanners();
        verify(articlePublicService).getFeaturedArticles();
        verify(articlePublicService).getLatestArticles();
        verify(clubInfoService).getClubInfo();
    }

    @Test
    void aboutUs_shouldReturnStatusOk_andRenderAboutViewWithClubInfo() throws Exception {
        mockMvc.perform(get("/ve-chung-toi"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/about"))
                .andExpect(model().attributeExists("clubInfo"))
                .andExpect(content().string(containsString("Lịch sử hình thành và phát triển CLB.")));

        verify(clubInfoService).getClubInfo();
    }

    @Test
    void members_shouldReturnStatusOk_andRenderMembersViewWithActiveMembers() throws Exception {
        ExecutiveMemberResponse member = ExecutiveMemberResponse.builder()
                .id(1)
                .fullName("Lê Hoàng Nam")
                .roleTitle("Chủ nhiệm Câu lạc bộ")
                .term("2025 - 2026")
                .avatarUrl("/images/placeholders/member-1.svg")
                .bio("Điều hành chung các hoạt động của câu lạc bộ.")
                .build();
        when(clubInfoService.getActiveMembers()).thenReturn(List.of(member));

        mockMvc.perform(get("/ban-chu-nhiem"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/members"))
                .andExpect(model().attributeExists("members", "clubInfo"))
                .andExpect(content().string(containsString("Lê Hoàng Nam")))
                .andExpect(content().string(containsString("Chủ nhiệm Câu lạc bộ")))
                .andExpect(content().string(containsString("2025 - 2026")));

        verify(clubInfoService).getActiveMembers();
        verify(clubInfoService).getClubInfo();
    }

    @Test
    void achievements_shouldReturnStatusOk_andRenderAchievementsViewWithAchievementsList() throws Exception {
        AchievementResponse achievement = AchievementResponse.builder()
                .id(1)
                .title("Quán quân Cuộc thi Phiên tòa Giả định 2026")
                .achievedYear("2026")
                .description("Giải Nhất toàn đoàn và Bản biện hộ xuất sắc.")
                .imageUrl("/images/placeholders/achievement-1.svg")
                .build();
        when(clubInfoService.getAchievements()).thenReturn(List.of(achievement));

        mockMvc.perform(get("/thanh-tuu"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/achievements"))
                .andExpect(model().attributeExists("achievements", "achievementGroups", "clubInfo", "activeMenu"))
                .andExpect(model().attribute("activeMenu", "achievements"))
                .andExpect(content().string(containsString("Quán quân Cuộc thi Phiên tòa Giả định 2026")))
                .andExpect(content().string(containsString("2026")));

        verify(clubInfoService).getAchievements();
        verify(clubInfoService).getClubInfo();
    }

    @Test
    void contact_shouldReturnStatusOk_andRenderContactViewWithClubInfoAndNoFormInContent() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/lien-he"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/contact"))
                .andExpect(model().attributeExists("clubInfo"))
                .andExpect(content().string(containsString("mailto:contact@mootcourtclub.edu.vn")))
                .andExpect(content().string(containsString("Phòng sinh hoạt CLB - Tòa nhà Pháp luật")))
                .andReturn();

        Document document = Jsoup.parse(mvcResult.getResponse().getContentAsString());
        Elements contactForms = document.select("section[aria-label='Nội dung liên hệ'] form");
        assertTrue(contactForms.isEmpty(), "Contact content section should not contain any form");

        verify(clubInfoService).getClubInfo();
    }
}
