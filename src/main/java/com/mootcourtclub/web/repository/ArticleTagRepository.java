package com.mootcourtclub.web.repository;

import com.mootcourtclub.web.entity.ArticleTag;
import com.mootcourtclub.web.entity.ArticleTagId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ArticleTagRepository extends JpaRepository<ArticleTag, ArticleTagId> {

    @Query("SELECT at FROM ArticleTag at JOIN FETCH at.tag WHERE at.id.articleId = :articleId ORDER BY at.tag.name ASC")
    List<ArticleTag> findWithTagByArticleId(@Param("articleId") Integer articleId);

    @Query("SELECT at FROM ArticleTag at JOIN FETCH at.tag WHERE at.id.articleId IN :articleIds ORDER BY at.tag.name ASC")
    List<ArticleTag> findWithTagByArticleIdIn(@Param("articleIds") Collection<Integer> articleIds);

    void deleteByIdArticleId(Integer articleId);

    void deleteByIdTagId(Integer tagId);

    boolean existsByIdTagId(Integer tagId);
}
