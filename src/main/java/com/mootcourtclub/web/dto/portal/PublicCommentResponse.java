package com.mootcourtclub.web.dto.portal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Public response DTO for displaying approved comments.
 * Strictly excludes author_email and client_ip for privacy.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublicCommentResponse {

    private Integer id;
    private String authorName;
    private String content;
    private LocalDateTime createdAt;
}
