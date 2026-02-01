package com.example.knowledge_base.article;

import com.example.knowledge_base.article.dto.*;
import com.example.knowledge_base.user.User;
import com.example.knowledge_base.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final ArticleVersionRepository versionRepository;
    private final UserRepository userRepository;

    // Create article + first version
    public ArticleResponse createArticle(CreateArticleRequest request) {

        User currentUser = getCurrentUser();

        Article article = Article.builder()
                .title(request.getTitle())
                .status(ArticleStatus.DRAFT)
                .createdBy(currentUser)
                .build();

        articleRepository.save(article);

        ArticleVersion version = ArticleVersion.builder()
                .article(article)
                .versionNumber(1)
                .content(request.getContent())
                .createdBy(currentUser)
                .build();

        versionRepository.save(version);

        return mapToResponse(article, version);
    }

    // Edit article -> create new version
    public ArticleResponse updateArticle(Long articleId, UpdateArticleRequest request) {

        User currentUser = getCurrentUser();

        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article not found"));

        ArticleVersion latest = versionRepository
                .findTopByArticleIdOrderByVersionNumberDesc(articleId);

        int nextVersion = latest.getVersionNumber() + 1;

        ArticleVersion newVersion = ArticleVersion.builder()
                .article(article)
                .versionNumber(nextVersion)
                .content(request.getContent())
                .createdBy(currentUser)
                .build();

        versionRepository.save(newVersion);

        return mapToResponse(article, newVersion);
    }

    // Get article with latest version
    public ArticleResponse getArticle(Long articleId) {

        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article not found"));

        ArticleVersion latest = versionRepository
                .findTopByArticleIdOrderByVersionNumberDesc(articleId);

        return mapToResponse(article, latest);
    }

    // Version history
    public List<ArticleVersionResponse> getVersionHistory(Long articleId) {

        return versionRepository
                .findByArticleIdOrderByVersionNumberDesc(articleId)
                .stream()
                .map(v -> ArticleVersionResponse.builder()
                        .version(v.getVersionNumber())
                        .content(v.getContent())
                        .createdBy(v.getCreatedBy().getUsername())
                        .createdAt(v.getCreatedAt())
                        .build())
                .toList();
    }

    // rollback
    public ArticleResponse rollbackArticle(Long articleId, int targetVersion){

        User currentUser = getCurrentUser();

        Article article = articleRepository.findById(articleId).orElseThrow(()-> new RuntimeException("Article not found"));

        //find version to rollback
        ArticleVersion versionToRollBack = versionRepository.findByArticleIdOrderByVersionNumberDesc(articleId)
                .stream()
                .filter(v->v.getVersionNumber()==targetVersion)
                .findFirst()
                .orElseThrow(()-> new RuntimeException("Version not found"));

        //get latest version number
        ArticleVersion latest = versionRepository.findTopByArticleIdOrderByVersionNumberDesc(articleId);

        int newVersionNumber = latest.getVersionNumber()+1;

        //create new version (copy content)
        ArticleVersion rollbackVersion = ArticleVersion.builder()
                .article(article)
                .versionNumber(newVersionNumber)
                .content(versionToRollBack.getContent())
                .createdBy(currentUser)
                .build();
        versionRepository.save(rollbackVersion);

        return mapToResponse(article, rollbackVersion);
    }

    // Helper methods
    private ArticleResponse mapToResponse(Article article, ArticleVersion version) {
        return ArticleResponse.builder()
                .articleId(article.getId())
                .title(article.getTitle())
                .version(version.getVersionNumber())
                .content(version.getContent())
                .createdBy(version.getCreatedBy().getUsername())
                .createdAt(version.getCreatedAt())
                .build();
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
    }
}
