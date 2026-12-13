package com.example.newsaggregator.server.repository;

import com.example.newsaggregator.server.entity.NewsArticle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NewsArticleRepository extends JpaRepository<NewsArticle, Long> {
    boolean existsByGuid(String guid);
    List<NewsArticle> findAllByOrderByPublishedAtDesc();
    List<NewsArticle> findBySource_IdOrderByPublishedAtDesc(Long sourceId);
}
