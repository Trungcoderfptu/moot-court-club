package com.mootcourtclub.web.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class ArticleTagId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "article_id", nullable = false)
    private Integer articleId;

    @Column(name = "tag_id", nullable = false)
    private Integer tagId;
}
