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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentPublicServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private ArticleRepository articleRepository;

    @InjectMocks
    private CommentPublicService commentPublicService;

    private Article publishedArticle;

    @BeforeEach
    void setUp() {
        RateLimiterUtil.reset();

        publishedArticle = Article.builder()
                .id(101)
                .title("Hướng dẫn chuẩn bị hồ sơ tranh tụng")
                .slug("huong-dan-chuan-bi-ho-so-tranh-tung")
                .status(ArticleStatus.PUBLISHED)
                .build();
    }

    @Test
    void getApprovedComments_shouldReturnMappedPage_whenApprovedCommentsExist() {
        Pageable pageable = PageRequest.of(0, 20);
        LocalDateTime now = LocalDateTime.of(2026, 11, 28, 14, 0);

        Comment comment = Comment.builder()
                .id(1)
                .article(publishedArticle)
                .authorName("Nguyễn Văn A")
                .authorEmail("private-email@example.com")
                .clientIp("127.0.0.1")
                .content("Bài viết rất hữu ích cho sinh viên luật!")
                .status(CommentStatus.APPROVED)
                .createdAt(now)
                .build();

        Page<Comment> mockPage = new PageImpl<>(List.of(comment), pageable, 1L);
        when(commentRepository.findByArticleIdAndStatusOrderByCreatedAtDesc(101, CommentStatus.APPROVED, pageable))
                .thenReturn(mockPage);

        PageResponse<PublicCommentResponse> result = commentPublicService.getApprovedComments(101, pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(0, result.getPage());
        assertEquals(20, result.getSize());
        assertEquals(1L, result.getTotalElements());

        PublicCommentResponse responseDto = result.getContent().get(0);
        assertEquals(1, responseDto.getId());
        assertEquals("Nguyễn Văn A", responseDto.getAuthorName());
        assertEquals("Bài viết rất hữu ích cho sinh viên luật!", responseDto.getContent());
        assertEquals(now, responseDto.getCreatedAt());

        verify(commentRepository).findByArticleIdAndStatusOrderByCreatedAtDesc(101, CommentStatus.APPROVED, pageable);
    }

    @Test
    void getApprovedComments_shouldReturnEmptyPage_whenArticleIdNull() {
        Pageable pageable = PageRequest.of(0, 20);

        PageResponse<PublicCommentResponse> result = commentPublicService.getApprovedComments(null, pageable);

        assertNotNull(result);
        assertEquals(0, result.getContent().size());
        verify(commentRepository, never()).findByArticleIdAndStatusOrderByCreatedAtDesc(any(), any(), any());
    }

    @Test
    void submitComment_shouldSavePendingComment_whenRequestIsValid() {
        when(articleRepository.findBySlugAndStatus("huong-dan-chuan-bi-ho-so-tranh-tung", ArticleStatus.PUBLISHED))
                .thenReturn(Optional.of(publishedArticle));

        Comment savedComment = Comment.builder()
                .id(55)
                .article(publishedArticle)
                .authorName("Trần Thị B")
                .authorEmail("b@example.com")
                .content("Mong CLB chia sẻ thêm kinh nghiệm moot quốc tế!")
                .status(CommentStatus.PENDING)
                .clientIp("192.168.1.50")
                .build();
        when(commentRepository.save(any(Comment.class))).thenReturn(savedComment);

        CommentCreateRequest request = CommentCreateRequest.builder()
                .authorName("Trần Thị B")
                .authorEmail("b@example.com")
                .content("Mong CLB chia sẻ thêm kinh nghiệm moot quốc tế!")
                .honeypot(null)
                .build();

        Integer commentId = commentPublicService.submitComment("huong-dan-chuan-bi-ho-so-tranh-tung", request, "192.168.1.50");

        assertEquals(55, commentId);

        ArgumentCaptor<Comment> commentCaptor = ArgumentCaptor.forClass(Comment.class);
        verify(commentRepository).save(commentCaptor.capture());
        Comment captured = commentCaptor.getValue();

        assertEquals(publishedArticle.getId(), captured.getArticle().getId());
        assertEquals("Trần Thị B", captured.getAuthorName());
        assertEquals("b@example.com", captured.getAuthorEmail());
        assertEquals("Mong CLB chia sẻ thêm kinh nghiệm moot quốc tế!", captured.getContent());
        assertEquals(CommentStatus.PENDING, captured.getStatus());
        assertEquals("192.168.1.50", captured.getClientIp());
    }

    @Test
    void submitComment_shouldThrowSpamException_whenHoneypotFilled() {
        CommentCreateRequest request = CommentCreateRequest.builder()
                .authorName("Bot User")
                .content("Spam link advertisement")
                .honeypot("https://spam.xyz")
                .build();

        AppException ex = assertThrows(AppException.class, () ->
                commentPublicService.submitComment("huong-dan-chuan-bi-ho-so-tranh-tung", request, "192.168.1.99")
        );

        assertEquals(PortalConstants.E_COMMENT_SPAM_DETECTED, ex.getErrorCode());
        assertEquals(HttpStatus.BAD_REQUEST, ex.getHttpStatus());
        verify(commentRepository, never()).save(any());
    }

    @Test
    void submitComment_shouldThrowRateLimitException_whenExceedingLimit() {
        String clientIp = "192.168.1.88";
        // Exhaust 3 permitted tokens
        RateLimiterUtil.tryAcquire(clientIp);
        RateLimiterUtil.tryAcquire(clientIp);
        RateLimiterUtil.tryAcquire(clientIp);

        CommentCreateRequest request = CommentCreateRequest.builder()
                .authorName("Quá Giới Hạn")
                .content("Nội dung gửi quá nhanh")
                .build();

        AppException ex = assertThrows(AppException.class, () ->
                commentPublicService.submitComment("huong-dan-chuan-bi-ho-so-tranh-tung", request, clientIp)
        );

        assertEquals(PortalConstants.E_COMMENT_RATE_LIMITED, ex.getErrorCode());
        assertEquals(HttpStatus.TOO_MANY_REQUESTS, ex.getHttpStatus());
        verify(commentRepository, never()).save(any());
    }

    @Test
    void submitComment_shouldThrowNotFoundException_whenArticleNotPublishedOrNotFound() {
        when(articleRepository.findBySlugAndStatus("slug-khong-ton-tai", ArticleStatus.PUBLISHED))
                .thenReturn(Optional.empty());

        CommentCreateRequest request = CommentCreateRequest.builder()
                .authorName("Khách Thăm")
                .content("Bình luận cho bài không tồn tại")
                .build();

        AppException ex = assertThrows(AppException.class, () ->
                commentPublicService.submitComment("slug-khong-ton-tai", request, "10.0.0.1")
        );

        assertEquals(PortalConstants.E_PUBLIC_ARTICLE_NOT_FOUND, ex.getErrorCode());
        assertEquals(HttpStatus.NOT_FOUND, ex.getHttpStatus());
        verify(commentRepository, never()).save(any());
    }
}
