package com.example.knowledge_base.article;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ArticleRepository extends JpaRepository<Article, Long> {
    List<Article> findByCreatedById(Long userId);
    List<Article> findByStatusAndCreatedAtBefore(ArticleStatus status, LocalDateTime date);

}
