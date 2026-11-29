package com.mootcourtclub.web.controller.view.portal;

import com.mootcourtclub.web.config.MessageConfig;
import com.mootcourtclub.web.config.SecurityConfig;
import com.mootcourtclub.web.dto.portal.ArticleCardResponse;
import com.mootcourtclub.web.dto.portal.CategoryResponse;
import com.mootcourtclub.web.dto.portal.ClubInfoResponse;
import com.mootcourtclub.web.dto.portal.PageResponse;
import com.mootcourtclub.web.dto.portal.TagResponse;
import com.mootcourtclub.web.service.portal.ArticlePublicService;
import com.mootcourtclub.web.service.portal.ClubInfoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(PublicArticleController.class)
@Import({SecurityConfig.class, MessageConfig.class, PortalLayoutModelAdvice.class})
class PublicArticleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ArticlePublicService articlePublicService;

    @MockitoBean
    private ClubInfoService clubInfoService;

    private CategoryResponse category;
    private TagResponse tag;
    private ArticleCardResponse articleCard;

    @BeforeEach
    void setUp() {
        ClubInfoResponse mockClubInfo = ClubInfoResponse.builder()
                .clubName("Moot Court Club")
                .clubShortIntro("CLB Pháp lý học thuật")
                .build();
        when(clubInfoService.getClubInfo()).thenReturn(mockClubInfo);

        category = CategoryResponse.builder()
                .id(1)
                .name("Kỹ năng Tranh tụng")
                .slug("ky-nang-tranh-tung")
                .description("Các bài viết rèn luyện kỹ năng tranh tụng thực chiến")
                .build();

        tag = TagResponse.builder()
                .id(10)
                .name("Moot Court")
                .slug("moot-court")
                .build();

        articleCard = ArticleCardResponse.builder()
                .id(101)
                .title("Hướng dẫn chuẩn bị hồ sơ Moot Court")
                .slug("huong-dan-chuan-bi-ho-so-moot-court")
                .summary("Tóm tắt kỹ năng phân tích đề bài và cấu trúc bản biện hộ")
                .thumbnailUrl("/images/placeholders/article-1.svg")
                .categoryName("Kỹ năng Tranh tụng")
                .categorySlug("ky-nang-tranh-tung")
                .publishedAt(LocalDateTime.of(2026, 11, 20, 10, 0))
                .viewCount(210)
                .build();

        when(articlePublicService.getActiveCategories()).thenReturn(List.of(category));
        when(articlePublicService.getAllTags()).thenReturn(List.of(tag));
    }

    @Test
    void articleList_shouldReturnStatusOk_andRenderArticleListView() throws Exception {
        PageResponse<ArticleCardResponse> pageData = PageResponse.<ArticleCardResponse>builder()
                .content(List.of(articleCard))
                .page(0)
                .size(9)
                .totalElements(1L)
                .totalPages(1)
                .hasNext(false)
                .hasPrevious(false)
                .isFirst(true)
                .isLast(true)
                .build();

        when(articlePublicService.getArticlePage(isNull(), isNull(), isNull(), eq(0), eq(9)))
                .thenReturn(pageData);

        mockMvc.perform(get("/tin-tuc"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/article_list"))
                .andExpect(model().attributeExists("pageData", "categories", "tags", "baseUrl", "pageTitle"))
                .andExpect(model().attribute("baseUrl", "/tin-tuc"))
                .andExpect(model().attribute("pageTitle", "Tin tức & Hoạt động"))
                .andExpect(content().string(containsString("Hướng dẫn chuẩn bị hồ sơ Moot Court")))
                .andExpect(content().string(containsString("Kỹ năng Tranh tụng")));

        verify(articlePublicService).getArticlePage(null, null, null, 0, 9);
        verify(articlePublicService).getActiveCategories();
        verify(articlePublicService).getAllTags();
    }

    @Test
    void articleList_withKeywordAndPage_shouldPassCorrectParametersToService() throws Exception {
        PageResponse<ArticleCardResponse> pageData = PageResponse.<ArticleCardResponse>builder()
                .content(List.of(articleCard))
                .page(1)
                .size(9)
                .totalElements(15L)
                .totalPages(2)
                .hasNext(false)
                .hasPrevious(true)
                .isFirst(false)
                .isLast(true)
                .build();

        when(articlePublicService.getArticlePage(isNull(), isNull(), eq("tranh tụng"), eq(1), eq(9)))
                .thenReturn(pageData);

        mockMvc.perform(get("/tin-tuc")
                        .param("keyword", "tranh tụng")
                        .param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/article_list"))
                .andExpect(model().attribute("keyword", "tranh tụng"))
                .andExpect(content().string(containsString("Hướng dẫn chuẩn bị hồ sơ Moot Court")));

        verify(articlePublicService).getArticlePage(null, null, "tranh tụng", 1, 9);
    }

    @Test
    void articlesByCategory_shouldReturnStatusOk_andRenderCategoryArticles() throws Exception {
        when(articlePublicService.getCategoryBySlug("ky-nang-tranh-tung")).thenReturn(category);

        PageResponse<ArticleCardResponse> pageData = PageResponse.<ArticleCardResponse>builder()
                .content(List.of(articleCard))
                .page(0)
                .size(9)
                .totalElements(1L)
                .totalPages(1)
                .hasNext(false)
                .hasPrevious(false)
                .isFirst(true)
                .isLast(true)
                .build();

        when(articlePublicService.getArticlePage(eq("ky-nang-tranh-tung"), isNull(), isNull(), eq(0), eq(9)))
                .thenReturn(pageData);

        mockMvc.perform(get("/danh-muc/ky-nang-tranh-tung"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/article_list"))
                .andExpect(model().attributeExists("currentCategory", "metaDescription"))
                .andExpect(model().attribute("baseUrl", "/danh-muc/ky-nang-tranh-tung"))
                .andExpect(model().attribute("pageTitle", "Kỹ năng Tranh tụng"))
                .andExpect(content().string(containsString("Các bài viết rèn luyện kỹ năng tranh tụng thực chiến")))
                .andExpect(content().string(containsString("Hướng dẫn chuẩn bị hồ sơ Moot Court")));

        verify(articlePublicService).getCategoryBySlug("ky-nang-tranh-tung");
        verify(articlePublicService).getArticlePage("ky-nang-tranh-tung", null, null, 0, 9);
    }

    @Test
    void articlesByTag_shouldReturnStatusOk_andRenderTagArticles() throws Exception {
        when(articlePublicService.getTagBySlug("moot-court")).thenReturn(tag);

        PageResponse<ArticleCardResponse> pageData = PageResponse.<ArticleCardResponse>builder()
                .content(List.of(articleCard))
                .page(0)
                .size(9)
                .totalElements(1L)
                .totalPages(1)
                .hasNext(false)
                .hasPrevious(false)
                .isFirst(true)
                .isLast(true)
                .build();

        when(articlePublicService.getArticlePage(isNull(), eq("moot-court"), isNull(), eq(0), eq(9)))
                .thenReturn(pageData);

        mockMvc.perform(get("/the/moot-court"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/article_list"))
                .andExpect(model().attributeExists("currentTag"))
                .andExpect(model().attribute("baseUrl", "/the/moot-court"))
                .andExpect(model().attribute("pageTitle", "Thẻ: Moot Court"))
                .andExpect(content().string(containsString("Hướng dẫn chuẩn bị hồ sơ Moot Court")));

        verify(articlePublicService).getTagBySlug("moot-court");
        verify(articlePublicService).getArticlePage(null, "moot-court", null, 0, 9);
    }

    @Test
    void emptyResult_shouldRenderFriendlyMessage() throws Exception {
        PageResponse<ArticleCardResponse> emptyPage = PageResponse.empty(0, 9);
        when(articlePublicService.getArticlePage(isNull(), isNull(), anyString(), anyInt(), anyInt()))
                .thenReturn(emptyPage);

        mockMvc.perform(get("/tin-tuc").param("keyword", "tu-khoa-khong-co"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/article_list"))
                .andExpect(content().string(containsString("Không tìm thấy bài viết nào phù hợp.")));
    }

    @Test
    void pagination_shouldRenderPreviousAndNextLinks_whenMultiplePagesExist() throws Exception {
        PageResponse<ArticleCardResponse> multiPage = PageResponse.<ArticleCardResponse>builder()
                .content(List.of(articleCard))
                .page(1)
                .size(9)
                .totalElements(25L)
                .totalPages(3)
                .hasNext(true)
                .hasPrevious(true)
                .isFirst(false)
                .isLast(false)
                .build();

        when(articlePublicService.getArticlePage(isNull(), isNull(), isNull(), eq(1), eq(9)))
                .thenReturn(multiPage);

        mockMvc.perform(get("/tin-tuc").param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(view().name("public/article_list"))
                .andExpect(content().string(containsString("Trang 2 / 3")))
                .andExpect(content().string(containsString("Trang trước")))
                .andExpect(content().string(containsString("Trang sau")))
                .andExpect(content().string(containsString("/tin-tuc?page=1")))
                .andExpect(content().string(containsString("/tin-tuc?page=3")));
    }
}
