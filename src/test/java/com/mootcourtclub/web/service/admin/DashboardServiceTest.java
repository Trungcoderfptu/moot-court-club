package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.DashboardStatsResponse;
import com.mootcourtclub.web.entity.Article;
import com.mootcourtclub.web.entity.ArticleStatus;
import com.mootcourtclub.web.entity.Category;
import com.mootcourtclub.web.entity.CommentStatus;
import com.mootcourtclub.web.repository.ArticleRepository;
import com.mootcourtclub.web.repository.CommentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private ArticleRepository articleRepository;

    @Mock
    private CommentRepository commentRepository;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void getDashboardStats_shouldAggregateAllCountsAndCapTopArticlesAtFive() {
        when(articleRepository.countByStatus(ArticleStatus.PUBLISHED)).thenReturn(12L);
        when(articleRepository.countByStatus(ArticleStatus.DRAFT)).thenReturn(4L);
        when(articleRepository.countByStatus(ArticleStatus.HIDDEN)).thenReturn(2L);
        when(commentRepository.countByStatus(CommentStatus.PENDING)).thenReturn(7L);
        when(commentRepository.countByStatus(CommentStatus.APPROVED)).thenReturn(25L);

        Category mootCat = Category.builder().id(1).name("Tranh biện").slug("tranh-bien").build();
        LocalDateTime now = LocalDateTime.of(2026, 11, 29, 10, 30);

        List<Article> sixArticles = List.of(
                Article.builder().id(1).title("Bài 1").slug("bai-1").category(mootCat).viewCount(500).publishedAt(now).build(),
                Article.builder().id(2).title("Bài 2").slug("bai-2").category(mootCat).viewCount(400).publishedAt(now).build(),
                Article.builder().id(3).title("Bài 3").slug("bai-3").category(null).viewCount(300).publishedAt(now).build(),
                Article.builder().id(4).title("Bài 4").slug("bai-4").category(mootCat).viewCount(200).publishedAt(now).build(),
                Article.builder().id(5).title("Bài 5").slug("bai-5").category(mootCat).viewCount(null).publishedAt(now).build(),
                Article.builder().id(6).title("Bài 6").slug("bai-6").category(mootCat).viewCount(10).publishedAt(now).build()
        );
        when(articleRepository.findTop5ByStatusOrderByViewCountDescPublishedAtDesc(ArticleStatus.PUBLISHED))
                .thenReturn(sixArticles);

        DashboardStatsResponse stats = dashboardService.getDashboardStats();

        assertEquals(18L, stats.getTotalArticles());
        assertEquals(12L, stats.getPublishedArticles());
        assertEquals(4L, stats.getDraftArticles());
        assertEquals(2L, stats.getHiddenArticles());
        assertEquals(7L, stats.getPendingComments());
        assertEquals(25L, stats.getApprovedComments());
        assertEquals(5, stats.getTopViewedArticles().size());
        assertEquals("Tranh biện", stats.getTopViewedArticles().get(0).getCategoryName());
        assertEquals("", stats.getTopViewedArticles().get(2).getCategoryName());
        assertEquals(0, stats.getTopViewedArticles().get(4).getViewCount());

        verify(articleRepository).findTop5ByStatusOrderByViewCountDescPublishedAtDesc(ArticleStatus.PUBLISHED);
    }
}
