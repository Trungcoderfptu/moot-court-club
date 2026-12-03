package com.mootcourtclub.web.controller.view.portal;

import com.mootcourtclub.web.config.MessageConfig;
import com.mootcourtclub.web.config.SecurityConfig;
import com.mootcourtclub.web.dto.portal.ArticleCardResponse;
import com.mootcourtclub.web.dto.portal.ArticleDetailResponse;
import com.mootcourtclub.web.dto.portal.CategoryResponse;
import com.mootcourtclub.web.dto.portal.ClubInfoResponse;
import com.mootcourtclub.web.dto.portal.PageResponse;
import com.mootcourtclub.web.dto.portal.PublicCommentResponse;
import com.mootcourtclub.web.dto.portal.TagResponse;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.exception.GlobalViewExceptionHandler;
import com.mootcourtclub.web.service.portal.ArticlePublicService;
import com.mootcourtclub.web.service.portal.ClubInfoService;
import com.mootcourtclub.web.service.portal.CommentPublicService;
import com.mootcourtclub.web.util.CommonConstants;
import com.mootcourtclub.web.util.PortalConstants;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(PublicArticleController.class)
@Import({SecurityConfig.class, MessageConfig.class, PortalLayoutModelAdvice.class, GlobalViewExceptionHandler.class})
class PublicArticleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ArticlePublicService articlePublicService;

    @MockitoBean
    private ClubInfoService clubInfoService;

    @MockitoBean
    private CommentPublicService commentPublicService;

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
        when(commentPublicService.getApprovedComments(any(), any())).thenReturn(PageResponse.empty(0, 20));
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

    @Test
    void articleDetail_firstVisitInSession_shouldIncrementViewCountAndRenderPage() throws Exception {
        ArticleDetailResponse detail = ArticleDetailResponse.builder()
                .id(101)
                .title("Hướng dẫn chuẩn bị hồ sơ Moot Court")
                .slug("huong-dan-chuan-bi-ho-so-moot-court")
                .summary("Tóm tắt kỹ năng")
                .content("<p>Chi tiết bài viết</p>")
                .thumbnailUrl("/images/placeholders/article-1.svg")
                .categoryId(1)
                .categoryName("Kỹ năng Tranh tụng")
                .categorySlug("ky-nang-tranh-tung")
                .publishedAt(LocalDateTime.of(2026, 11, 20, 10, 0))
                .viewCount(210)
                .metaDescription("Mô tả SEO bài viết")
                .tags(List.of(tag))
                .relatedArticles(List.of(articleCard))
                .build();

        when(articlePublicService.getArticleDetail("huong-dan-chuan-bi-ho-so-moot-court")).thenReturn(detail);

        MockHttpSession session = new MockHttpSession();

        mockMvc.perform(get("/tin-tuc/huong-dan-chuan-bi-ho-so-moot-court").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("public/article_detail"))
                .andExpect(model().attributeExists("article", "currentUrl", "ogImage", "commentsPage", "commentForm"))
                .andExpect(model().attribute("ogImage", containsString("http://localhost/images/placeholders/article-1.svg")))
                .andExpect(content().string(containsString("Hướng dẫn chuẩn bị hồ sơ Moot Court")))
                .andExpect(content().string(containsString("<p>Chi tiết bài viết</p>")))
                .andExpect(content().string(containsString("Sao chép liên kết")))
                .andExpect(content().string(containsString("https://www.facebook.com/sharer/sharer.php")));

        verify(articlePublicService).getArticleDetail("huong-dan-chuan-bi-ho-so-moot-court");
        verify(articlePublicService).incrementViewCount(101);

        @SuppressWarnings("unchecked")
        Set<Integer> viewedIds = (Set<Integer>) session.getAttribute(CommonConstants.SESSION_VIEWED_ARTICLES);
        assertNotNull(viewedIds);
        assertTrue(viewedIds.contains(101));
    }

    @Test
    void articleDetail_subsequentVisitInSameSession_shouldNotIncrementViewCount() throws Exception {
        ArticleDetailResponse detail = ArticleDetailResponse.builder()
                .id(101)
                .title("Hướng dẫn chuẩn bị hồ sơ Moot Court")
                .slug("huong-dan-chuan-bi-ho-so-moot-court")
                .summary("Tóm tắt kỹ năng")
                .content("<p>Chi tiết bài viết</p>")
                .thumbnailUrl("/images/placeholders/article-1.svg")
                .categoryId(1)
                .categoryName("Kỹ năng Tranh tụng")
                .categorySlug("ky-nang-tranh-tung")
                .publishedAt(LocalDateTime.of(2026, 11, 20, 10, 0))
                .viewCount(211)
                .tags(List.of(tag))
                .relatedArticles(List.of(articleCard))
                .build();

        when(articlePublicService.getArticleDetail("huong-dan-chuan-bi-ho-so-moot-court")).thenReturn(detail);

        MockHttpSession session = new MockHttpSession();
        Set<Integer> existingIds = ConcurrentHashMap.newKeySet();
        existingIds.add(101);
        session.setAttribute(CommonConstants.SESSION_VIEWED_ARTICLES, existingIds);

        mockMvc.perform(get("/tin-tuc/huong-dan-chuan-bi-ho-so-moot-court").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("public/article_detail"));

        verify(articlePublicService).getArticleDetail("huong-dan-chuan-bi-ho-so-moot-court");
        verify(articlePublicService, never()).incrementViewCount(anyInt());
    }

    @Test
    void articleDetail_shouldReturn404_whenSlugNotFoundOrNotPublished() throws Exception {
        when(articlePublicService.getArticleDetail("bai-khong-ton-tai"))
                .thenThrow(new AppException(PortalConstants.E_PUBLIC_ARTICLE_NOT_FOUND, HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/tin-tuc/bai-khong-ton-tai"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"))
                .andExpect(content().string(containsString("Bài viết bạn tìm kiếm không tồn tại hoặc chưa được xuất bản.")));
    }

    @Test
    void articleList_whenDatabaseErrorOccurs_shouldReturn500View() throws Exception {
        when(articlePublicService.getArticlePage(isNull(), isNull(), isNull(), eq(0), anyInt()))
                .thenThrow(new org.springframework.dao.DataAccessResourceFailureException("Simulated DB connection error"));

        mockMvc.perform(get("/tin-tuc"))
                .andExpect(status().isInternalServerError())
                .andExpect(view().name("error/500"))
                .andExpect(content().string(containsString("500 - Lỗi máy chủ nội bộ")))
                .andExpect(content().string(containsString("Quay về Trang chủ")))
                .andExpect(content().string(containsString("/lien-he")));
    }

    @Test
    void articleList_whenInvalidPageType_shouldReturn404InsteadOf500() throws Exception {
        mockMvc.perform(get("/tin-tuc").param("page", "abc"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"))
                .andExpect(content().string(containsString("404 - Không tìm thấy trang")));
    }

    @Test
    void articleDetail_whenCommentFieldErrorsFlashed_shouldRenderFieldErrorsAndInvalidClass() throws Exception {
        ArticleDetailResponse detail = ArticleDetailResponse.builder()
                .id(101)
                .title("Hướng dẫn chuẩn bị hồ sơ Moot Court")
                .slug("huong-dan-chuan-bi-ho-so-moot-court")
                .content("<p>Nội dung bài viết</p>")
                .categoryId(1)
                .categoryName("Kỹ năng Tranh tụng")
                .categorySlug("ky-nang-tranh-tung")
                .viewCount(5)
                .build();
        when(articlePublicService.getArticleDetail("huong-dan-chuan-bi-ho-so-moot-court")).thenReturn(detail);

        mockMvc.perform(get("/tin-tuc/huong-dan-chuan-bi-ho-so-moot-court")
                        .flashAttr(CommonConstants.FLASH_ERROR_MESSAGE, "Vui lòng nhập họ và tên.")
                        .flashAttr("commentFieldErrors", java.util.Map.of(
                                "authorName", "Vui lòng nhập họ và tên.",
                                "content", "Nội dung bình luận phải từ 5 đến 1000 ký tự."
                        )))
                .andExpect(status().isOk())
                .andExpect(view().name("public/article_detail"))
                .andExpect(model().attribute("activeMenu", "articles"))
                .andExpect(model().attribute("hideHeaderFlash", Boolean.TRUE))
                .andExpect(content().string(containsString("class=\"is-invalid\"")))
                .andExpect(content().string(containsString("comment-author-name-error")))
                .andExpect(content().string(containsString("comment-content-error")));

        String successBannerText = "Cảm ơn bạn đã gửi bình luận.";
        String htmlWithSuccess = mockMvc.perform(get("/tin-tuc/huong-dan-chuan-bi-ho-so-moot-court")
                        .flashAttr(CommonConstants.FLASH_SUCCESS_MESSAGE, successBannerText))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        int firstIdx = htmlWithSuccess.indexOf(successBannerText);
        assertTrue(firstIdx >= 0);
        assertEquals(-1, htmlWithSuccess.indexOf(successBannerText, firstIdx + 1));
    }

    // Hơn 20 bình luận đã duyệt thì trang mới có link phân trang (45 bình luận = 3 trang)

    @Test
    void articleDetail_firstCommentPage_shouldRenderOnlyNextLink() throws Exception {
        assertCommentPageLinks(1, List.of("/tin-tuc/bai-nhieu-binh-luan?commentPage=2#comments"));
    }

    @Test
    void articleDetail_middleCommentPage_shouldRenderPreviousAndNextLinks() throws Exception {
        assertCommentPageLinks(2, List.of(
                "/tin-tuc/bai-nhieu-binh-luan?commentPage=1#comments",
                "/tin-tuc/bai-nhieu-binh-luan?commentPage=3#comments"));
    }

    @Test
    void articleDetail_lastCommentPage_shouldRenderOnlyPreviousLink() throws Exception {
        assertCommentPageLinks(3, List.of("/tin-tuc/bai-nhieu-binh-luan?commentPage=2#comments"));
    }

    @Test
    void articleDetail_commentPageBeyondLast_shouldRedirectToLastPageWithoutCountingView() throws Exception {
        stubArticleWithComments(45, 98);

        mockMvc.perform(get("/tin-tuc/bai-nhieu-binh-luan").param("commentPage", "99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tin-tuc/bai-nhieu-binh-luan?commentPage=3#comments"));

        verify(articlePublicService, never()).incrementViewCount(anyInt());
    }

    @Test
    void articleDetail_hugeCommentPage_shouldKeepQueryOffsetInRangeAndRedirect() throws Exception {
        // offset = chỉ số trang * cỡ trang phải vừa kiểu int, nếu không truy vấn phân trang ném lỗi 500
        stubArticleWithComments(45, Integer.MAX_VALUE / PortalConstants.PUBLIC_COMMENT_PAGE_SIZE);

        mockMvc.perform(get("/tin-tuc/bai-nhieu-binh-luan").param("commentPage", String.valueOf(Integer.MAX_VALUE)))
                .andExpect(redirectedUrl("/tin-tuc/bai-nhieu-binh-luan?commentPage=3#comments"));
    }

    @Test
    void articleDetail_commentPageBelowOne_shouldRedirectToFirstPage() throws Exception {
        stubArticleWithComments(45, 0);

        for (String commentPage : List.of("0", "-5", String.valueOf(Integer.MIN_VALUE))) {
            mockMvc.perform(get("/tin-tuc/bai-nhieu-binh-luan").param("commentPage", commentPage))
                    .andExpect(redirectedUrl("/tin-tuc/bai-nhieu-binh-luan?commentPage=1#comments"));
        }
    }

    @Test
    void articleDetail_commentPageBeyondLastWithoutComments_shouldRenderEmptyStateInsteadOfRedirecting() throws Exception {
        stubArticleWithComments(0, 98);

        mockMvc.perform(get("/tin-tuc/bai-nhieu-binh-luan").param("commentPage", "99"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Chưa có bình luận nào được hiển thị.")));
    }

    private void stubArticleWithComments(int total, int pageIndex) {
        when(articlePublicService.getArticleDetail("bai-nhieu-binh-luan")).thenReturn(ArticleDetailResponse.builder()
                .id(102)
                .title("Bài nhiều bình luận")
                .slug("bai-nhieu-binh-luan")
                .content("<p>Nội dung bài viết</p>")
                .categoryId(1)
                .categoryName("Kỹ năng Tranh tụng")
                .categorySlug("ky-nang-tranh-tung")
                .viewCount(1)
                .build());
        PublicCommentResponse comment = PublicCommentResponse.builder()
                .id(1)
                .authorName("Người đọc")
                .content("Bình luận đã duyệt")
                .createdAt(LocalDateTime.of(2026, 12, 1, 9, 0))
                .build();
        int size = PortalConstants.PUBLIC_COMMENT_PAGE_SIZE;
        int onThisPage = (int) Math.max(0, Math.min(size, total - (long) pageIndex * size));
        Page<PublicCommentResponse> springPage = new PageImpl<>(
                Collections.nCopies(onThisPage, comment), PageRequest.of(pageIndex, size), total);
        when(commentPublicService.getApprovedComments(eq(102), eq(PageRequest.of(pageIndex, size))))
                .thenReturn(PageResponse.from(springPage));
    }

    private void assertCommentPageLinks(int commentPage, List<String> expectedLinks) throws Exception {
        stubArticleWithComments(45, commentPage - 1);

        String html = mockMvc.perform(get("/tin-tuc/bai-nhieu-binh-luan").param("commentPage", String.valueOf(commentPage)))
                .andExpect(status().isOk())
                .andExpect(view().name("public/article_detail"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Document document = Jsoup.parse(html);
        assertEquals("Trang " + commentPage + " / 3",
                document.selectFirst(".comment-pagination .pagination__status").text());
        assertEquals(expectedLinks, document.select(".comment-pagination a.pagination__link").eachAttr("href"));
    }
    // Số trang của danh sách tin: ngoài khoảng hợp lệ thì chuyển hướng (25 bài = 3 trang)

    @Test
    void articleList_pageOutOfRange_shouldRedirectToNearestValidPage() throws Exception {
        when(articlePublicService.getArticlePage(isNull(), isNull(), isNull(), anyInt(), anyInt()))
                .thenReturn(articlePageOf(25));

        mockMvc.perform(get("/tin-tuc").param("page", "99")).andExpect(redirectedUrl("/tin-tuc?page=3"));
        mockMvc.perform(get("/tin-tuc").param("page", "4")).andExpect(redirectedUrl("/tin-tuc?page=3"));
        mockMvc.perform(get("/tin-tuc").param("page", "0")).andExpect(redirectedUrl("/tin-tuc?page=1"));
        mockMvc.perform(get("/tin-tuc").param("page", "-7")).andExpect(redirectedUrl("/tin-tuc?page=1"));
        mockMvc.perform(get("/tin-tuc").param("page", String.valueOf(Integer.MIN_VALUE)))
                .andExpect(redirectedUrl("/tin-tuc?page=1"));
    }

    @Test
    void articleList_hugePage_shouldKeepQueryOffsetInRange() throws Exception {
        when(articlePublicService.getArticlePage(isNull(), isNull(), isNull(), anyInt(), anyInt()))
                .thenReturn(articlePageOf(25));

        mockMvc.perform(get("/tin-tuc").param("page", String.valueOf(Integer.MAX_VALUE)))
                .andExpect(redirectedUrl("/tin-tuc?page=3"));

        verify(articlePublicService).getArticlePage(null, null, null,
                Integer.MAX_VALUE / PortalConstants.PUBLIC_ARTICLE_PAGE_SIZE, PortalConstants.PUBLIC_ARTICLE_PAGE_SIZE);
    }

    @Test
    void filteredLists_pageOutOfRange_shouldRedirectAndKeepFilter() throws Exception {
        when(articlePublicService.getCategoryBySlug("ky-nang-tranh-tung")).thenReturn(category);
        when(articlePublicService.getTagBySlug("moot-court")).thenReturn(tag);
        when(articlePublicService.getArticlePage(any(), any(), any(), anyInt(), anyInt())).thenReturn(articlePageOf(25));

        mockMvc.perform(get("/tin-tuc").param("keyword", "moot").param("page", "99"))
                .andExpect(redirectedUrl("/tin-tuc?keyword=moot&page=3"));
        mockMvc.perform(get("/danh-muc/ky-nang-tranh-tung").param("page", "99"))
                .andExpect(redirectedUrl("/danh-muc/ky-nang-tranh-tung?page=3"));
        mockMvc.perform(get("/the/moot-court").param("page", "-1"))
                .andExpect(redirectedUrl("/the/moot-court?page=1"));
    }

    @Test
    void articleList_pageBeyondEmptyResult_shouldRenderEmptyStateInsteadOfRedirecting() throws Exception {
        when(articlePublicService.getArticlePage(isNull(), isNull(), isNull(), anyInt(), anyInt()))
                .thenReturn(PageResponse.empty(98, 9));

        mockMvc.perform(get("/tin-tuc").param("page", "99"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Không tìm thấy bài viết nào phù hợp.")));
    }

    private PageResponse<ArticleCardResponse> articlePageOf(int total) {
        return PageResponse.from(new PageImpl<>(Collections.<ArticleCardResponse>emptyList(),
                PageRequest.of(98, PortalConstants.PUBLIC_ARTICLE_PAGE_SIZE), total));
    }
}
