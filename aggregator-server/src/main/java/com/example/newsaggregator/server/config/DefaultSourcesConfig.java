package com.example.newsaggregator.server.config;

import com.example.newsaggregator.server.entity.NewsSource;
import com.example.newsaggregator.server.repository.NewsSourceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DefaultSourcesConfig {
    @Bean
    CommandLineRunner loadDefaultSources(NewsSourceRepository repository) {
        return args -> {
            addIfMissing(repository, "BBC News — World", "https://feeds.bbci.co.uk/news/world/rss.xml");
            addIfMissing(repository, "Deutsche Welle — World", "https://rss.dw.com/xml/rss-en-world");
        };
    }
    private void addIfMissing(NewsSourceRepository repository, String name, String url) {
        if (!repository.existsByFeedUrl(url)) repository.save(new NewsSource(name, url));
    }
}
