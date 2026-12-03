package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.AdminCommentResponse;
import com.mootcourtclub.web.entity.Article;
import com.mootcourtclub.web.entity.Comment;
import com.mootcourtclub.web.entity.CommentStatus;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.CommentRepository;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.PageIndexUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentAdminService {

    private final CommentRepository commentRepository;

    @Transactional(readOnly = true)
    public Page<AdminCommentResponse> getCommentPage(String statusParam, int page, int size) {
        CommentStatus parsedStatus = parseOptionalStatusWithFallback(statusParam);
        int safeSize = (size <= 0)
                ? AdminConstants.DEFAULT_ADMIN_PAGE_SIZE
                : Math.min(size, AdminConstants.MAX_ADMIN_PAGE_SIZE);
        int safePage = PageIndexUtil.toQueryIndex(page, safeSize);

        Pageable pageable = PageRequest.of(safePage, safeSize);
        Page<Comment> comments = (parsedStatus == null)
                ? commentRepository.findAllWithArticleOrderByCreatedAtDesc(pageable)
                : commentRepository.findWithArticleByStatusOrderByCreatedAtDesc(parsedStatus, pageable);

        return comments.map(this::toResponse);
    }

    /**
     * Chuan hoa bo loc trang thai cho Controller giu dong bo khi gia tri URL khong hop le fallback ve tat ca.
     */
    public String normalizeFilterStatus(String statusParam) {
        CommentStatus parsed = parseOptionalStatusWithFallback(statusParam);
        return parsed != null ? parsed.name() : "";
    }

    @Transactional
    public void approveComment(Integer id) {
        updateStatus(id, CommentStatus.APPROVED);
    }

    @Transactional
    public void hideComment(Integer id) {
        updateStatus(id, CommentStatus.HIDDEN);
    }

    @Transactional
    public void deleteComment(Integer id) {
        Comment comment = findCommentOrThrow(id);
        commentRepository.delete(comment);
    }

    private void updateStatus(Integer id, CommentStatus targetStatus) {
        Comment comment = findCommentOrThrow(id);
        comment.setStatus(targetStatus);
        commentRepository.save(comment);
    }

    private Comment findCommentOrThrow(Integer id) {
        if (id == null) {
            throw new AppException(AdminConstants.E_COMMENT_NOT_FOUND, HttpStatus.NOT_FOUND);
        }
        return commentRepository.findById(id)
                .orElseThrow(() -> new AppException(AdminConstants.E_COMMENT_NOT_FOUND, HttpStatus.NOT_FOUND));
    }

    private CommentStatus parseOptionalStatusWithFallback(String statusParam) {
        if (statusParam == null || statusParam.trim().isEmpty()) {
            return null;
        }
        try {
            return CommentStatus.valueOf(statusParam.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            log.warn("Invalid comment status filter '{}', falling back to ALL", statusParam);
            return null;
        }
    }

    private AdminCommentResponse toResponse(Comment comment) {
        Article article = comment.getArticle();
        return AdminCommentResponse.builder()
                .id(comment.getId())
                .articleId(article != null ? article.getId() : null)
                .articleTitle(article != null ? article.getTitle() : "")
                .articleSlug(article != null ? article.getSlug() : "")
                .authorName(comment.getAuthorName())
                .authorEmail(comment.getAuthorEmail())
                .content(comment.getContent())
                .status(comment.getStatus())
                .clientIp(comment.getClientIp())
                .createdAt(comment.getCreatedAt())
                .build();
    }
}
