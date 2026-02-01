package com.example.knowledge_base.article;

import com.example.knowledge_base.article.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    @PostMapping
    public ResponseEntity<ArticleResponse> createArticle(
            @Valid @RequestBody CreateArticleRequest request) {
        return new ResponseEntity<>(
                articleService.createArticle(request),
                HttpStatus.CREATED
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    @PutMapping("/{id}")
    public ResponseEntity<ArticleResponse> updateArticle(
            @PathVariable Long id,
            @Valid @RequestBody UpdateArticleRequest request) {
        return ResponseEntity.ok(
                articleService.updateArticle(id, request)
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN','EDITOR','VIEWER')")
    @GetMapping("/{id}")
    public ResponseEntity<ArticleResponse> getArticle(@PathVariable Long id) {
        return ResponseEntity.ok(articleService.getArticle(id));
    }

    @PreAuthorize("hasAnyRole('ADMIN','EDITOR','VIEWER')")
    @GetMapping("/{id}/versions")
    public ResponseEntity<List<ArticleVersionResponse>> getVersionHistory(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                articleService.getVersionHistory(id)
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN','EDITOR')")
    @PostMapping("/{id}/rollback/{version}")
    public ResponseEntity<ArticleResponse> rollbackArticle(@PathVariable Long id, @PathVariable int version){
        return ResponseEntity.ok(articleService.rollbackArticle(id, version));
    }
}

