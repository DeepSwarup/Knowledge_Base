package com.example.knowledge_base.scheduler;

import com.example.knowledge_base.article.Article;
import com.example.knowledge_base.article.ArticleRepository;
import com.example.knowledge_base.article.ArticleVersion;
import com.example.knowledge_base.article.ArticleVersionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class VersionArchivalScheduler {

    private final ArticleRepository articleRepository;
    private final ArticleVersionRepository articleVersionRepository;

    // Runs every Sunday at 3 AM
    // @Scheduled(fixedRate = 60000) //for testing
    @Scheduled(cron = "0 0 3 ? * SUN")
    public void archiveOldVersions(){

        List<Article> articles = articleRepository.findAll();
        
        for(Article article: articles){
            List<ArticleVersion> versions = articleVersionRepository.findByArticleIdOrderByVersionNumberDesc(article.getId());

            if(versions.size()>10){
                versions.stream()
                        .skip(10)
                        .filter(v->!v.isArchived())
                        .forEach(v->{
                            v.setArchived(true);
                            articleVersionRepository.save(v);
                        });
            }

            log.info("Archived old versions for article {}", article.getId());
        }

    }

}
