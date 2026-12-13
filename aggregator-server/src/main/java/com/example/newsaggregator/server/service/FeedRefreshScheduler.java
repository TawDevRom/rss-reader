package com.example.newsaggregator.server.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class FeedRefreshScheduler {
    private static final Logger log = LoggerFactory.getLogger(FeedRefreshScheduler.class);
    private final FeedAggregatorService aggregator;

    public FeedRefreshScheduler(FeedAggregatorService aggregator) { this.aggregator = aggregator; }

    /** Плановое обновление лент в отдельном потоке Spring Scheduler. */
    @Scheduled(initialDelayString = "${app.refresh-initial-delay-ms:60000}",
               fixedDelayString = "${app.refresh-interval-ms:300000}")
    public void scheduledRefresh() {
        try {
            var report = aggregator.refreshAll();
            log.info("Плановое обновление: источников {}, добавлено {}, ошибок {}",
                    report.sourcesChecked(), report.articlesAdded(), report.failedSources());
        } catch (RuntimeException exception) {
            log.warn("Не удалось выполнить плановое обновление RSS: {}", exception.getMessage());
        }
    }
}
