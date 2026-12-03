package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.AdminArticleRowResponse;
import com.mootcourtclub.web.dto.admin.ArticleSaveRequest;
import com.mootcourtclub.web.entity.AdminUser;
import com.mootcourtclub.web.entity.Article;
import com.mootcourtclub.web.entity.ArticleStatus;
import com.mootcourtclub.web.entity.ArticleTag;
import com.mootcourtclub.web.entity.Category;
import com.mootcourtclub.web.entity.Tag;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.AdminUserRepository;
import com.mootcourtclub.web.repository.ArticleRepository;
import com.mootcourtclub.web.repository.ArticleTagRepository;
import com.mootcourtclub.web.repository.CategoryRepository;
import com.mootcourtclub.web.repository.CommentRepository;
import com.mootcourtclub.web.repository.TagRepository;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArticleAdminServiceTest {

    @Mock
    private ArticleRepository articleRepository;

    @Mock
    private ArticleTagRepository articleTagRepository;

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private TagRepository tagRepository;

    @Mock
    private AdminUserRepository adminUserRepository;

    @Mock
    private org.springframework.context.ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private ArticleAdminService articleAdminService;

    private Category category;
    private AdminUser author;

    @BeforeEach
    void setUp() {
        category = Category.builder().id(1).name("Kỹ năng Tranh tụng").slug("ky-nang-tranh-tung").build();
        author = AdminUser.builder().id(1).username("admin").fullName("Quản trị viên").build();
    }

    @Test
    @SuppressWarnings("unchecked")
    void getArticlePage_shouldFilterAndMapRowsSafely() {
        Article article = Article.builder()
                .id(10)
                .title("Kỹ năng Moot Court")
                .slug("ky-nang-moot-court")
                .category(category)
                .author(author)
                .status(ArticleStatus.PUBLISHED)
                .isFeatured(true)
                .viewCount(42)
                .publishedAt(LocalDateTime.of(2026, 11, 20, 10, 0))
                .createdAt(LocalDateTime.of(2026, 11, 19, 10, 0))
                .build();

        when(articleRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(article)));

        Page<AdminArticleRowResponse> page = articleAdminService.getArticlePage(1, "published", "Moot", -1, 10);

        assertEquals(1, page.getTotalElements());
        AdminArticleRowResponse row = page.getContent().get(0);
        assertEquals("Kỹ năng Moot Court", row.getTitle());
        assertEquals("Kỹ năng Tranh tụng", row.getCategoryName());
        assertEquals("Quản trị viên", row.getAuthorName());
        assertEquals(ArticleStatus.PUBLISHED, row.getStatus());
    }

    @Test
    void getArticlePage_shouldThrowE113WhenStatusInvalid() {
        AppException ex = assertThrows(
                AppException.class,
                () -> articleAdminService.getArticlePage(null, "UNKNOWN_STATUS", "", 0, 10)
        );
        assertEquals(AdminConstants.E_INVALID_ARTICLE_STATUS, ex.getErrorCode());
    }

    @Test
    void createArticle_shouldAutoSlugSanitizeXssAssignAuthorAndSaveTags() {
        Tag tag1 = Tag.builder().id(1).name("Moot").slug("moot").build();
        Tag tag2 = Tag.builder().id(2).name("Tranh tụng").slug("tranh-tung").build();

        ArticleSaveRequest req = ArticleSaveRequest.builder()
                .title("Phiên tòa Giả định 2026")
                .slug("  ")
                .summary("Tóm tắt")
                .content("<p onclick=\"alert(1)\">Nội dung bài viết</p><script>alert(1)</script>")
                .thumbnailUrl("/uploads/articles/cover.png")
                .categoryId(1)
                .tagIds(List.of(1, 2, 1))
                .status("PUBLISHED")
                .isFeatured(true)
                .build();

        when(adminUserRepository.findByUsername("admin")).thenReturn(Optional.of(author));
        when(articleRepository.existsBySlug("phien-toa-gia-dinh-2026")).thenReturn(false);
        when(categoryRepository.findById(1)).thenReturn(Optional.of(category));
        when(tagRepository.findByIdIn(Set.of(1, 2))).thenReturn(List.of(tag1, tag2));
        when(articleRepository.save(any(Article.class))).thenAnswer(inv -> {
            Article a = inv.getArgument(0);
            a.setId(77);
            return a;
        });

        Integer createdId = articleAdminService.createArticle(req, "admin");

        assertEquals(77, createdId);
        ArgumentCaptor<Article> articleCaptor = ArgumentCaptor.forClass(Article.class);
        verify(articleRepository).save(articleCaptor.capture());
        Article saved = articleCaptor.getValue();
        assertEquals("phien-toa-gia-dinh-2026", saved.getSlug());
        assertEquals(author, saved.getAuthor());
        assertNotNull(saved.getPublishedAt());
        assertFalse(saved.getContent().contains("<script"));
        assertFalse(saved.getContent().contains("onclick"));
        assertTrue(saved.getContent().contains("Nội dung bài viết"));

        verify(articleTagRepository).saveAll(anyList());
    }

    @Test
    void createArticle_shouldRejectEmptyQuillHtmlAndMissingTagsAndDuplicateSlug() {
        when(adminUserRepository.findByUsername("admin")).thenReturn(Optional.of(author));

        ArticleSaveRequest emptyQuillReq = ArticleSaveRequest.builder()
                .title("Tiêu đề")
                .content("<p><br></p>")
                .categoryId(1)
                .status("DRAFT")
                .build();
        AppException emptyContentEx = assertThrows(
                AppException.class,
                () -> articleAdminService.createArticle(emptyQuillReq, "admin")
        );
        assertEquals(CommonConstants.E_REQUIRED_FIELD, emptyContentEx.getErrorCode());

        ArticleSaveRequest dupSlugReq = ArticleSaveRequest.builder()
                .title("Tiêu đề trùng")
                .slug("slug-da-ton-tai")
                .content("<p>Có nội dung</p>")
                .categoryId(1)
                .status("DRAFT")
                .build();
        when(articleRepository.existsBySlug("slug-da-ton-tai")).thenReturn(true);
        AppException dupEx = assertThrows(
                AppException.class,
                () -> articleAdminService.createArticle(dupSlugReq, "admin")
        );
        assertEquals(AdminConstants.E_ARTICLE_SLUG_EXISTS, dupEx.getErrorCode());

        ArticleSaveRequest missingTagReq = ArticleSaveRequest.builder()
                .title("Tiêu đề mới")
                .content("<p>Có nội dung</p>")
                .categoryId(1)
                .tagIds(List.of(1, 999))
                .status("DRAFT")
                .build();
        when(articleRepository.existsBySlug("tieu-de-moi")).thenReturn(false);
        when(categoryRepository.findById(1)).thenReturn(Optional.of(category));
        when(articleRepository.save(any(Article.class))).thenAnswer(inv -> {
            Article a = inv.getArgument(0);
            a.setId(88);
            return a;
        });
        when(tagRepository.findByIdIn(Set.of(1, 999))).thenReturn(List.of(Tag.builder().id(1).build()));

        AppException tagEx = assertThrows(
                AppException.class,
                () -> articleAdminService.createArticle(missingTagReq, "admin")
        );
        assertEquals(AdminConstants.E_TAG_NOT_FOUND, tagEx.getErrorCode());
        verify(articleTagRepository, never()).saveAll(anyList());
    }

    @Test
    void updateArticle_shouldExcludeSelfOnSlugCheckPreserveAuthorAndFlushBeforeResyncTags() {
        LocalDateTime originalPublishedAt = LocalDateTime.of(2026, 11, 10, 9, 0);
        Article existing = Article.builder()
                .id(12)
                .title("Bài cũ")
                .slug("bai-cu")
                .content("<p>Cũ</p>")
                .category(category)
                .author(author)
                .status(ArticleStatus.PUBLISHED)
                .publishedAt(originalPublishedAt)
                .build();

        Tag tag2 = Tag.builder().id(2).name("Tag 2").slug("tag-2").build();
        ArticleSaveRequest updateReq = ArticleSaveRequest.builder()
                .id(12)
                .title("Bài đã sửa")
                .slug("bai-cu")
                .content("<p>Nội dung mới</p>")
                .categoryId(1)
                .tagIds(List.of(2))
                .status("PUBLISHED")
                .isFeatured(true)
                .build();

        when(articleRepository.findWithRelationsById(12)).thenReturn(Optional.of(existing));
        when(articleRepository.existsBySlugAndIdNot("bai-cu", 12)).thenReturn(false);
        when(categoryRepository.findById(1)).thenReturn(Optional.of(category));
        when(articleRepository.save(existing)).thenReturn(existing);
        when(tagRepository.findByIdIn(Set.of(2))).thenReturn(List.of(tag2));

        articleAdminService.updateArticle(12, updateReq);

        assertEquals("Bài đã sửa", existing.getTitle());
        assertEquals(author, existing.getAuthor());
        assertEquals(originalPublishedAt, existing.getPublishedAt());

        InOrder order = inOrder(articleTagRepository);
        order.verify(articleTagRepository).deleteByIdArticleId(12);
        order.verify(articleTagRepository).flush();
        order.verify(articleTagRepository).saveAll(anyList());
    }

    @Test
    void changeStatus_shouldSetPublishedAtOnceAndPreserveOriginalOnRepublish() {
        Article article = Article.builder()
                .id(5)
                .title("Bản nháp")
                .slug("ban-nhap")
                .category(category)
                .author(author)
                .status(ArticleStatus.DRAFT)
                .publishedAt(null)
                .build();

        when(articleRepository.findById(5)).thenReturn(Optional.of(article));

        articleAdminService.changeStatus(5, "PUBLISHED");
        LocalDateTime originalPublishedAt = article.getPublishedAt();
        assertEquals(ArticleStatus.PUBLISHED, article.getStatus());
        assertNotNull(originalPublishedAt);

        articleAdminService.changeStatus(5, "HIDDEN");
        assertEquals(ArticleStatus.HIDDEN, article.getStatus());
        assertEquals(originalPublishedAt, article.getPublishedAt());

        articleAdminService.changeStatus(5, "PUBLISHED");
        assertEquals(ArticleStatus.PUBLISHED, article.getStatus());
        assertEquals(originalPublishedAt, article.getPublishedAt());
    }

    @Test
    void deleteArticle_shouldDeleteArticleTagsAndCommentsBeforeDeletingArticle() {
        Article article = Article.builder().id(8).title("Xóa thử").slug("xoa-thu").build();
        when(articleRepository.findById(8)).thenReturn(Optional.of(article));

        articleAdminService.deleteArticle(8);

        InOrder order = inOrder(articleTagRepository, commentRepository, articleRepository);
        order.verify(articleTagRepository).deleteByIdArticleId(8);
        order.verify(commentRepository).deleteByArticleId(8);
        order.verify(articleRepository).delete(article);
    }

    @Test
    void deleteArticle_shouldThrowE111WhenMissing() {
        when(articleRepository.findById(404)).thenReturn(Optional.empty());
        AppException ex = assertThrows(AppException.class, () -> articleAdminService.deleteArticle(404));
        assertEquals(AdminConstants.E_ARTICLE_NOT_FOUND, ex.getErrorCode());
        verify(articleRepository, never()).delete(any(Article.class));
    }
    @Test
    @SuppressWarnings("unchecked")
    void getArticlePage_hugePage_shouldKeepQueryOffsetInRange() {
        when(articleRepository.findAll(any(org.springframework.data.jpa.domain.Specification.class),
                any(org.springframework.data.domain.Pageable.class))).thenReturn(org.springframework.data.domain.Page.empty());

        articleAdminService.getArticlePage(null, null, null, Integer.MAX_VALUE, 10);

        org.mockito.ArgumentCaptor<org.springframework.data.domain.Pageable> captor =
                org.mockito.ArgumentCaptor.forClass(org.springframework.data.domain.Pageable.class);
        verify(articleRepository).findAll(any(org.springframework.data.jpa.domain.Specification.class), captor.capture());
        assertEquals(Integer.MAX_VALUE / 10, captor.getValue().getPageNumber());
    }
}
