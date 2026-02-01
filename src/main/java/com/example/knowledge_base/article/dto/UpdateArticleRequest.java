package com.example.knowledge_base.article.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateArticleRequest {

    @NotBlank
    private String content;
}

