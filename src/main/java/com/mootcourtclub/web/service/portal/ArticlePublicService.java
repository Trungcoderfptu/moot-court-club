package com.mootcourtclub.web.service.portal;

import com.mootcourtclub.web.dto.portal.ArticleCardResponse;
import com.mootcourtclub.web.dto.portal.ArticleDetailResponse;
import com.mootcourtclub.web.dto.portal.CategoryResponse;
import com.mootcourtclub.web.dto.portal.PageResponse;
import com.mootcourtclub.web.dto.portal.TagResponse;
import com.mootcourtclub.web.entity.Article;
import com.mootcourtclub.web.entity.ArticleStatus;
import com.mootcourtclub.web.entity.ArticleTag;
import com.mootcourtclub.web.entity.Category;
import com.mootcourtclub.web.entity.Tag;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.ArticleRepository;
import com.mootcourtclub.web.repository.ArticleTagRepository;
import com.mootcourtclub.web.repository.CategoryRepository;
import com.mootcourtclub.web.repository.TagRepository;
import com.mootcourtclub.web.util.PageIndexUtil;
import com.mootcourtclub.web.util.PortalConstants;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Service handling public news portal operations: listing, filtering by category/tag,
 * searching, paginating, and retrieving active categories/tags.
 */
@Service
@RequiredArgsConstructor
public class ArticlePublicService {

    private final ArticleRepository articleRepository;
    private final ArticleTagRepository articleTagRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;

    /**
     * Retrieves a paginated list of published articles with optional filters by category slug,
     * tag slug, and search keyword.
     *
     * @param categorySlug optional category slug
     * @param tagSlug      optional tag slug
     * @param keyword      optional search keyword
     * @param page         0-based page index
     * @param size         page size (defaults to PortalConstants.PUBLIC_ARTICLE_PAGE_SIZE if <= 0)
     * @return paginated response of article cards
     */
    @Transactional(readOnly = true)
    public PageResponse<ArticleCardResponse> getArticlePage(
            String categorySlug,
            String tagSlug,
            String keyword,
            int page,
            int size
    ) {
        int safeSize = (size <= 0) ? PortalConstants.PUBLIC_ARTICLE_PAGE_SIZE : size;
        int safePage = PageIndexUtil.toQueryIndex(page, safeSize);

        Integer categoryId = null;
        if (categorySlug != null && !categorySlug.trim().isEmpty()) {
            Optional<Category> categoryOpt = categoryRepository.findBySlug(categorySlug.trim());
            if (categoryOpt.isEmpty()) {
                return PageResponse.empty(safePage, safeSize);
            }
            categoryId = categoryOpt.get().getId();
        }

        Integer tagId = null;
        if (tagSlug != null && !tagSlug.trim().isEmpty()) {
            Optional<Tag> tagOpt = tagRepository.findBySlug(tagSlug.trim());
            if (tagOpt.isEmpty()) {
                return PageResponse.empty(safePage, safeSize);
            }
            tagId = tagOpt.get().getId();
        }

        String normalizedKeyword = normalizeKeyword(keyword);

        Pageable pageable = PageRequest.of(
                safePage,
                safeSize,
                Sort.by(Sort.Order.desc("publishedAt"), Sort.Order.desc("id"))
        );

        Specification<Article> spec = buildPublicFilterSpecification(categoryId, tagId, normalizedKeyword);
        Page<Article> articlePage = articleRepository.findAll(spec, pageable);

        return PageResponse.from(articlePage, this::toArticleCardResponse);
    }

    /**
     * Retrieves featured published articles for home page or sidebars.
     *
     * @param limit maximum number of articles to retrieve
     * @return list of featured article cards
     */
    @Transactional(readOnly = true)
    public List<ArticleCardResponse> getFeaturedArticles(int limit) {
        int safeLimit = (limit <= 0) ? PortalConstants.HOME_FEATURED_ARTICLE_LIMIT : limit;
        Pageable pageable = PageRequest.of(0, safeLimit);
        return articleRepository.findByStatusAndIsFeaturedTrueOrderByPublishedAtDesc(ArticleStatus.PUBLISHED, pageable)
                .getContent()
                .stream()
                .map(this::toArticleCardResponse)
                .toList();
    }

    /**
     * Retrieves featured published articles using default home limit (3).
     *
     * @return list of featured article cards
     */
    @Transactional(readOnly = true)
    public List<ArticleCardResponse> getFeaturedArticles() {
        return getFeaturedArticles(PortalConstants.HOME_FEATURED_ARTICLE_LIMIT);
    }

    /**
     * Retrieves latest published articles for home page or sidebars.
     *
     * @param limit maximum number of articles to retrieve
     * @return list of latest article cards
     */
    @Transactional(readOnly = true)
    public List<ArticleCardResponse> getLatestArticles(int limit) {
        int safeLimit = (limit <= 0) ? PortalConstants.HOME_LATEST_ARTICLE_LIMIT : limit;
        Pageable pageable = PageRequest.of(0, safeLimit);
        return articleRepository.findByStatusOrderByPublishedAtDesc(ArticleStatus.PUBLISHED, pageable)
                .getContent()
                .stream()
                .map(this::toArticleCardResponse)
                .toList();
    }

    /**
     * Retrieves latest published articles using default home limit (6).
     *
     * @return list of latest article cards
     */
    @Transactional(readOnly = true)
    public List<ArticleCardResponse> getLatestArticles() {
        return getLatestArticles(PortalConstants.HOME_LATEST_ARTICLE_LIMIT);
    }

    /**
     * Retrieves categories that have at least one published article, sorted by displayOrder ASC, then name ASC.
     *
     * @return list of public category responses
     */
    @Transactional(readOnly = true)
    public List<CategoryResponse> getActiveCategories() {
        List<Integer> usedIds = articleRepository.findCategoryIdsByStatus(ArticleStatus.PUBLISHED);
        return categoryRepository.findAllByOrderByDisplayOrderAscNameAsc()
                .stream()
                .filter(category -> usedIds.contains(category.getId()))
                .map(this::toCategoryResponse)
                .toList();
    }

    /**
     * Retrieves all tags sorted alphabetically by name.
     *
     * @return list of public tag responses
     */
    @Transactional(readOnly = true)
    public List<TagResponse> getAllTags() {
        return tagRepository.findAllByOrderByNameAsc()
                .stream()
                .map(this::toTagResponse)
                .toList();
    }

    /**
     * Finds a single category by slug for dedicated category routes.
     *
     * @param slug the category slug
     * @return category response
     * @throws AppException E202 (NOT_FOUND) if slug does not exist
     */
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryBySlug(String slug) {
        if (slug == null || slug.trim().isEmpty()) {
            throw new AppException(PortalConstants.E_PUBLIC_CATEGORY_NOT_FOUND, HttpStatus.NOT_FOUND);
        }
        Category category = categoryRepository.findBySlug(slug.trim())
                .orElseThrow(() -> new AppException(PortalConstants.E_PUBLIC_CATEGORY_NOT_FOUND, HttpStatus.NOT_FOUND));
        return toCategoryResponse(category);
    }

    /**
     * Finds a single tag by slug for dedicated tag routes.
     *
     * @param slug the tag slug
     * @return tag response
     * @throws AppException E203 (NOT_FOUND) if slug does not exist
     */
    @Transactional(readOnly = true)
    public TagResponse getTagBySlug(String slug) {
        if (slug == null || slug.trim().isEmpty()) {
            throw new AppException(PortalConstants.E_PUBLIC_TAG_NOT_FOUND, HttpStatus.NOT_FOUND);
        }
        Tag tag = tagRepository.findBySlug(slug.trim())
                .orElseThrow(() -> new AppException(PortalConstants.E_PUBLIC_TAG_NOT_FOUND, HttpStatus.NOT_FOUND));
        return toTagResponse(tag);
    }

    /**
     * Retrieves full article details by slug for published articles.
     *
     * @param slug article slug
     * @return detailed article response
     * @throws AppException E201 (NOT_FOUND) if article does not exist or is not published
     */
    @Transactional(readOnly = true)
    public ArticleDetailResponse getArticleDetail(String slug) {
        if (slug == null || slug.trim().isEmpty()) {
            throw new AppException(PortalConstants.E_PUBLIC_ARTICLE_NOT_FOUND, HttpStatus.NOT_FOUND);
        }

        Article article = articleRepository.findBySlugAndStatus(slug.trim(), ArticleStatus.PUBLISHED)
                .orElseThrow(() -> new AppException(PortalConstants.E_PUBLIC_ARTICLE_NOT_FOUND, HttpStatus.NOT_FOUND));

        List<TagResponse> tags = articleTagRepository.findWithTagByArticleId(article.getId())
                .stream()
                .map(at -> toTagResponse(at.getTag()))
                .toList();

        Integer categoryId = (article.getCategory() != null) ? article.getCategory().getId() : null;
        List<ArticleCardResponse> relatedArticles = (categoryId != null)
                ? articleRepository.findTop4ByCategoryIdAndStatusAndIdNotOrderByPublishedAtDesc(
                        categoryId,
                        ArticleStatus.PUBLISHED,
                        article.getId()
                ).stream().map(this::toArticleCardResponse).toList()
                : Collections.emptyList();

        Category category = article.getCategory();

        return ArticleDetailResponse.builder()
                .id(article.getId())
                .title(article.getTitle())
                .slug(article.getSlug())
                .summary(article.getSummary() != null ? article.getSummary() : "")
                .content(article.getContent())
                .thumbnailUrl(article.getThumbnailUrl())
                .categoryId(categoryId)
                .categoryName(category != null ? category.getName() : "")
                .categorySlug(category != null ? category.getSlug() : "")
                .publishedAt(article.getPublishedAt())
                .viewCount(article.getViewCount() != null ? article.getViewCount() : 0)
                .metaDescription(article.getMetaDescription() != null ? article.getMetaDescription() : "")
                .tags(tags)
                .relatedArticles(relatedArticles)
                .build();
    }

    /**
     * Increments the view count of an article by 1.
     * Must not be readOnly to allow database update.
     *
     * @param articleId article ID
     */
    @Transactional
    public void incrementViewCount(Integer articleId) {
        if (articleId != null) {
            articleRepository.incrementViewCount(articleId);
        }
    }

    private Specification<Article> buildPublicFilterSpecification(
            Integer categoryId,
            Integer tagId,
            String normalizedKeyword
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Always enforce PUBLISHED status for public portal queries
            predicates.add(cb.equal(root.get("status"), ArticleStatus.PUBLISHED));

            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }

            if (tagId != null) {
                Subquery<Integer> tagSubquery = query.subquery(Integer.class);
                Root<ArticleTag> atRoot = tagSubquery.from(ArticleTag.class);
                tagSubquery.select(atRoot.get("id").get("articleId"))
                        .where(cb.equal(atRoot.get("id").get("tagId"), tagId));
                predicates.add(root.get("id").in(tagSubquery));
            }

            if (normalizedKeyword != null) {
                String pattern = "%" + escapeLike(normalizedKeyword) + "%";
                Predicate titleMatch = cb.like(cb.lower(root.get("title")), pattern, '\\');
                Predicate summaryMatch = cb.like(cb.lower(cb.coalesce(root.get("summary"), "")), pattern, '\\');
                predicates.add(cb.or(titleMatch, summaryMatch));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Escapes SQL LIKE wildcard characters ('\', '%', '_') in strict sequential order.
     * Package-private for unit testing.
     *
     * @param input raw search keyword
     * @return escaped keyword
     */
    static String escapeLike(String input) {
        if (input == null) {
            return null;
        }
        return input
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

    private String normalizeKeyword(String keyword) {
        if (keyword == null) {
            return null;
        }
        String trimmed = keyword.trim().toLowerCase(Locale.ROOT);
        if (trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.length() > PortalConstants.PUBLIC_SEARCH_KEYWORD_MAX_LENGTH) {
            trimmed = trimmed.substring(0, PortalConstants.PUBLIC_SEARCH_KEYWORD_MAX_LENGTH);
        }
        return trimmed;
    }

    private ArticleCardResponse toArticleCardResponse(Article article) {
        if (article == null) {
            return null;
        }
        Category category = article.getCategory();
        return ArticleCardResponse.builder()
                .id(article.getId())
                .title(article.getTitle())
                .slug(article.getSlug())
                .summary(article.getSummary())
                .thumbnailUrl(article.getThumbnailUrl())
                .categoryName(category != null ? category.getName() : "")
                .categorySlug(category != null ? category.getSlug() : "")
                .publishedAt(article.getPublishedAt())
                .viewCount(article.getViewCount() != null ? article.getViewCount() : 0)
                .build();
    }

    private CategoryResponse toCategoryResponse(Category category) {
        if (category == null) {
            return null;
        }
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .description(category.getDescription())
                .build();
    }

    private TagResponse toTagResponse(Tag tag) {
        if (tag == null) {
            return null;
        }
        return TagResponse.builder()
                .id(tag.getId())
                .name(tag.getName())
                .slug(tag.getSlug())
                .build();
    }
}
