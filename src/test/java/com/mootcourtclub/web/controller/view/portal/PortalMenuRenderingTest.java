package com.mootcourtclub.web.controller.view.portal;

import com.mootcourtclub.web.config.MessageConfig;
import com.mootcourtclub.web.config.SecurityConfig;
import com.mootcourtclub.web.dto.portal.ClubInfoResponse;
import com.mootcourtclub.web.entity.MenuItem;
import com.mootcourtclub.web.entity.MenuLinkType;
import com.mootcourtclub.web.repository.ArticleRepository;
import com.mootcourtclub.web.repository.CategoryRepository;
import com.mootcourtclub.web.repository.MenuItemRepository;
import com.mootcourtclub.web.service.MenuChangedEvent;
import com.mootcourtclub.web.service.MenuLinkResolver;
import com.mootcourtclub.web.service.portal.ArticlePublicService;
import com.mootcourtclub.web.service.portal.ClubInfoService;
import com.mootcourtclub.web.service.portal.MenuPublicService;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static com.mootcourtclub.web.service.MenuTestData.group;
import static com.mootcourtclub.web.service.MenuTestData.item;
import static com.mootcourtclub.web.service.MenuTestData.page;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Menu động và breadcrumb trên trang public, chạy qua MenuPublicService thật.
 */
@WebMvcTest(PublicClubController.class)
@Import({SecurityConfig.class, MessageConfig.class, PortalLayoutModelAdvice.class,
        MenuPublicService.class, MenuLinkResolver.class})
class PortalMenuRenderingTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MenuPublicService menuPublicService;

    @MockitoBean
    private ClubInfoService clubInfoService;

    @MockitoBean
    private ArticlePublicService articlePublicService;

    @MockitoBean
    private MenuItemRepository menuItemRepository;

    @MockitoBean
    private CategoryRepository categoryRepository;

    @MockitoBean
    private ArticleRepository articleRepository;

    @BeforeEach
    void setUp() {
        when(clubInfoService.getClubInfo()).thenReturn(ClubInfoResponse.builder().clubName("Moot Court Club").build());
        MenuItem about = group(1, null, "Giới thiệu", 1);
        MenuItem board = page(2, about, "Cơ cấu & Ban chủ nhiệm", "/ban-chu-nhiem", 1);
        MenuItem list = page(3, board, "<script>alert(1)</script>", "/ban-chu-nhiem", 1);
        MenuItem external = item(4, null, "Trang ngoài", MenuLinkType.CUSTOM_URL, "https://example.com", 2);
        external.setOpenInNewTab(true);
        when(menuItemRepository.findAllWithParent()).thenReturn(List.of(about, board, list, external));
        menuPublicService.onMenuChanged(new MenuChangedEvent());
    }

    private Document render(String path) throws Exception {
        return Jsoup.parse(mockMvc.perform(get(path))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
    }

    @Test
    void subPage_showsBreadcrumbFollowingTheMenuTree() throws Exception {
        Document html = render("/ban-chu-nhiem");

        assertEquals(List.of("Trang chủ", "Giới thiệu", "Cơ cấu & Ban chủ nhiệm"),
                html.select("nav.breadcrumb--page li").eachText());
        assertEquals("Cơ cấu & Ban chủ nhiệm", html.select("nav.breadcrumb--page li[aria-current=page]").text());
    }

    @Test
    void header_rendersNestedMenuWithEscapedTitles() throws Exception {
        Document html = render("/ban-chu-nhiem");

        // Cấp 1: Trang chủ cố định, Giới thiệu, Trang ngoài; một mục ở cấp 3
        assertEquals(3, html.select(".site-menu > li").size());
        assertEquals(1, html.select(".site-menu__sub .site-menu__sub > li").size());
        assertEquals("page", html.selectFirst(".site-menu__sub a[href=/ban-chu-nhiem]").attr("aria-current"));
        assertEquals(0, html.select(".site-menu script").size());
        assertEquals("<script>alert(1)</script>", html.selectFirst(".site-menu__sub .site-menu__sub a").text());
        assertEquals("noopener noreferrer", html.selectFirst(".site-menu a[target=_blank]").attr("rel"));
    }

    @Test
    void pageOutsideMenu_fallsBackToPageTitle() throws Exception {
        Document html = render("/lien-he");

        assertEquals(List.of("Trang chủ", "Liên hệ"), html.select("nav.breadcrumb--page li").eachText());
    }

    @Test
    void homePage_hasNoBreadcrumb() throws Exception {
        assertEquals(0, render("/").select("nav.breadcrumb--page").size());
    }
}
