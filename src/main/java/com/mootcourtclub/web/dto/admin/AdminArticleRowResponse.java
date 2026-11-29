package com.mootcourtclub.web.dto.admin;

import com.mootcourtclub.web.entity.ArticleStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminArticleRowResponse {

    private Integer id;
    private String title;
    private String slug;
    private String categoryName;
    private String authorName;
    private ArticleStatus status;
    private Boolean isFeatured;
    private Integer viewCount;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
