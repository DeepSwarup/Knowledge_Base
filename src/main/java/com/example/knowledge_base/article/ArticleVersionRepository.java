package com.example.knowledge_base.article;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ArticleVersionRepository extends JpaRepository<ArticleVersion, Long> {

    List<ArticleVersion> findByArticleIdOrderByVersionNumberDesc(Long articleId);

    ArticleVersion findTopByArticleIdOrderByVersionNumberDesc(Long articleId);

    
}
