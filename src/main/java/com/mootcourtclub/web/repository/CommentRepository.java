package com.mootcourtclub.web.repository;

import com.mootcourtclub.web.entity.Comment;
import com.mootcourtclub.web.entity.CommentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Integer> {

    Page<Comment> findByArticleIdAndStatusOrderByCreatedAtDesc(
            Integer articleId,
            CommentStatus status,
            Pageable pageable
    );

    @Query(
            value = "SELECT c FROM Comment c JOIN FETCH c.article ORDER BY c.createdAt DESC",
            countQuery = "SELECT COUNT(c) FROM Comment c"
    )
    Page<Comment> findAllWithArticleOrderByCreatedAtDesc(Pageable pageable);

    @Query(
            value = "SELECT c FROM Comment c JOIN FETCH c.article WHERE c.status = :status ORDER BY c.createdAt DESC",
            countQuery = "SELECT COUNT(c) FROM Comment c WHERE c.status = :status"
    )
    Page<Comment> findWithArticleByStatusOrderByCreatedAtDesc(
            @Param("status") CommentStatus status,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"article"})
    Optional<Comment> findWithArticleById(Integer id);

    long countByStatus(CommentStatus status);

    @Modifying
    @Query("DELETE FROM Comment c WHERE c.article.id = :articleId")
    void deleteByArticleId(@Param("articleId") Integer articleId);
}
