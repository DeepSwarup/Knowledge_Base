package com.example.knowledge_base.article.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArticleVersionResponse {

    private int version;
    private String content;
    private String createdBy;
    private LocalDateTime createdAt;
}

