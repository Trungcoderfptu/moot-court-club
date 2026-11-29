package com.mootcourtclub.web.dto.portal;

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
public class ArticleCardResponse {

    private Integer id;
    private String title;
    private String slug;
    private String summary;
    private String thumbnailUrl;
    private String categoryName;
    private String categorySlug;
    private LocalDateTime publishedAt;
    private Integer viewCount;
}
