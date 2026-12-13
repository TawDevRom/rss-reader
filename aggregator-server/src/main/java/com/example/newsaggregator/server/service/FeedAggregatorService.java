package com.example.newsaggregator.server.service;

import com.example.newsaggregator.core.dto.RefreshReport;
import com.example.newsaggregator.core.rss.ParsedNewsItem;
import com.example.newsaggregator.core.rss.RssParser;
import com.example.newsaggregator.server.entity.NewsSource;
import com.example.newsaggregator.server.repository.NewsSourceRepository;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;
import org.springframework.dao.DataIntegrityViolationException;

import java.net.URI;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class FeedAggregatorService {
    private final NewsSourceRepository sourceRepository;
    private final FeedFetcher fetcher;
    private final NewsService newsService;
    private final SourceService sourceService;
    private final FeedStatusRegistry statusRegistry;
    private final RssParser parser = new RssParser();
    private final ExecutorService feedExecutor = Executors.newFixedThreadPool(6,
            Thread.ofPlatform().name("rss-loader-", 0).factory());

    public FeedAggregatorService(NewsSourceRepository sourceRepository, FeedFetcher fetcher,
                                  NewsService newsService, SourceService sourceService,
                                  FeedStatusRegistry statusRegistry) {
        this.sourceRepository = sourceRepository;
        this.fetcher = fetcher;
        this.newsService = newsService;
        this.sourceService = sourceService;
        this.statusRegistry = statusRegistry;
    }

    /** Параллельно загружает каждую RSS-ленту в отдельной задаче. */
    public RefreshReport refreshAll() {
        List<NewsSource> sources = sourceRepository.findByEnabledTrueOrderByNameAsc();
        List<CompletableFuture<FeedResult>> tasks = sources.stream()
                .map(source -> CompletableFuture.supplyAsync(() -> refreshOne(
                        source.getId(), source.getName(), source.getFeedUrl()), feedExecutor)
                        .exceptionally(error -> new FeedResult(0, true)))
                .toList();
        List<FeedResult> results = tasks.stream().map(CompletableFuture::join).toList();
        int added = results.stream().mapToInt(FeedResult::added).sum();
        int failed = (int) results.stream().filter(FeedResult::failed).count();
        return new RefreshReport(sources.size(), added, failed, Instant.now());
    }

    private FeedResult refreshOne(Long sourceId, String name, String feedUrl) {
        try {
            String xml = fetcher.fetch(feedUrl);
            List<ParsedNewsItem> parsed = parser.parse(xml, URI.create(feedUrl));
            Set<String> seenInThisFeed = new HashSet<>();
            int added = 0;
            for (ParsedNewsItem item : parsed) {
                if (item.guid() == null || !seenInThisFeed.add(item.guid())) continue;
                try {
                    if (newsService.saveFromFeed(sourceId, item)) added++;
                } catch (DataIntegrityViolationException duplicateGuid) {
                    // Другая параллельная лента могла сохранить такой же GUID первой.
                }
            }
            sourceService.updateLastFetched(sourceId);
            statusRegistry.success(feedUrl);
            return new FeedResult(added, false);
        } catch (RuntimeException exception) {
            return new FeedResult(0, true);
        }
    }

    public Map<String, Instant> getLastSuccessfulLoads() { return statusRegistry.snapshot(); }

    @PreDestroy
    public void shutdown() { feedExecutor.shutdown(); }

    private record FeedResult(int added, boolean failed) {}
}
