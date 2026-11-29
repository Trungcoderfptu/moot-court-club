package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.DashboardStatsResponse;
import com.mootcourtclub.web.entity.Article;
import com.mootcourtclub.web.entity.ArticleStatus;
import com.mootcourtclub.web.entity.CommentStatus;
import com.mootcourtclub.web.repository.ArticleRepository;
import com.mootcourtclub.web.repository.CommentRepository;
import com.mootcourtclub.web.util.AdminConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ArticleRepository articleRepository;
    private final CommentRepository commentRepository;

    @Transactional(readOnly = true)
    public DashboardStatsResponse getDashboardStats() {
        long publishedCount = articleRepository.countByStatus(ArticleStatus.PUBLISHED);
        long draftCount = articleRepository.countByStatus(ArticleStatus.DRAFT);
        long hiddenCount = articleRepository.countByStatus(ArticleStatus.HIDDEN);
        long totalCount = publishedCount + draftCount + hiddenCount;

        long pendingCommentCount = commentRepository.countByStatus(CommentStatus.PENDING);
        long approvedCommentCount = commentRepository.countByStatus(CommentStatus.APPROVED);

        List<DashboardStatsResponse.TopViewedArticleItem> topArticles = articleRepository
                .findTop5ByStatusOrderByViewCountDescPublishedAtDesc(ArticleStatus.PUBLISHED)
                .stream()
                .limit(AdminConstants.TOP_VIEWED_ARTICLES_LIMIT)
                .map(this::toTopArticleItem)
                .toList();

        return DashboardStatsResponse.builder()
                .totalArticles(totalCount)
                .publishedArticles(publishedCount)
                .draftArticles(draftCount)
                .hiddenArticles(hiddenCount)
                .pendingComments(pendingCommentCount)
                .approvedComments(approvedCommentCount)
                .topViewedArticles(topArticles)
                .build();
    }

    private DashboardStatsResponse.TopViewedArticleItem toTopArticleItem(Article article) {
        String categoryName = article.getCategory() != null ? article.getCategory().getName() : "";
        return DashboardStatsResponse.TopViewedArticleItem.builder()
                .id(article.getId())
                .title(article.getTitle())
                .slug(article.getSlug())
                .categoryName(categoryName)
                .viewCount(article.getViewCount() != null ? article.getViewCount() : 0)
                .publishedAt(article.getPublishedAt())
                .build();
    }
}
