package com.mootcourtclub.web.repository;

import com.mootcourtclub.web.entity.Article;
import com.mootcourtclub.web.entity.ArticleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ArticleRepository extends JpaRepository<Article, Integer>, JpaSpecificationExecutor<Article> {

    @Override
    @EntityGraph(attributePaths = {"category", "author"})
    Page<Article> findAll(Specification<Article> spec, Pageable pageable);

    boolean existsByCategoryId(Integer categoryId);

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, Integer id);

    @EntityGraph(attributePaths = {"category", "author"})
    Optional<Article> findBySlugAndStatus(String slug, ArticleStatus status);

    @EntityGraph(attributePaths = {"category", "author"})
    Optional<Article> findWithRelationsById(Integer id);

    @EntityGraph(attributePaths = {"category", "author"})
    Page<Article> findByStatusOrderByPublishedAtDesc(ArticleStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"category", "author"})
    Page<Article> findByStatusAndIsFeaturedTrueOrderByPublishedAtDesc(ArticleStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"category", "author"})
    List<Article> findTop4ByCategoryIdAndStatusAndIdNotOrderByPublishedAtDesc(
            Integer categoryId,
            ArticleStatus status,
            Integer excludeId
    );

    @EntityGraph(attributePaths = {"category", "author"})
    List<Article> findTop5ByStatusOrderByViewCountDescPublishedAtDesc(ArticleStatus status);

    List<Article> findByIdInAndStatus(Collection<Integer> ids, ArticleStatus status);

    long countByStatus(ArticleStatus status);

    @Query("SELECT DISTINCT a.category.id FROM Article a WHERE a.status = :status")
    List<Integer> findCategoryIdsByStatus(@Param("status") ArticleStatus status);

    @Modifying
    @Query("UPDATE Article a SET a.viewCount = a.viewCount + 1 WHERE a.id = :id")
    int incrementViewCount(@Param("id") Integer id);
}
