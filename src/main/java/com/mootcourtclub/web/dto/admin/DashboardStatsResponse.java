package com.mootcourtclub.web.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsResponse {

    private long totalArticles;
    private long publishedArticles;
    private long draftArticles;
    private long hiddenArticles;
    private long pendingComments;
    private long approvedComments;
    private List<TopViewedArticleItem> topViewedArticles;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TopViewedArticleItem {
        private Integer id;
        private String title;
        private String slug;
        private String categoryName;
        private Integer viewCount;
        private LocalDateTime publishedAt;
    }
}
