package com.example.knowledge_base.article.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArticleResponse {

    private Long articleId;
    private String title;
    private int version;
    private String content;
    private String createdBy;
    private LocalDateTime createdAt;
}

