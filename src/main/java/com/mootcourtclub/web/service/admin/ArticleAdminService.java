package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.AdminArticleRowResponse;
import com.mootcourtclub.web.dto.admin.ArticleSaveRequest;
import com.mootcourtclub.web.entity.AdminUser;
import com.mootcourtclub.web.entity.Article;
import com.mootcourtclub.web.entity.ArticleStatus;
import com.mootcourtclub.web.entity.ArticleTag;
import com.mootcourtclub.web.entity.ArticleTagId;
import com.mootcourtclub.web.entity.Category;
import com.mootcourtclub.web.entity.Tag;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.AdminUserRepository;
import com.mootcourtclub.web.repository.ArticleRepository;
import com.mootcourtclub.web.repository.ArticleTagRepository;
import com.mootcourtclub.web.repository.CategoryRepository;
import com.mootcourtclub.web.repository.CommentRepository;
import com.mootcourtclub.web.repository.TagRepository;
import com.mootcourtclub.web.service.MenuChangedEvent;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.PageIndexUtil;
import com.mootcourtclub.web.util.CommonConstants;
import com.mootcourtclub.web.util.HtmlSanitizerUtil;
import com.mootcourtclub.web.util.SlugUtil;
import com.mootcourtclub.web.util.Validator;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ArticleAdminService {

    private static final int MAX_TITLE_LENGTH = 255;
    private static final int MAX_SLUG_LENGTH = 255;
    private static final int MAX_SUMMARY_LENGTH = 500;
    private static final int MAX_URL_LENGTH = 500;
    private static final int MAX_META_DESCRIPTION_LENGTH = 300;

    private final ArticleRepository articleRepository;
    private final ArticleTagRepository articleTagRepository;
    private final CommentRepository commentRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final AdminUserRepository adminUserRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public Page<AdminArticleRowResponse> getArticlePage(
            Integer categoryId,
            String statusParam,
            String keyword,
            int page,
            int size
    ) {
        ArticleStatus parsedStatus = parseOptionalStatus(statusParam);
        String normalizedKeyword = normalizeKeyword(keyword);

        int safeSize = (size <= 0)
                ? AdminConstants.DEFAULT_ADMIN_PAGE_SIZE
                : Math.min(size, AdminConstants.MAX_ADMIN_PAGE_SIZE);
        int safePage = PageIndexUtil.toQueryIndex(page, safeSize);

        Pageable pageable = PageRequest.of(
                safePage,
                safeSize,
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"))
        );
        Specification<Article> spec = buildFilterSpecification(categoryId, parsedStatus, normalizedKeyword);

        return articleRepository.findAll(spec, pageable).map(this::toRowResponse);
    }

    @Transactional(readOnly = true)
    public ArticleSaveRequest getArticleFormById(Integer id) {
        if (id == null) {
            throw new AppException(AdminConstants.E_ARTICLE_NOT_FOUND, HttpStatus.NOT_FOUND);
        }
        Article article = articleRepository.findWithRelationsById(id)
                .orElseThrow(() -> new AppException(AdminConstants.E_ARTICLE_NOT_FOUND, HttpStatus.NOT_FOUND));

        List<Integer> tagIds = articleTagRepository.findWithTagByArticleId(article.getId())
                .stream()
                .map(at -> at.getTag().getId())
                .toList();

        return ArticleSaveRequest.builder()
                .id(article.getId())
                .title(article.getTitle())
                .slug(article.getSlug())
                .summary(article.getSummary())
                .content(article.getContent())
                .thumbnailUrl(article.getThumbnailUrl())
                .categoryId(article.getCategory() != null ? article.getCategory().getId() : null)
                .tagIds(new ArrayList<>(tagIds))
                .status(article.getStatus() != null ? article.getStatus().name() : ArticleStatus.DRAFT.name())
                .isFeatured(Boolean.TRUE.equals(article.getIsFeatured()))
                .metaDescription(article.getMetaDescription())
                .build();
    }

    @Transactional
    public Integer createArticle(ArticleSaveRequest request, String authorUsername) {
        if (request == null) {
            throw new AppException(CommonConstants.E_VALIDATION_FAILED, HttpStatus.BAD_REQUEST);
        }
        AdminUser author = adminUserRepository.findByUsername(authorUsername)
                .orElseThrow(() -> new AppException(CommonConstants.E_ACCESS_DENIED, HttpStatus.FORBIDDEN));

        Article article = new Article();
        article.setAuthor(author);
        applyAndValidateArticle(article, request, null);

        Article saved = articleRepository.save(article);
        syncArticleTags(saved, request.getTagIds(), false);
        return saved.getId();
    }

    @Transactional
    public void updateArticle(Integer id, ArticleSaveRequest request) {
        if (request == null) {
            throw new AppException(CommonConstants.E_VALIDATION_FAILED, HttpStatus.BAD_REQUEST);
        }
        if (id == null) {
            throw new AppException(AdminConstants.E_ARTICLE_NOT_FOUND, HttpStatus.NOT_FOUND);
        }
        Article article = articleRepository.findWithRelationsById(id)
                .orElseThrow(() -> new AppException(AdminConstants.E_ARTICLE_NOT_FOUND, HttpStatus.NOT_FOUND));

        applyAndValidateArticle(article, request, article.getId());
        Article saved = articleRepository.save(article);
        syncArticleTags(saved, request.getTagIds(), true);
        eventPublisher.publishEvent(new MenuChangedEvent());
    }

    @Transactional
    public void changeStatus(Integer id, String targetStatusParam) {
        Article article = findArticleOrThrow(id);
        ArticleStatus targetStatus = parseRequiredStatus(targetStatusParam);

        article.setStatus(targetStatus);
        if (targetStatus == ArticleStatus.PUBLISHED && article.getPublishedAt() == null) {
            article.setPublishedAt(LocalDateTime.now());
        }
        articleRepository.save(article);
        eventPublisher.publishEvent(new MenuChangedEvent());
    }

    @Transactional
    public void deleteArticle(Integer id) {
        Article article = findArticleOrThrow(id);
        articleTagRepository.deleteByIdArticleId(article.getId());
        commentRepository.deleteByArticleId(article.getId());
        articleRepository.delete(article);
        eventPublisher.publishEvent(new MenuChangedEvent());
    }

    private void applyAndValidateArticle(Article article, ArticleSaveRequest request, Integer existingId) {
        Validator.validateLength(request.getTitle(), 1, MAX_TITLE_LENGTH, CommonConstants.E_INVALID_LENGTH);
        validateOptionalLength(request.getSummary(), MAX_SUMMARY_LENGTH);
        validateOptionalLength(request.getThumbnailUrl(), MAX_URL_LENGTH);
        validateOptionalLength(request.getMetaDescription(), MAX_META_DESCRIPTION_LENGTH);
        Validator.validateSafeUrl(request.getThumbnailUrl(), CommonConstants.E_INVALID_URL);

        String sanitizedContent = HtmlSanitizerUtil.sanitize(request.getContent());
        if (!HtmlSanitizerUtil.hasVisibleContent(sanitizedContent)) {
            throw new AppException(CommonConstants.E_REQUIRED_FIELD, HttpStatus.BAD_REQUEST);
        }

        String resolvedSlug = SlugUtil.resolveSlug(request.getSlug(), request.getTitle());
        Validator.validateLength(resolvedSlug, 1, MAX_SLUG_LENGTH, CommonConstants.E_INVALID_LENGTH);

        boolean slugDuplicate = (existingId == null)
                ? articleRepository.existsBySlug(resolvedSlug)
                : articleRepository.existsBySlugAndIdNot(resolvedSlug, existingId);
        if (slugDuplicate) {
            throw new AppException(AdminConstants.E_ARTICLE_SLUG_EXISTS, HttpStatus.CONFLICT);
        }

        if (request.getCategoryId() == null) {
            throw new AppException(AdminConstants.E_CATEGORY_NOT_FOUND, HttpStatus.BAD_REQUEST);
        }
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new AppException(AdminConstants.E_CATEGORY_NOT_FOUND, HttpStatus.NOT_FOUND));

        ArticleStatus targetStatus = parseRequiredStatus(request.getStatus());

        article.setTitle(request.getTitle().trim());
        article.setSlug(resolvedSlug);
        article.setSummary(normalizeNullableText(request.getSummary()));
        article.setContent(sanitizedContent);
        article.setThumbnailUrl(normalizeNullableText(request.getThumbnailUrl()));
        article.setCategory(category);
        article.setStatus(targetStatus);
        article.setIsFeatured(Boolean.TRUE.equals(request.getIsFeatured()));
        article.setMetaDescription(normalizeNullableText(request.getMetaDescription()));

        if (targetStatus == ArticleStatus.PUBLISHED && article.getPublishedAt() == null) {
            article.setPublishedAt(LocalDateTime.now());
        }
    }

    private void syncArticleTags(Article article, List<Integer> rawTagIds, boolean clearExisting) {
        Set<Integer> uniqueTagIds = new LinkedHashSet<>();
        if (rawTagIds != null) {
            for (Integer tagId : rawTagIds) {
                if (tagId != null) {
                    uniqueTagIds.add(tagId);
                }
            }
        }

        List<Tag> resolvedTags = List.of();
        if (!uniqueTagIds.isEmpty()) {
            resolvedTags = tagRepository.findByIdIn(uniqueTagIds);
            if (resolvedTags.size() != uniqueTagIds.size()) {
                throw new AppException(AdminConstants.E_TAG_NOT_FOUND, HttpStatus.NOT_FOUND);
            }
        }

        if (clearExisting) {
            articleTagRepository.deleteByIdArticleId(article.getId());
            articleTagRepository.flush();
        }

        if (!resolvedTags.isEmpty()) {
            List<ArticleTag> relations = resolvedTags.stream()
                    .map(tag -> ArticleTag.builder()
                            .id(new ArticleTagId(article.getId(), tag.getId()))
                            .article(article)
                            .tag(tag)
                            .build())
                    .toList();
            articleTagRepository.saveAll(relations);
        }
    }

    private Specification<Article> buildFilterSpecification(
            Integer categoryId,
            ArticleStatus status,
            String normalizedKeyword
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (normalizedKeyword != null) {
                String pattern = "%" + normalizedKeyword + "%";
                Predicate titleMatch = cb.like(cb.lower(root.get("title")), pattern);
                Predicate summaryMatch = cb.like(cb.lower(cb.coalesce(root.get("summary"), "")), pattern);
                Predicate slugMatch = cb.like(cb.lower(root.get("slug")), pattern);
                predicates.add(cb.or(titleMatch, summaryMatch, slugMatch));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Article findArticleOrThrow(Integer id) {
        if (id == null) {
            throw new AppException(AdminConstants.E_ARTICLE_NOT_FOUND, HttpStatus.NOT_FOUND);
        }
        return articleRepository.findById(id)
                .orElseThrow(() -> new AppException(AdminConstants.E_ARTICLE_NOT_FOUND, HttpStatus.NOT_FOUND));
    }

    private void validateOptionalLength(String value, int maxLength) {
        if (value != null && value.trim().length() > maxLength) {
            throw new AppException(CommonConstants.E_INVALID_LENGTH, HttpStatus.BAD_REQUEST, 0, maxLength);
        }
    }

    private String normalizeNullableText(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    private ArticleStatus parseOptionalStatus(String statusParam) {
        if (statusParam == null || statusParam.trim().isEmpty()) {
            return null;
        }
        return parseRequiredStatus(statusParam);
    }

    private ArticleStatus parseRequiredStatus(String statusParam) {
        if (statusParam == null || statusParam.trim().isEmpty()) {
            throw new AppException(AdminConstants.E_INVALID_ARTICLE_STATUS, HttpStatus.BAD_REQUEST);
        }
        try {
            return ArticleStatus.valueOf(statusParam.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new AppException(AdminConstants.E_INVALID_ARTICLE_STATUS, HttpStatus.BAD_REQUEST);
        }
    }

    private String normalizeKeyword(String keyword) {
        if (keyword == null) {
            return null;
        }
        String trimmed = keyword.trim().toLowerCase(Locale.ROOT);
        return trimmed.isEmpty() ? null : trimmed;
    }

    private AdminArticleRowResponse toRowResponse(Article article) {
        Category category = article.getCategory();
        AdminUser author = article.getAuthor();
        String authorName = "";
        if (author != null) {
            authorName = (author.getFullName() != null && !author.getFullName().isBlank())
                    ? author.getFullName()
                    : author.getUsername();
        }
        return AdminArticleRowResponse.builder()
                .id(article.getId())
                .title(article.getTitle())
                .slug(article.getSlug())
                .categoryName(category != null ? category.getName() : "")
                .authorName(authorName)
                .status(article.getStatus())
                .isFeatured(article.getIsFeatured())
                .viewCount(article.getViewCount())
                .publishedAt(article.getPublishedAt())
                .createdAt(article.getCreatedAt())
                .updatedAt(article.getUpdatedAt())
                .build();
    }
}
