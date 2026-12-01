package com.mootcourtclub.web.dto.portal;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * Public response DTO for detailed article view.
 */
@Getter
@Setter
public class ArticleDetailResponse {

    private Integer id;
    private String title;
    private String slug;
    private String summary;
    private String content;
    private String thumbnailUrl;
    private Integer categoryId;
    private String categoryName;
    private String categorySlug;
    private LocalDateTime publishedAt;
    private Integer viewCount;
    private String metaDescription;
    private List<TagResponse> tags;
    private List<ArticleCardResponse> relatedArticles;

    public ArticleDetailResponse() {
        this.summary = "";
        this.categoryName = "";
        this.categorySlug = "";
        this.viewCount = 0;
        this.metaDescription = "";
        this.tags = Collections.emptyList();
        this.relatedArticles = Collections.emptyList();
    }

    @Builder
    public ArticleDetailResponse(
            Integer id,
            String title,
            String slug,
            String summary,
            String content,
            String thumbnailUrl,
            Integer categoryId,
            String categoryName,
            String categorySlug,
            LocalDateTime publishedAt,
            Integer viewCount,
            String metaDescription,
            List<TagResponse> tags,
            List<ArticleCardResponse> relatedArticles
    ) {
        this.id = id;
        this.title = title;
        this.slug = slug;
        this.summary = summary != null ? summary : "";
        this.content = content;
        this.thumbnailUrl = thumbnailUrl;
        this.categoryId = categoryId;
        this.categoryName = categoryName != null ? categoryName : "";
        this.categorySlug = categorySlug != null ? categorySlug : "";
        this.publishedAt = publishedAt;
        this.viewCount = viewCount != null ? viewCount : 0;
        this.metaDescription = metaDescription != null ? metaDescription : "";
        this.tags = tags != null ? tags : Collections.emptyList();
        this.relatedArticles = relatedArticles != null ? relatedArticles : Collections.emptyList();
    }

    public void setSummary(String summary) {
        this.summary = summary != null ? summary : "";
    }

    public void setMetaDescription(String metaDescription) {
        this.metaDescription = metaDescription != null ? metaDescription : "";
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount != null ? viewCount : 0;
    }

    public void setTags(List<TagResponse> tags) {
        this.tags = tags != null ? tags : Collections.emptyList();
    }

    public void setRelatedArticles(List<ArticleCardResponse> relatedArticles) {
        this.relatedArticles = relatedArticles != null ? relatedArticles : Collections.emptyList();
    }
}
