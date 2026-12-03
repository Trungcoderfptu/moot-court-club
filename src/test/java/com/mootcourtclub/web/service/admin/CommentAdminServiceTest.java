package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.AdminCommentResponse;
import com.mootcourtclub.web.entity.Article;
import com.mootcourtclub.web.entity.Comment;
import com.mootcourtclub.web.entity.CommentStatus;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.CommentRepository;
import com.mootcourtclub.web.util.AdminConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentAdminServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @InjectMocks
    private CommentAdminService commentAdminService;

    @Test
    void getCommentPage_shouldFallbackToAllOnUnknownStatusAndFilterOnValidStatus() {
        Article article = Article.builder()
                .id(7)
                .title("Hội thảo Moot")
                .slug("hoi-thao-moot")
                .build();
        Comment comment = Comment.builder()
                .id(10)
                .article(article)
                .authorName("Nguyễn Văn A")
                .authorEmail("a@example.com")
                .clientIp("192.168.1.10")
                .content("Bài viết rất hay!")
                .status(CommentStatus.PENDING)
                .createdAt(LocalDateTime.of(2026, 11, 29, 9, 0))
                .build();

        Page<Comment> pageData = new PageImpl<>(List.of(comment), PageRequest.of(0, 10), 1);
        when(commentRepository.findAllWithArticleOrderByCreatedAtDesc(any(Pageable.class))).thenReturn(pageData);
        when(commentRepository.findWithArticleByStatusOrderByCreatedAtDesc(eq(CommentStatus.PENDING), any(Pageable.class)))
                .thenReturn(pageData);

        Page<AdminCommentResponse> fallbackResult = commentAdminService.getCommentPage("INVALID_STATUS", 0, 10);
        assertEquals(1, fallbackResult.getTotalElements());
        AdminCommentResponse dto = fallbackResult.getContent().get(0);
        assertEquals(7, dto.getArticleId());
        assertEquals("Hội thảo Moot", dto.getArticleTitle());
        assertEquals("hoi-thao-moot", dto.getArticleSlug());
        assertEquals("a@example.com", dto.getAuthorEmail());
        assertEquals("192.168.1.10", dto.getClientIp());
        assertEquals("", commentAdminService.normalizeFilterStatus("INVALID_STATUS"));

        Page<AdminCommentResponse> filteredResult = commentAdminService.getCommentPage(" pending ", 0, 10);
        assertEquals(1, filteredResult.getTotalElements());
        assertEquals("PENDING", commentAdminService.normalizeFilterStatus(" pending "));

        verify(commentRepository).findAllWithArticleOrderByCreatedAtDesc(any(Pageable.class));
        verify(commentRepository).findWithArticleByStatusOrderByCreatedAtDesc(eq(CommentStatus.PENDING), any(Pageable.class));
    }

    @Test
    void approveHideAndDelete_shouldPersistAndThrowNotFoundWhenMissing() {
        Comment comment = Comment.builder().id(5).status(CommentStatus.PENDING).build();
        when(commentRepository.findById(5)).thenReturn(Optional.of(comment));

        commentAdminService.approveComment(5);
        assertEquals(CommentStatus.APPROVED, comment.getStatus());

        commentAdminService.hideComment(5);
        assertEquals(CommentStatus.HIDDEN, comment.getStatus());

        commentAdminService.deleteComment(5);
        verify(commentRepository).delete(comment);

        when(commentRepository.findById(999)).thenReturn(Optional.empty());
        AppException approveEx = assertThrows(AppException.class, () -> commentAdminService.approveComment(999));
        assertEquals(AdminConstants.E_COMMENT_NOT_FOUND, approveEx.getErrorCode());

        AppException hideEx = assertThrows(AppException.class, () -> commentAdminService.hideComment(999));
        assertEquals(AdminConstants.E_COMMENT_NOT_FOUND, hideEx.getErrorCode());

        AppException deleteEx = assertThrows(AppException.class, () -> commentAdminService.deleteComment(null));
        assertEquals(AdminConstants.E_COMMENT_NOT_FOUND, deleteEx.getErrorCode());
    }
    @Test
    void getCommentPage_hugePage_shouldKeepQueryOffsetInRange() {
        when(commentRepository.findAllWithArticleOrderByCreatedAtDesc(any())).thenReturn(org.springframework.data.domain.Page.empty());

        commentAdminService.getCommentPage(null, Integer.MAX_VALUE, 10);

        org.mockito.ArgumentCaptor<org.springframework.data.domain.Pageable> captor =
                org.mockito.ArgumentCaptor.forClass(org.springframework.data.domain.Pageable.class);
        verify(commentRepository).findAllWithArticleOrderByCreatedAtDesc(captor.capture());
        assertEquals(Integer.MAX_VALUE / 10, captor.getValue().getPageNumber());
    }
}
