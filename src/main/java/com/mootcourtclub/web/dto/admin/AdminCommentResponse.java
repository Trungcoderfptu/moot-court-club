package com.mootcourtclub.web.dto.admin;

import com.mootcourtclub.web.entity.CommentStatus;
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
public class AdminCommentResponse {

    private Integer id;
    private Integer articleId;
    private String articleTitle;
    private String articleSlug;
    private String authorName;
    private String authorEmail;
    private String content;
    private CommentStatus status;
    private String clientIp;
    private LocalDateTime createdAt;
}
