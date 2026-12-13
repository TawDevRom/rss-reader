package com.example.newsaggregator.server.repository;

import com.example.newsaggregator.server.entity.NewsSource;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NewsSourceRepository extends JpaRepository<NewsSource, Long> {
    boolean existsByFeedUrl(String feedUrl);
    List<NewsSource> findByEnabledTrueOrderByNameAsc();
    List<NewsSource> findAllByOrderByNameAsc();
}
