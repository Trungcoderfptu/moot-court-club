package com.mootcourtclub.web.service.portal;

import com.mootcourtclub.web.dto.portal.CommentCreateRequest;
import com.mootcourtclub.web.dto.portal.PageResponse;
import com.mootcourtclub.web.dto.portal.PublicCommentResponse;
import com.mootcourtclub.web.entity.Article;
import com.mootcourtclub.web.entity.ArticleStatus;
import com.mootcourtclub.web.entity.Comment;
import com.mootcourtclub.web.entity.CommentStatus;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.ArticleRepository;
import com.mootcourtclub.web.repository.CommentRepository;
import com.mootcourtclub.web.util.PortalConstants;
import com.mootcourtclub.web.util.RateLimiterUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Public portal service for guest comments.
 */
@Service
@RequiredArgsConstructor
public class CommentPublicService {

    private final CommentRepository commentRepository;
    private final ArticleRepository articleRepository;

    /**
     * Retrieves a paginated list of approved comments for a specific article.
     *
     * @param articleId article ID
     * @param pageable  pagination request
     * @return page of public comment response DTOs
     */
    @Transactional(readOnly = true)
    public PageResponse<PublicCommentResponse> getApprovedComments(Integer articleId, Pageable pageable) {
        if (articleId == null) {
            return PageResponse.empty(pageable.getPageNumber(), pageable.getPageSize());
        }

        Page<Comment> commentPage = commentRepository.findByArticleIdAndStatusOrderByCreatedAtDesc(
                articleId,
                CommentStatus.APPROVED,
                pageable
        );

        return PageResponse.from(commentPage, this::toPublicCommentResponse);
    }

    /**
     * Submits a new guest comment for an article.
     * Validates honeypot, rate limiter, and published article status before saving as PENDING.
     *
     * @param articleSlug article slug
     * @param request     comment form request
     * @param clientIp    client IP address
     * @return created comment ID
     */
    @Transactional
    public Integer submitComment(String articleSlug, CommentCreateRequest request, String clientIp) {
        if (request.getHoneypot() != null && !request.getHoneypot().isEmpty()) {
            throw new AppException(PortalConstants.E_COMMENT_SPAM_DETECTED, HttpStatus.BAD_REQUEST);
        }

        if (!RateLimiterUtil.tryAcquire(clientIp)) {
            throw new AppException(PortalConstants.E_COMMENT_RATE_LIMITED, HttpStatus.TOO_MANY_REQUESTS);
        }

        if (articleSlug == null || articleSlug.isBlank()) {
            throw new AppException(PortalConstants.E_PUBLIC_ARTICLE_NOT_FOUND, HttpStatus.NOT_FOUND);
        }

        Article article = articleRepository.findBySlugAndStatus(articleSlug.trim(), ArticleStatus.PUBLISHED)
                .orElseThrow(() -> new AppException(PortalConstants.E_PUBLIC_ARTICLE_NOT_FOUND, HttpStatus.NOT_FOUND));

        Comment comment = Comment.builder()
                .article(article)
                .authorName(request.getAuthorName())
                .authorEmail(request.getAuthorEmail())
                .content(request.getContent())
                .status(CommentStatus.PENDING)
                .clientIp(clientIp)
                .build();

        Comment savedComment = commentRepository.save(comment);
        return savedComment.getId();
    }

    private PublicCommentResponse toPublicCommentResponse(Comment comment) {
        if (comment == null) {
            return null;
        }
        return PublicCommentResponse.builder()
                .id(comment.getId())
                .authorName(comment.getAuthorName())
                .content(comment.getContent())
                .createdAt(comment.getCreatedAt())
                .build();
    }
}
