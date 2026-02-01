package com.example.knowledge_base.scheduler;

import com.example.knowledge_base.article.Article;
import com.example.knowledge_base.article.ArticleRepository;
import com.example.knowledge_base.article.ArticleStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DraftCleanupScheduler {

    private final ArticleRepository articleRepository;

    // Runs every day at 2 AM
    // @Scheduled(fixedRate = 60000) //for testing
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanOldDrafts(){

        LocalDateTime threshold = LocalDateTime.now().minusDays(1);

        List<Article> oldDrafts = articleRepository.findByStatusAndCreatedAtBefore(ArticleStatus.DRAFT, threshold);

        if(!oldDrafts.isEmpty()){
            articleRepository.deleteAll(oldDrafts);
            log.info("Deleted {} old draft articles", oldDrafts.size());
        }
    }

}
