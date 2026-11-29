package com.mootcourtclub.web.service.portal;

import com.mootcourtclub.web.dto.portal.ArticleCardResponse;
import com.mootcourtclub.web.dto.portal.CategoryResponse;
import com.mootcourtclub.web.dto.portal.PageResponse;
import com.mootcourtclub.web.dto.portal.TagResponse;
import com.mootcourtclub.web.entity.Article;
import com.mootcourtclub.web.entity.ArticleStatus;
import com.mootcourtclub.web.entity.Category;
import com.mootcourtclub.web.entity.Tag;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.ArticleRepository;
import com.mootcourtclub.web.repository.CategoryRepository;
import com.mootcourtclub.web.repository.TagRepository;
import com.mootcourtclub.web.util.PortalConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArticlePublicServiceTest {

    @Mock
    private ArticleRepository articleRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private TagRepository tagRepository;

    @InjectMocks
    private ArticlePublicService articlePublicService;

    private Category category;
    private Tag tag;
    private Article article1;
    private Article article2;

    @BeforeEach
    void setUp() {
        category = Category.builder()
                .id(1)
                .name("Kỹ năng Tranh tụng")
                .slug("ky-nang-tranh-tung")
                .description("Bài viết chuyên môn tranh tụng")
                .displayOrder(1)
                .build();

        tag = Tag.builder()
                .id(10)
                .name("Moot Court")
                .slug("moot-court")
                .build();

        article1 = Article.builder()
                .id(101)
                .title("Hướng dẫn tranh tụng Moot Court 2026")
                .slug("huong-dan-tranh-tung-moot-court-2026")
                .summary("Tóm tắt hướng dẫn kỹ năng tranh tụng")
                .thumbnailUrl("/images/placeholders/article-1.svg")
                .category(category)
                .status(ArticleStatus.PUBLISHED)
                .isFeatured(true)
                .viewCount(150)
                .publishedAt(LocalDateTime.of(2026, 11, 25, 9, 0))
                .build();

        article2 = Article.builder()
                .id(102)
                .title("Kỹ năng viết bản biện hộ")
                .slug("ky-nang-viet-ban-bien-ho")
                .summary("Tổng hợp các lưu ý quan trọng khi nộp memorial")
                .thumbnailUrl("/images/placeholders/article-2.svg")
                .category(category)
                .status(ArticleStatus.PUBLISHED)
                .isFeatured(false)
                .viewCount(85)
                .publishedAt(LocalDateTime.of(2026, 11, 24, 14, 30))
                .build();
    }

    @Test
    @SuppressWarnings("unchecked")
    void getArticlePage_shouldFilterAndMapSuccessfully_whenFiltersAreValid() {
        when(categoryRepository.findBySlug("ky-nang-tranh-tung")).thenReturn(Optional.of(category));
        when(tagRepository.findBySlug("moot-court")).thenReturn(Optional.of(tag));

        Page<Article> mockPage = new PageImpl<>(List.of(article1), PageRequest.of(0, 9), 1L);
        when(articleRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(mockPage);

        PageResponse<ArticleCardResponse> result = articlePublicService.getArticlePage(
                "ky-nang-tranh-tung",
                "moot-court",
                "tranh tụng",
                0,
                9
        );

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(0, result.getPage());
        assertEquals(1, result.getCurrentPage());
        assertEquals(9, result.getSize());
        assertEquals(1L, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
        assertFalse(result.isHasNext());
        assertFalse(result.isHasPrevious());
        assertTrue(result.isFirst());
        assertTrue(result.isLast());

        ArticleCardResponse card = result.getContent().get(0);
        assertEquals(101, card.getId());
        assertEquals("Hướng dẫn tranh tụng Moot Court 2026", card.getTitle());
        assertEquals("huong-dan-tranh-tung-moot-court-2026", card.getSlug());
        assertEquals("Tóm tắt hướng dẫn kỹ năng tranh tụng", card.getSummary());
        assertEquals("/images/placeholders/article-1.svg", card.getThumbnailUrl());
        assertEquals("Kỹ năng Tranh tụng", card.getCategoryName());
        assertEquals("ky-nang-tranh-tung", card.getCategorySlug());
        assertEquals(150, card.getViewCount());
        assertNotNull(card.getPublishedAt());

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(articleRepository).findAll(any(Specification.class), pageableCaptor.capture());
        Pageable capturedPageable = pageableCaptor.getValue();
        assertEquals(0, capturedPageable.getPageNumber());
        assertEquals(9, capturedPageable.getPageSize());
        Sort expectedSort = Sort.by(Sort.Order.desc("publishedAt"), Sort.Order.desc("id"));
        assertEquals(expectedSort, capturedPageable.getSort());
    }

    @Test
    void getArticlePage_shouldReturnEmptyPageResponse_whenCategorySlugDoesNotExist() {
        when(categoryRepository.findBySlug("slug-khong-ton-tai")).thenReturn(Optional.empty());

        PageResponse<ArticleCardResponse> result = articlePublicService.getArticlePage(
                "slug-khong-ton-tai",
                null,
                null,
                1,
                9
        );

        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());
        assertEquals(1, result.getPage());
        assertEquals(2, result.getCurrentPage());
        assertEquals(9, result.getSize());
        assertEquals(0L, result.getTotalElements());
        assertEquals(0, result.getTotalPages());
        assertFalse(result.isHasNext());
        assertFalse(result.isHasPrevious());

        verify(articleRepository, never()).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void getArticlePage_shouldReturnEmptyPageResponse_whenTagSlugDoesNotExist() {
        when(tagRepository.findBySlug("tag-khong-ton-tai")).thenReturn(Optional.empty());

        PageResponse<ArticleCardResponse> result = articlePublicService.getArticlePage(
                null,
                "tag-khong-ton-tai",
                null,
                0,
                0
        );

        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());
        assertEquals(0, result.getPage());
        assertEquals(PortalConstants.PUBLIC_ARTICLE_PAGE_SIZE, result.getSize());
        assertEquals(0L, result.getTotalElements());

        verify(articleRepository, never()).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    @SuppressWarnings("unchecked")
    void getArticlePage_shouldNormalizeNegativePageAndZeroSize() {
        Page<Article> mockPage = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, PortalConstants.PUBLIC_ARTICLE_PAGE_SIZE), 0L);
        when(articleRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(mockPage);

        PageResponse<ArticleCardResponse> result = articlePublicService.getArticlePage(
                null,
                null,
                null,
                -5,
                0
        );

        assertNotNull(result);
        assertEquals(0, result.getPage());
        assertEquals(PortalConstants.PUBLIC_ARTICLE_PAGE_SIZE, result.getSize());

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(articleRepository).findAll(any(Specification.class), pageableCaptor.capture());
        assertEquals(0, pageableCaptor.getValue().getPageNumber());
        assertEquals(PortalConstants.PUBLIC_ARTICLE_PAGE_SIZE, pageableCaptor.getValue().getPageSize());
    }

    @Test
    void getFeaturedArticles_shouldReturnMappedList_whenArticlesExist() {
        Page<Article> featuredPage = new PageImpl<>(List.of(article1), PageRequest.of(0, 3), 1L);
        when(articleRepository.findByStatusAndIsFeaturedTrueOrderByPublishedAtDesc(
                eq(ArticleStatus.PUBLISHED),
                any(Pageable.class)
        )).thenReturn(featuredPage);

        List<ArticleCardResponse> results = articlePublicService.getFeaturedArticles(3);

        assertEquals(1, results.size());
        ArticleCardResponse first = results.get(0);
        assertEquals(101, first.getId());
        assertEquals("Hướng dẫn tranh tụng Moot Court 2026", first.getTitle());
        assertEquals("Kỹ năng Tranh tụng", first.getCategoryName());
    }

    @Test
    void getFeaturedArticles_noArgs_shouldUseDefaultHomeLimit() {
        Page<Article> featuredPage = new PageImpl<>(List.of(article1), PageRequest.of(0, PortalConstants.HOME_FEATURED_ARTICLE_LIMIT), 1L);
        when(articleRepository.findByStatusAndIsFeaturedTrueOrderByPublishedAtDesc(
                eq(ArticleStatus.PUBLISHED),
                any(Pageable.class)
        )).thenReturn(featuredPage);

        List<ArticleCardResponse> results = articlePublicService.getFeaturedArticles();

        assertEquals(1, results.size());
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(articleRepository).findByStatusAndIsFeaturedTrueOrderByPublishedAtDesc(eq(ArticleStatus.PUBLISHED), captor.capture());
        assertEquals(PortalConstants.HOME_FEATURED_ARTICLE_LIMIT, captor.getValue().getPageSize());
    }

    @Test
    void getLatestArticles_shouldReturnMappedList_whenArticlesExist() {
        Page<Article> latestPage = new PageImpl<>(List.of(article1, article2), PageRequest.of(0, 6), 2L);
        when(articleRepository.findByStatusOrderByPublishedAtDesc(
                eq(ArticleStatus.PUBLISHED),
                any(Pageable.class)
        )).thenReturn(latestPage);

        List<ArticleCardResponse> results = articlePublicService.getLatestArticles(6);

        assertEquals(2, results.size());
        assertEquals(101, results.get(0).getId());
        assertEquals(102, results.get(1).getId());
    }

    @Test
    void getLatestArticles_noArgs_shouldUseDefaultHomeLimit() {
        Page<Article> latestPage = new PageImpl<>(List.of(article1, article2), PageRequest.of(0, PortalConstants.HOME_LATEST_ARTICLE_LIMIT), 2L);
        when(articleRepository.findByStatusOrderByPublishedAtDesc(
                eq(ArticleStatus.PUBLISHED),
                any(Pageable.class)
        )).thenReturn(latestPage);

        List<ArticleCardResponse> results = articlePublicService.getLatestArticles();

        assertEquals(2, results.size());
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(articleRepository).findByStatusOrderByPublishedAtDesc(eq(ArticleStatus.PUBLISHED), captor.capture());
        assertEquals(PortalConstants.HOME_LATEST_ARTICLE_LIMIT, captor.getValue().getPageSize());
    }

    @Test
    void getActiveCategories_shouldReturnMappedListInOrder() {
        Category cat2 = Category.builder()
                .id(2)
                .name("Nghiên cứu Pháp lý")
                .slug("nghien-cuu-phap-ly")
                .description("Phân tích án lệ và nghiên cứu")
                .displayOrder(2)
                .build();

        when(categoryRepository.findAllByOrderByDisplayOrderAscNameAsc()).thenReturn(List.of(category, cat2));

        List<CategoryResponse> results = articlePublicService.getActiveCategories();

        assertEquals(2, results.size());
        assertEquals("Kỹ năng Tranh tụng", results.get(0).getName());
        assertEquals("ky-nang-tranh-tung", results.get(0).getSlug());
        assertEquals("Nghiên cứu Pháp lý", results.get(1).getName());
        assertEquals("nghien-cuu-phap-ly", results.get(1).getSlug());

        verify(categoryRepository).findAllByOrderByDisplayOrderAscNameAsc();
    }

    @Test
    void getAllTags_shouldReturnMappedListInOrder() {
        Tag tag2 = Tag.builder().id(11).name("Bản biện hộ").slug("ban-bien-ho").build();
        when(tagRepository.findAllByOrderByNameAsc()).thenReturn(List.of(tag2, tag));

        List<TagResponse> results = articlePublicService.getAllTags();

        assertEquals(2, results.size());
        assertEquals("Bản biện hộ", results.get(0).getName());
        assertEquals("ban-bien-ho", results.get(0).getSlug());
        assertEquals("Moot Court", results.get(1).getName());
        assertEquals("moot-court", results.get(1).getSlug());

        verify(tagRepository).findAllByOrderByNameAsc();
    }

    @Test
    void getCategoryBySlug_shouldReturnCategoryResponse_whenSlugExists() {
        when(categoryRepository.findBySlug("ky-nang-tranh-tung")).thenReturn(Optional.of(category));

        CategoryResponse result = articlePublicService.getCategoryBySlug("ky-nang-tranh-tung");

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Kỹ năng Tranh tụng", result.getName());
        assertEquals("ky-nang-tranh-tung", result.getSlug());
        assertEquals("Bài viết chuyên môn tranh tụng", result.getDescription());
    }

    @Test
    void getCategoryBySlug_shouldThrowNotFoundException_whenSlugDoesNotExist() {
        when(categoryRepository.findBySlug("khong-ton-tai")).thenReturn(Optional.empty());

        AppException ex = assertThrows(AppException.class, () -> articlePublicService.getCategoryBySlug("khong-ton-tai"));

        assertEquals(PortalConstants.E_PUBLIC_CATEGORY_NOT_FOUND, ex.getErrorCode());
        assertEquals(HttpStatus.NOT_FOUND, ex.getHttpStatus());
    }

    @Test
    void getCategoryBySlug_shouldThrowNotFoundException_whenSlugIsBlankOrNull() {
        AppException exNull = assertThrows(AppException.class, () -> articlePublicService.getCategoryBySlug(null));
        assertEquals(PortalConstants.E_PUBLIC_CATEGORY_NOT_FOUND, exNull.getErrorCode());

        AppException exBlank = assertThrows(AppException.class, () -> articlePublicService.getCategoryBySlug("   "));
        assertEquals(PortalConstants.E_PUBLIC_CATEGORY_NOT_FOUND, exBlank.getErrorCode());
    }

    @Test
    void getTagBySlug_shouldReturnTagResponse_whenSlugExists() {
        when(tagRepository.findBySlug("moot-court")).thenReturn(Optional.of(tag));

        TagResponse result = articlePublicService.getTagBySlug("moot-court");

        assertNotNull(result);
        assertEquals(10, result.getId());
        assertEquals("Moot Court", result.getName());
        assertEquals("moot-court", result.getSlug());
    }

    @Test
    void getTagBySlug_shouldThrowNotFoundException_whenSlugDoesNotExist() {
        when(tagRepository.findBySlug("khong-ton-tai")).thenReturn(Optional.empty());

        AppException ex = assertThrows(AppException.class, () -> articlePublicService.getTagBySlug("khong-ton-tai"));

        assertEquals(PortalConstants.E_PUBLIC_TAG_NOT_FOUND, ex.getErrorCode());
        assertEquals(HttpStatus.NOT_FOUND, ex.getHttpStatus());
    }

    @Test
    void getTagBySlug_shouldThrowNotFoundException_whenSlugIsBlankOrNull() {
        AppException exNull = assertThrows(AppException.class, () -> articlePublicService.getTagBySlug(null));
        assertEquals(PortalConstants.E_PUBLIC_TAG_NOT_FOUND, exNull.getErrorCode());

        AppException exBlank = assertThrows(AppException.class, () -> articlePublicService.getTagBySlug("   "));
        assertEquals(PortalConstants.E_PUBLIC_TAG_NOT_FOUND, exBlank.getErrorCode());
    }
}
