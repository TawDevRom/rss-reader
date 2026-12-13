package com.example.newsaggregator.server.service;

import com.example.newsaggregator.core.dto.ArticleDto;
import com.example.newsaggregator.core.rss.ParsedNewsItem;
import com.example.newsaggregator.server.entity.NewsArticle;
import com.example.newsaggregator.server.entity.NewsSource;
import com.example.newsaggregator.server.exception.NewsNotFoundException;
import com.example.newsaggregator.server.repository.NewsArticleRepository;
import com.example.newsaggregator.server.repository.NewsSourceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class NewsService {
    private final NewsArticleRepository articleRepository;
    private final NewsSourceRepository sourceRepository;
    private final Deque<Long> recentlyRead = new ArrayDeque<>();

    public NewsService(NewsArticleRepository articleRepository, NewsSourceRepository sourceRepository) {
        this.articleRepository = articleRepository;
        this.sourceRepository = sourceRepository;
    }

    @Transactional(readOnly = true)
    public List<ArticleDto> getNews(String query, Long sourceId, boolean unreadOnly, int requestedLimit) {
        int limit = Math.max(1, Math.min(requestedLimit, 500));
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        Set<String> uniqueGuids = new HashSet<>();
        ArrayList<NewsArticle> snapshot = new ArrayList<>(articleRepository.findAllByOrderByPublishedAtDesc());

        return snapshot.stream()
                .filter(article -> sourceId == null || article.getSource().getId().equals(sourceId))
                .filter(article -> !unreadOnly || !article.isRead())
                .filter(article -> normalizedQuery.isBlank()
                        || article.getTitle().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                        || safe(article.getDescription()).toLowerCase(Locale.ROOT).contains(normalizedQuery))
                .filter(article -> uniqueGuids.add(article.getGuid()))
                .map(this::toDto)
                .distinct()
                .sorted(Comparator.comparing(ArticleDto::publishedAt).reversed())
                .limit(limit)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    @Transactional
    public boolean saveFromFeed(Long sourceId, ParsedNewsItem item) {
        if (articleRepository.existsByGuid(item.guid())) return false;
        NewsSource source = sourceRepository.findById(sourceId)
                .orElseThrow(() -> new NewsNotFoundException("RSS-источник больше не существует"));
        NewsArticle article = new NewsArticle(item.guid(), truncate(item.title(), 700),
                truncate(item.description(), 20000), truncate(item.link(), 2048),
                truncate(item.imageUrl(), 2048), item.publishedAt(), source);
        articleRepository.save(article);
        return true;
    }

    @Transactional
    public void markRead(Long id) {
        NewsArticle article = articleRepository.findById(id)
                .orElseThrow(() -> new NewsNotFoundException("Новость с ID " + id + " не найдена"));
        article.setRead(true);
        articleRepository.save(article);
        synchronized (recentlyRead) {
            recentlyRead.remove(id);
            recentlyRead.addFirst(id);
            while (recentlyRead.size() > 30) recentlyRead.removeLast();
        }
    }

    public List<Long> getRecentlyReadIds() {
        synchronized (recentlyRead) {
            return List.copyOf(recentlyRead);
        }
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsBySource() {
        Map<String, Long> grouped = articleRepository.findAll().stream()
                .collect(Collectors.groupingBy(article -> article.getSource().getName(), Collectors.counting()));
        return new HashMap<>(grouped);
    }

    @Transactional(readOnly = true)
    public List<String> getSourceNamesSorted() {
        TreeSet<String> names = sourceRepository.findAll().stream()
                .map(NewsSource::getName)
                .collect(Collectors.toCollection(TreeSet::new));
        return new ArrayList<>(names);
    }

    @Transactional(readOnly = true)
    public List<ArticleDto> getTopTen() {
        PriorityQueue<NewsArticle> queue = new PriorityQueue<>(Comparator.comparing(NewsArticle::getPublishedAt));
        for (NewsArticle article : articleRepository.findAll()) {
            queue.offer(article);
            if (queue.size() > 10) queue.poll();
        }
        ArrayList<NewsArticle> newest = new ArrayList<>();
        while (!queue.isEmpty()) newest.add(queue.poll());
        Collections.reverse(newest);
        return newest.stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<ArticleDto> allForExport() { return getNews(null, null, false, 500); }

    private ArticleDto toDto(NewsArticle article) {
        return new ArticleDto(article.getId(), article.getTitle(), article.getDescription(),
                article.getLink(), article.getImageUrl(), article.getSource().getName(),
                article.getSource().getFeedUrl(), article.getPublishedAt(), article.isRead());
    }

    private String safe(String value) { return value == null ? "" : value; }
    private String truncate(String value, int max) {
        if (value == null) return "";
        return value.length() <= max ? value : value.substring(0, max);
    }
}
